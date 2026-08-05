<!--
  AI 智能查询页面 — NL2SQL 自然语言转 SQL
  聊天式界面：输入问题 → AI 生成 SQL → 执行 → 表格 + 图表展示
  左侧历史记录抽屉
-->
<template>
  <div class="page-container ai-query-page">
    <!-- 历史记录抽屉 -->
    <el-drawer v-model="historyVisible" title="查询历史" size="320px" :with-header="true">
      <div class="history-toolbar">
        <el-button text size="small" @click="clearHistory">
          <el-icon><Delete /></el-icon>清空历史
        </el-button>
      </div>
      <div v-if="historyList.length === 0" class="history-empty">
        <el-empty description="暂无查询历史" />
      </div>
      <div v-else class="history-list">
        <div
          v-for="item in historyList"
          :key="item.id"
          class="history-item"
          @click="loadHistory(item)"
        >
          <div class="history-item__query">{{ item.queryText }}</div>
          <div class="history-item__meta">
            <el-tag size="small" :type="item.cacheLevel === 'LLM' ? 'info' : 'success'">
              {{ item.cacheLevel === 'LLM' ? 'AI生成' : '缓存' }}
            </el-tag>
            <span class="history-item__time">{{ item.createTime }}</span>
          </div>
        </div>
      </div>
      <el-pagination
        v-if="historyTotal > historyPageSize"
        v-model:current-page="historyPage"
        :page-size="historyPageSize"
        :total="historyTotal"
        layout="prev, pager, next"
        small
        @current-change="fetchHistory"
      />
    </el-drawer>

    <!-- 标题区域 -->
    <div class="search-bar">
      <div class="toolbar">
        <h2 class="toolbar__title">AI 智能查询</h2>
        <p class="toolbar__desc">输入自然语言问题，AI 自动生成 SQL 并返回查询结果</p>
      </div>
      <el-button text @click="historyVisible = true">
        <el-icon><Clock /></el-icon>历史记录
      </el-button>
    </div>

    <!-- 输入区域 -->
    <div class="glass-card query-input-card">
      <div class="query-input-row">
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

    <!-- 查询过程反馈 -->
    <div v-if="processVisible" class="glass-card query-process-card">
      <div class="process-header">
        <div>
          <span class="process-header__eyebrow">AI Pipeline</span>
          <h3>{{ processTitle }}</h3>
        </div>
        <div class="process-header__meta">
          <span>{{ elapsedTime }}s</span>
          <span>{{ Math.round(processProgress) }}%</span>
        </div>
      </div>
      <el-progress
        :percentage="processProgress"
        :status="processStatus === 'error' ? 'exception' : processStatus === 'done' ? 'success' : undefined"
        :stroke-width="8"
        :show-text="false"
      />
      <div v-if="currentIntent" class="intent-card">
        <div class="intent-card__main">
          <span class="intent-card__label">Intent</span>
          <strong>{{ currentIntent.intentLabel }}</strong>
          <p>{{ currentIntent.reason }}</p>
        </div>
        <div class="intent-card__agent">
          <span>路由 Agent</span>
          <strong>{{ currentIntent.targetAgent }}</strong>
          <em>{{ Math.round((currentIntent.confidence || 0) * 100) }}%</em>
        </div>
      </div>
      <div class="process-steps">
        <div
          v-for="(step, index) in querySteps"
          :key="step.key"
          class="process-step"
          :class="{
            'is-active': index === activeStep && processStatus === 'running',
            'is-done': index < activeStep || processStatus === 'done',
            'is-error': index === activeStep && processStatus === 'error'
          }"
        >
          <div class="process-step__dot">
            <span v-if="index < activeStep || processStatus === 'done'">✓</span>
            <span v-else>{{ index + 1 }}</span>
          </div>
          <div class="process-step__body">
            <strong>{{ step.label }}</strong>
            <p>{{ step.desc }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 结果区域 -->
    <div v-if="result" class="glass-card query-result-card">
      <!-- 元信息 -->
      <div class="result-meta">
        <el-tag v-if="result.intent" type="primary" size="small">
          {{ result.intent.intentLabel }} · {{ result.intent.targetAgent }}
        </el-tag>
        <el-tag :type="cacheTagType" size="small">
          {{ cacheLabel }}
        </el-tag>
        <span class="meta-time">耗时 {{ result.executionTimeMs }}ms</span>
        <span v-if="result.confidence !== null && result.confidence !== undefined" class="meta-time">
          洞察置信度 {{ Math.round(result.confidence * 100) }}%
        </span>
      </div>

      <!-- 澄清式对话 -->
      <div v-if="result.requiresClarification" class="clarification-panel">
        <div class="clarification-panel__header">
          <span>Clarification</span>
          <h3>{{ result.clarificationQuestion || '需要补充查询条件' }}</h3>
        </div>
        <div class="clarification-options">
          <el-button
            v-for="item in result.clarificationOptions || []"
            :key="item"
            type="primary"
            plain
            round
            @click="askClarification(item)"
          >
            {{ item }}
          </el-button>
        </div>
      </div>

      <!-- AI 数据洞察 -->
      <div v-if="hasInsight" class="insight-panel">
        <div class="insight-panel__header">
          <div>
            <span class="insight-panel__eyebrow">AI Insight</span>
            <h3>数据洞察摘要</h3>
          </div>
          <div class="insight-pulse"></div>
        </div>
        <p v-if="result.summary" class="insight-summary">{{ result.summary }}</p>

        <div v-if="result.insights && result.insights.length" class="insight-grid">
          <div v-for="(item, index) in result.insights" :key="index" class="insight-card">
            <span class="insight-card__index">{{ String(index + 1).padStart(2, '0') }}</span>
            <p>{{ item }}</p>
          </div>
        </div>

        <div v-if="result.suggestions && result.suggestions.length" class="suggestion-row">
          <span class="suggestion-row__label">推荐追问</span>
          <el-button
            v-for="item in result.suggestions"
            :key="item"
            size="small"
            round
            @click="askSuggestion(item)"
          >
            {{ item }}
          </el-button>
        </div>
      </div>

      <!-- 图表区域 -->
      <div v-if="result.chartType !== 'TABLE' && result.rows && result.rows.length > 0" class="result-section visual-section">
        <h4>可视化图表</h4>
        <v-chart :option="chartOption" style="height: 400px" autoresize />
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

      <!-- 空结果 -->
      <el-empty v-if="!result.requiresClarification && result.rows && result.rows.length === 0" description="查询无结果" />

      <!-- Agent 编排计划 -->
      <div v-if="result.agentPlan" class="agent-plan-panel">
        <div class="agent-plan-panel__main">
          <span class="agent-plan-panel__eyebrow">Agent Orchestration</span>
          <h3>{{ result.agentPlan.primaryAgentName }}</h3>
          <p>{{ result.agentPlan.strategy }}</p>
        </div>
        <div class="agent-plan-panel__grid">
          <div>
            <span>主 Agent</span>
            <strong>{{ result.agentPlan.primaryAgent }}</strong>
          </div>
          <div>
            <span>协作 Agent</span>
            <strong>{{ result.agentPlan.collaborationAgents?.join(' / ') || '无' }}</strong>
          </div>
          <div>
            <span>工具链</span>
            <strong>{{ result.agentPlan.toolChain?.join(' → ') }}</strong>
          </div>
        </div>
      </div>

      <!-- 工具调用轨迹 -->
      <div v-if="result.toolCalls && result.toolCalls.length" class="tool-trace-panel">
        <div class="tool-trace-panel__header">
          <div>
            <span>Tool Execution Chain</span>
            <p>从意图识别到数据洞察的可解释执行路径</p>
          </div>
          <strong>{{ result.toolCalls.length }} 个工具已调用</strong>
        </div>
        <div class="tool-chain">
          <template v-for="(tool, index) in result.toolCalls" :key="tool.toolName + index">
            <div
              class="tool-chain-node"
              :class="{ 'is-success': tool.status === 'SUCCESS', 'is-failure': tool.status === 'FAILURE' }"
            >
              <div class="tool-chain-node__badge">{{ String(index + 1).padStart(2, '0') }}</div>
              <div class="tool-chain-node__status">{{ tool.status === 'SUCCESS' ? '✓' : '!' }}</div>
              <div class="tool-chain-node__body">
                <strong>{{ tool.displayName }}</strong>
                <code>{{ tool.toolName }}</code>
                <p>{{ tool.message }}</p>
              </div>
              <span class="tool-chain-node__cost">{{ tool.costMs }}ms</span>
            </div>
            <div v-if="index < result.toolCalls.length - 1" class="tool-chain-arrow">→</div>
          </template>
        </div>
      </div>

      <!-- 生成的 SQL -->
      <div v-if="result.generatedSql" class="sql-block">
        <div class="sql-block__header">
          <span>生成的 SQL</span>
          <el-button text size="small" @click="copySql">复制</el-button>
        </div>
        <pre class="sql-block__code">{{ result.generatedSql }}</pre>
      </div>

    </div>

    <!-- 错误提示 -->
    <el-alert
      v-if="errorMsg"
      :title="errorMsg"
      type="error"
      show-icon
      closable
      class="query-error-alert"
      @close="errorMsg = ''"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { Search, Clock, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import VChart from 'vue-echarts'
import { useECharts } from '@/composables/useECharts'
import request from '@/api'
import type {
  AiQueryHistory,
  AiIntent,
  AiQueryResult,
  AiQueryRow,
  AiQueryStreamData
} from '@/types/ai'

useECharts()

const question = ref('')
const loading = ref(false)
const result = ref<AiQueryResult | null>(null)
const errorMsg = ref('')

const querySteps = [
  { key: 'understand', label: '理解问题', desc: '解析自然语言意图与查询范围' },
  { key: 'cache', label: '检索缓存', desc: '检查精确匹配与语义相似缓存' },
  { key: 'sql', label: '生成 SQL', desc: '结合表结构生成只读查询语句' },
  { key: 'execute', label: '执行查询', desc: '在只读数据源中获取结果集' },
  { key: 'insight', label: '分析数据', desc: '生成摘要、关键洞察和推荐追问' },
  { key: 'render', label: '渲染结果', desc: '整理表格、图表与前端展示状态' }
]
const activeStep = ref(0)
const elapsedTime = ref(0)
const processStatus = ref('idle')
const processMessage = ref('')
const backendProgress = ref(0)
const currentIntent = ref<AiIntent | null>(null)
let processTimer: number | null = null
let queryEventSource: EventSource | null = null

const stageStepMap: Record<string, number> = {
  UNDERSTAND: 0,
  INTENT_RECOGNIZED: 0,
  AGENT_PLANNED: 0,
  CLARIFY: 0,
  CACHE_LOOKUP: 1,
  SEMANTIC_LOOKUP: 1,
  CACHE_HIT: 1,
  CACHE_MISS: 1,
  GENERATE_SQL: 2,
  SQL_GENERATED: 2,
  REPAIR_SQL: 2,
  EXECUTE_SQL: 3,
  SQL_EXECUTED: 3,
  GENERATE_INSIGHT: 4,
  INSIGHT_GENERATED: 4,
  DONE: 5,
  ERROR: 5
}

// 历史记录
const historyVisible = ref(false)
const historyList = ref<AiQueryHistory[]>([])
const historyPage = ref(1)
const historyPageSize = ref(10)
const historyTotal = ref(0)

async function fetchHistory() {
  try {
    const res = await request.get('/ai/query-history/list', {
      params: { page: historyPage.value, size: historyPageSize.value }
    })
    historyList.value = res.data?.rows || []
    historyTotal.value = res.data?.total || 0
  } catch {
    historyList.value = []
  }
}

function loadHistory(item: AiQueryHistory) {
  question.value = item.queryText
  historyVisible.value = false
}

function clearHistory() {
  ElMessageBox.confirm('确定要清空所有查询历史吗？', '清空历史', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    await request.delete('/ai/query-history/clear')
    ElMessage.success('已清空')
    fetchHistory()
  }).catch(() => {})
}

onMounted(() => fetchHistory())
onBeforeUnmount(() => {
  stopProcessTimer()
  closeQueryStream()
})

const processVisible = computed(() => processStatus.value !== 'idle')

const processTitle = computed(() => {
  if (result.value?.requiresClarification) return '需要补充查询条件'
  if (processStatus.value === 'done') return '查询完成，已生成可视化结果'
  if (processStatus.value === 'error') return '查询中断，请查看错误信息'
  return processMessage.value || querySteps[activeStep.value]?.label || 'AI 正在处理'
})

const processProgress = computed(() => {
  if (processStatus.value === 'done') return 100
  if (processStatus.value === 'error') return Math.max(12, (activeStep.value / querySteps.length) * 100)
  return Math.min(96, Math.max(backendProgress.value, ((activeStep.value + 0.5) / querySteps.length) * 100))
})

const cacheTagType = computed(() => {
  if (!result.value) return 'info'
  const map: Record<string, string> = { EXACT: 'success', SEMANTIC: 'warning', LLM: 'info', AGENT: 'primary', CLARIFICATION: 'warning' }
  return map[result.value.cacheLevel || ''] || 'info'
})

const cacheLabel = computed(() => {
  if (!result.value) return ''
  const map: Record<string, string> = { EXACT: '缓存命中（精确）', SEMANTIC: '缓存命中（语义）', LLM: 'AI 实时生成', AGENT: 'Agent 直接执行', CLARIFICATION: '等待澄清' }
  return map[result.value.cacheLevel || ''] || result.value.cacheLevel
})

const hasInsight = computed(() => {
  if (!result.value) return false
  return Boolean(result.value.summary)
    || (Array.isArray(result.value.insights) && result.value.insights.length > 0)
    || (Array.isArray(result.value.suggestions) && result.value.suggestions.length > 0)
})

const chartOption = computed(() => {
  if (!result.value || !result.value.rows || result.value.rows.length === 0) return {}
  const { chartType, columns, rows } = result.value
  if (!columns || columns.length < 2) return {}
  const valueCol = findNumericColumn(columns, rows)
  const labelCol = findLabelColumn(columns, rows, valueCol)
  if (!labelCol || !valueCol) return {}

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
  startProcess()
  startQueryStream(q)
}

function startProcess() {
  stopProcessTimer()
  closeQueryStream()
  activeStep.value = 0
  elapsedTime.value = 0
  backendProgress.value = 0
  currentIntent.value = null
  processMessage.value = '正在建立 AI 查询流'
  processStatus.value = 'running'
  processTimer = window.setInterval(() => {
    elapsedTime.value += 1
  }, 900)
}

function finishProcess() {
  stopProcessTimer()
  closeQueryStream()
  activeStep.value = querySteps.length - 1
  processMessage.value = '查询完成'
  processStatus.value = 'done'
  loading.value = false
}

function failProcess(message = '查询失败') {
  stopProcessTimer()
  closeQueryStream()
  processMessage.value = message
  processStatus.value = 'error'
  loading.value = false
}

function stopProcessTimer() {
  if (processTimer) {
    window.clearInterval(processTimer)
    processTimer = null
  }
}

async function startQueryStream(q: string) {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || '/api'
  try {
    const taskRes = await request.post('/ai/query-tasks', { question: q })
    const taskId = taskRes?.data?.taskId
    if (!taskId) {
      throw new Error('AI 查询任务创建失败')
    }
    queryEventSource = new EventSource(`${baseUrl}/ai/query-tasks/${encodeURIComponent(taskId)}/stream`)
  } catch (error) {
    errorMsg.value = (error instanceof Error ? error.message : '') || 'AI 查询任务创建失败'
    failProcess(errorMsg.value)
    return
  }

  queryEventSource.addEventListener('connected', event => {
    const data = parseSseData(event)
    processMessage.value = data.message || 'AI 查询流已连接'
  })

  queryEventSource.addEventListener('progress', event => {
    const data = parseSseData(event)
    updateProcessByStage(data)
  })

  queryEventSource.addEventListener('done', event => {
    const data = parseSseData(event)
    updateProcessByStage(data)
    result.value = data.result ?? null
    currentIntent.value = data.result?.intent || currentIntent.value
    finishProcess()
    fetchHistory()
  })

  queryEventSource.addEventListener('failed', event => {
    const data = parseSseData(event)
    errorMsg.value = data.message || '查询失败'
    updateProcessByStage(data)
    failProcess(errorMsg.value)
  })

  queryEventSource.onerror = () => {
    if (processStatus.value === 'running') {
      errorMsg.value = 'AI 查询流连接中断，请稍后重试'
      failProcess(errorMsg.value)
    }
  }
}

function updateProcessByStage(data: AiQueryStreamData) {
  if (!data) return
  if (data.stage && stageStepMap[data.stage] !== undefined) {
    activeStep.value = stageStepMap[data.stage]
  }
  if (data.message) {
    processMessage.value = data.message
  }
  if (typeof data.progress === 'number') {
    backendProgress.value = data.progress
  }
  if (data.payload?.intent) {
    currentIntent.value = data.payload.intent
  }
}

function parseSseData(event: MessageEvent): AiQueryStreamData {
  try {
    return JSON.parse(event.data || '{}')
  } catch {
    return {}
  }
}

function closeQueryStream() {
  if (queryEventSource) {
    queryEventSource.close()
    queryEventSource = null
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

function askSuggestion(text: string) {
  question.value = text
  handleQuery()
}

function askClarification(text: string) {
  question.value = text
  handleQuery()
}

function findNumericColumn(columns: string[], rows: AiQueryRow[]) {
  return columns.find(col => rows.some(row => Number.isFinite(Number(row[col]))))
}

function findLabelColumn(columns: string[], rows: AiQueryRow[], valueCol?: string) {
  const timeCol = columns.find(col => {
    const lower = String(col).toLowerCase()
    return lower.includes('date') || lower.includes('time') || lower.includes('month') || lower.includes('日期') || lower.includes('时间')
  })
  if (timeCol) return timeCol
  return columns.find(col => col !== valueCol)
}
</script>

<style lang="scss" scoped>
.ai-query-page {
  .search-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.history-toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 12px;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.history-item {
  padding: 12px;
  border-radius: 8px;
  background: var(--el-fill-color-light);
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    background: var(--el-fill-color);
  }

  &__query {
    font-size: 14px;
    color: var(--el-text-color-primary);
    margin-bottom: 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__meta {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  &__time {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }
}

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

.query-process-card {
  margin-top: 16px;
  margin-bottom: 16px;
  border: 1px solid rgba(79, 126, 232, 0.16);
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.94), rgba(248, 251, 255, 0.86)),
    radial-gradient(circle at 0% 0%, rgba(79, 126, 232, 0.16), transparent 28%);
}

.process-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 14px;

  h3 {
    margin: 4px 0 0;
    color: var(--el-text-color-primary);
    font-size: 18px;
    letter-spacing: -0.02em;
  }

  &__eyebrow {
    color: #4f7ee8;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 0.14em;
    text-transform: uppercase;
  }

  &__meta {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--el-text-color-secondary);
    font-size: 13px;
    font-family: 'JetBrains Mono', monospace;
  }
}

.intent-card {
  display: flex;
  justify-content: space-between;
  align-items: stretch;
  gap: 14px;
  margin-top: 14px;
  padding: 14px;
  border: 1px solid rgba(79, 126, 232, 0.18);
  border-radius: 16px;
  background:
    linear-gradient(135deg, rgba(79, 126, 232, 0.1), rgba(45, 212, 191, 0.08)),
    rgba(255, 255, 255, 0.7);

  &__main {
    flex: 1;

    strong {
      display: block;
      margin: 4px 0;
      color: #1e293b;
      font-size: 16px;
    }

    p {
      margin: 0;
      color: var(--el-text-color-secondary);
      font-size: 13px;
      line-height: 1.55;
    }
  }

  &__label {
    color: #4f7ee8;
    font-size: 11px;
    font-weight: 800;
    letter-spacing: 0.16em;
    text-transform: uppercase;
  }

  &__agent {
    min-width: 160px;
    padding: 10px 12px;
    border-radius: 12px;
    background: rgba(15, 23, 42, 0.92);
    color: #e5edff;

    span,
    em {
      display: block;
      color: rgba(229, 237, 255, 0.62);
      font-size: 12px;
      font-style: normal;
    }

    strong {
      display: block;
      margin: 6px 0;
      color: #7dd3fc;
      font-size: 13px;
      word-break: break-all;
    }
  }
}

.process-steps {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px;
  margin-top: 16px;
}

.process-step {
  position: relative;
  display: flex;
  gap: 10px;
  padding: 12px;
  border: 1px solid rgba(148, 163, 184, 0.2);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.72);
  transition: all 0.24s ease;

  &__dot {
    flex: 0 0 28px;
    width: 28px;
    height: 28px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    color: #64748b;
    background: #eef2ff;
    font-size: 12px;
    font-weight: 700;
  }

  &__body {
    strong {
      display: block;
      color: var(--el-text-color-primary);
      font-size: 13px;
      margin-bottom: 4px;
    }

    p {
      margin: 0;
      color: var(--el-text-color-secondary);
      font-size: 12px;
      line-height: 1.45;
    }
  }

  &.is-active {
    border-color: rgba(79, 126, 232, 0.42);
    background: linear-gradient(135deg, rgba(79, 126, 232, 0.12), rgba(45, 212, 191, 0.08));
    box-shadow: 0 12px 28px rgba(79, 126, 232, 0.12);
    transform: translateY(-2px);

    .process-step__dot {
      color: #fff;
      background: linear-gradient(135deg, #4f7ee8, #2dd4bf);
      animation: step-breathe 1.2s infinite ease-in-out;
    }
  }

  &.is-done {
    border-color: rgba(45, 212, 191, 0.28);

    .process-step__dot {
      color: #fff;
      background: #16b8a6;
    }
  }

  &.is-error {
    border-color: rgba(245, 108, 108, 0.38);
    background: rgba(254, 242, 242, 0.9);

    .process-step__dot {
      color: #fff;
      background: #f56c6c;
    }
  }
}

@keyframes step-breathe {
  0%, 100% { box-shadow: 0 0 0 0 rgba(79, 126, 232, 0.36); }
  50% { box-shadow: 0 0 0 8px rgba(79, 126, 232, 0); }
}

.clarification-panel {
  margin-bottom: 20px;
  padding: 18px;
  border-radius: 18px;
  border: 1px solid rgba(230, 162, 60, 0.24);
  background:
    radial-gradient(circle at 100% 0%, rgba(230, 162, 60, 0.16), transparent 34%),
    linear-gradient(135deg, rgba(255, 251, 235, 0.96), rgba(255, 255, 255, 0.9));

  &__header {
    span {
      color: #b7791f;
      font-size: 12px;
      font-weight: 800;
      letter-spacing: 0.14em;
      text-transform: uppercase;
    }

    h3 {
      margin: 6px 0 14px;
      color: var(--el-text-color-primary);
      font-size: 18px;
    }
  }
}

.clarification-options {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.insight-panel {
  position: relative;
  padding: 20px;
  margin-bottom: 20px;
  border-radius: 18px;
  overflow: hidden;
  background:
    radial-gradient(circle at 10% 0%, rgba(79, 126, 232, 0.22), transparent 32%),
    linear-gradient(135deg, rgba(15, 23, 42, 0.96), rgba(30, 41, 59, 0.92));
  color: #e5edff;
  box-shadow: 0 18px 46px rgba(15, 23, 42, 0.24);

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    pointer-events: none;
    background-image:
      linear-gradient(rgba(255, 255, 255, 0.04) 1px, transparent 1px),
      linear-gradient(90deg, rgba(255, 255, 255, 0.04) 1px, transparent 1px);
    background-size: 26px 26px;
    mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 0.8), transparent);
  }

  &__header {
    position: relative;
    z-index: 1;
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;

    h3 {
      margin: 4px 0 0;
      font-size: 20px;
      letter-spacing: -0.02em;
    }
  }

  &__eyebrow {
    font-size: 12px;
    color: #7dd3fc;
    text-transform: uppercase;
    letter-spacing: 0.14em;
  }
}

.insight-pulse {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #2dd4bf;
  box-shadow: 0 0 0 0 rgba(45, 212, 191, 0.55);
  animation: pulse-ring 1.8s infinite;
}

.insight-summary {
  position: relative;
  z-index: 1;
  margin: 0 0 16px;
  font-size: 15px;
  line-height: 1.7;
  color: rgba(229, 237, 255, 0.9);
}

.insight-grid {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 12px;
}

.insight-card {
  padding: 14px;
  border: 1px solid rgba(125, 211, 252, 0.2);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.07);
  backdrop-filter: blur(12px);

  &__index {
    display: inline-flex;
    margin-bottom: 8px;
    color: #7dd3fc;
    font-size: 12px;
    font-family: 'JetBrains Mono', monospace;
  }

  p {
    margin: 0;
    font-size: 13px;
    line-height: 1.65;
    color: rgba(229, 237, 255, 0.88);
  }
}

.suggestion-row {
  position: relative;
  z-index: 1;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 16px;

  &__label {
    margin-right: 4px;
    color: rgba(229, 237, 255, 0.68);
    font-size: 13px;
  }
}

.tool-trace-panel {
  margin-bottom: 20px;
  padding: 18px;
  border: 1px solid rgba(79, 126, 232, 0.16);
  border-radius: 18px;
  background:
    radial-gradient(circle at 0% 0%, rgba(79, 126, 232, 0.12), transparent 34%),
    linear-gradient(135deg, rgba(248, 250, 252, 0.98), rgba(239, 246, 255, 0.8));
  overflow: hidden;

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 16px;
    margin-bottom: 16px;

    span {
      color: #4f7ee8;
      font-size: 12px;
      font-weight: 800;
      letter-spacing: 0.14em;
      text-transform: uppercase;
    }

    p {
      margin: 4px 0 0;
      color: var(--el-text-color-secondary);
      font-size: 13px;
    }

    strong {
      color: var(--el-text-color-secondary);
      font-size: 13px;
      font-weight: 600;
    }
  }
}

.agent-plan-panel {
  display: grid;
  grid-template-columns: minmax(220px, 0.9fr) 1.4fr;
  gap: 16px;
  margin-bottom: 20px;
  padding: 18px;
  border-radius: 18px;
  background:
    radial-gradient(circle at 100% 0%, rgba(45, 212, 191, 0.16), transparent 30%),
    linear-gradient(135deg, #0f172a, #1e293b);
  color: #e5edff;

  &__main {
    h3 {
      margin: 6px 0 10px;
      font-size: 20px;
    }

    p {
      margin: 0;
      color: rgba(229, 237, 255, 0.74);
      line-height: 1.65;
      font-size: 13px;
    }
  }

  &__eyebrow {
    color: #2dd4bf;
    font-size: 12px;
    font-weight: 800;
    letter-spacing: 0.14em;
    text-transform: uppercase;
  }

  &__grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 10px;

    div {
      padding: 12px;
      border-radius: 14px;
      border: 1px solid rgba(125, 211, 252, 0.16);
      background: rgba(255, 255, 255, 0.06);
    }

    span {
      display: block;
      margin-bottom: 8px;
      color: rgba(229, 237, 255, 0.55);
      font-size: 12px;
    }

    strong {
      color: #7dd3fc;
      font-size: 13px;
      line-height: 1.5;
      word-break: break-word;
    }
  }
}

.tool-chain {
  display: flex;
  align-items: stretch;
  gap: 8px;
  overflow-x: auto;
  padding: 4px 2px 8px;
}

.tool-chain-node {
  position: relative;
  display: grid;
  grid-template-columns: auto 1fr;
  grid-template-rows: auto 1fr auto;
  gap: 8px 10px;
  min-width: 205px;
  flex: 0 0 205px;
  padding: 14px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(148, 163, 184, 0.18);
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.06);

  &.is-success {
    border-color: rgba(22, 184, 166, 0.24);
  }

  &.is-failure {
    border-color: rgba(245, 108, 108, 0.22);
  }

  &__badge {
    grid-column: 1 / -1;
    color: #4f7ee8;
    font-size: 12px;
    font-weight: 800;
    letter-spacing: 0.08em;
    font-family: 'JetBrains Mono', monospace;
  }

  &__status {
    width: 28px;
    height: 28px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: 0 0 28px;
    border-radius: 50%;
    color: #fff;
    background: #16b8a6;
    font-size: 12px;
    font-weight: 800;
  }

  &.is-failure &__status {
    background: #f56c6c;
  }

  &__body {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;

    strong {
      color: var(--el-text-color-primary);
      font-size: 14px;
      line-height: 1.3;
    }

    code {
      width: fit-content;
      max-width: 100%;
      padding: 2px 7px;
      border-radius: 999px;
      color: #4f7ee8;
      background: rgba(79, 126, 232, 0.09);
      font-size: 12px;
      font-family: 'JetBrains Mono', monospace;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    p {
      margin: 0;
      color: var(--el-text-color-secondary);
      font-size: 12px;
      line-height: 1.5;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }
  }

  &__cost {
    grid-column: 1 / -1;
    justify-self: end;
    color: var(--el-text-color-secondary);
    font-size: 12px;
    font-family: 'JetBrains Mono', monospace;
  }
}

.tool-chain-arrow {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 28px;
  color: #4f7ee8;
  font-size: 20px;
  font-weight: 800;
  opacity: 0.72;
}

@keyframes pulse-ring {
  0% { box-shadow: 0 0 0 0 rgba(45, 212, 191, 0.55); }
  70% { box-shadow: 0 0 0 12px rgba(45, 212, 191, 0); }
  100% { box-shadow: 0 0 0 0 rgba(45, 212, 191, 0); }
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
