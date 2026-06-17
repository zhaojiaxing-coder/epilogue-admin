<!--
  AI 智能查询页面 — NL2SQL 自然语言转 SQL
  聊天式界面：输入问题 → AI 生成 SQL → 执行 → 表格 + 图表展示
-->
<template>
  <div class="page-container">
    <!-- 标题区域 -->
    <div class="search-bar">
      <div class="toolbar">
        <h2 class="toolbar__title">AI 智能查询</h2>
        <p class="toolbar__desc">输入自然语言问题，AI 自动生成 SQL 并返回查询结果</p>
      </div>
    </div>

    <!-- 输入区域 -->
    <div class="glass-card" style="margin-bottom: 20px; padding: 20px">
      <div style="display: flex; gap: 12px">
        <el-input
          v-model="question"
          placeholder="例如：查询所有科技分类的项目、统计每个分类的金额总和、上个月有多少操作日志..."
          size="large"
          clearable
          @keyup.enter="handleQuery"
        />
        <el-button type="primary" size="large" :loading="loading" @click="handleQuery">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
      </div>
    </div>

    <!-- 结果区域 -->
    <div v-if="result" class="glass-card" style="padding: 20px">
      <!-- 元信息 -->
      <div class="result-meta">
        <el-tag :type="cacheTagType" size="small">
          {{ cacheLabel }}
        </el-tag>
        <span class="meta-time">耗时 {{ result.executionTimeMs }}ms</span>
      </div>

      <!-- 生成的 SQL -->
      <div class="sql-block">
        <div class="sql-block__header">
          <span>生成的 SQL</span>
          <el-button text size="small" @click="copySql">复制</el-button>
        </div>
        <pre class="sql-block__code">{{ result.generatedSql }}</pre>
      </div>

      <!-- 数据表格 -->
      <div v-if="result.rows && result.rows.length > 0" class="result-section">
        <h4>查询结果（{{ result.rows.length }} 条）</h4>
        <el-table :data="result.rows" border stripe v-loading="loading" style="width: 100%">
          <el-table-column
            v-for="col in result.columns"
            :key="col"
            :prop="col"
            :label="col"
            min-width="120"
            show-overflow-tooltip
          />
        </el-table>
      </div>

      <!-- 图表区域 -->
      <div v-if="result.chartType !== 'TABLE' && result.rows && result.rows.length > 0" class="result-section">
        <h4>可视化图表</h4>
        <v-chart :option="chartOption" style="height: 400px" autoresize />
      </div>

      <!-- 空结果 -->
      <el-empty v-if="result.rows && result.rows.length === 0" description="查询无结果" />
    </div>

    <!-- 错误提示 -->
    <el-alert
      v-if="errorMsg"
      :title="errorMsg"
      type="error"
      show-icon
      closable
      style="margin-top: 16px"
      @close="errorMsg = ''"
    />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TitleComponent, TooltipComponent } from 'echarts/components'
import request from '@/api'

use([CanvasRenderer, BarChart, LineChart, PieChart, GridComponent, LegendComponent, TitleComponent, TooltipComponent])

const question = ref('')
const loading = ref(false)
const result = ref(null)
const errorMsg = ref('')

const cacheTagType = computed(() => {
  if (!result.value) return 'info'
  const map = { EXACT: 'success', SEMANTIC: 'warning', LLM: 'info' }
  return map[result.value.cacheLevel] || 'info'
})

const cacheLabel = computed(() => {
  if (!result.value) return ''
  const map = { EXACT: '缓存命中（精确）', SEMANTIC: '缓存命中（语义）', LLM: 'AI 实时生成' }
  return map[result.value.cacheLevel] || result.value.cacheLevel
})

const chartOption = computed(() => {
  if (!result.value || !result.value.rows || result.value.rows.length === 0) return {}
  const { chartType, columns, rows } = result.value
  if (!columns || columns.length < 2) return {}
  const labelCol = columns[0]
  const valueCol = columns[1]

  if (chartType === 'BAR') {
    return {
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: rows.map(r => String(r[labelCol])) },
      yAxis: { type: 'value' },
      series: [{ type: 'bar', data: rows.map(r => Number(r[valueCol]) || 0), itemStyle: { borderRadius: [4, 4, 0, 0] } }]
    }
  }

  if (chartType === 'LINE') {
    return {
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: rows.map(r => String(r[labelCol])) },
      yAxis: { type: 'value' },
      series: [{ type: 'line', data: rows.map(r => Number(r[valueCol]) || 0), smooth: true }]
    }
  }

  if (chartType === 'PIE') {
    return {
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: rows.map(r => ({ name: String(r[labelCol]), value: Number(r[valueCol]) || 0 }))
      }]
    }
  }

  return {}
})

async function handleQuery() {
  if (loading.value) return
  const q = question.value.trim()
  if (!q) {
    ElMessage.warning('请输入查询问题')
    return
  }
  loading.value = true
  errorMsg.value = ''
  result.value = null
  try {
    const res = await request.post('/ai/query', { question: q })
    result.value = res.data
  } catch (e) {
    errorMsg.value = e?.response?.data?.msg || e.message || '查询失败'
  } finally {
    loading.value = false
  }
}

function copySql() {
  if (result.value?.generatedSql) {
    const text = result.value.generatedSql
    if (navigator.clipboard && window.isSecureContext) {
      navigator.clipboard.writeText(text)
    } else {
      const textarea = document.createElement('textarea')
      textarea.value = text
      textarea.style.position = 'fixed'
      textarea.style.opacity = '0'
      document.body.appendChild(textarea)
      textarea.select()
      document.execCommand('copy')
      document.body.removeChild(textarea)
    }
    ElMessage.success('SQL 已复制到剪贴板')
  }
}
</script>

<style lang="scss" scoped>
.result-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.meta-time {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.sql-block {
  background: #1e1e2e;
  border-radius: 8px;
  margin-bottom: 20px;
  overflow: hidden;

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 16px;
    background: rgba(255, 255, 255, 0.05);
    color: #a6adc8;
    font-size: 13px;
  }

  &__code {
    margin: 0;
    padding: 16px;
    color: #cdd6f4;
    font-family: 'JetBrains Mono', 'Fira Code', monospace;
    font-size: 13px;
    line-height: 1.6;
    overflow-x: auto;
    white-space: pre-wrap;
    word-break: break-all;
  }
}

.result-section {
  margin-top: 20px;

  h4 {
    margin: 0 0 12px;
    font-size: 15px;
    font-weight: 600;
  }
}
</style>
