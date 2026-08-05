<!--
  数据大屏 — 全屏暗色主题，ECharts 图表自动轮播刷新
-->
<template>
  <div class="data-screen">
    <!-- 顶部标题栏 -->
    <header class="ds-header">
      <h1>毕业设计系统 · AI 智能分析答辩大屏</h1>
      <div class="ds-header__right">
        <span class="ds-time">{{ currentTime }}</span>
        <el-button text size="small" style="color: rgba(255,255,255,0.6)" @click="$router.push('/dashboard')">
          返回首页
        </el-button>
      </div>
    </header>

    <!-- 统计卡片行 -->
    <div class="ds-stats">
      <div class="ds-stat-card" v-for="card in statCards" :key="card.label">
        <div class="ds-stat-card__icon" :style="{ background: card.color }">
          <el-icon :size="24" color="#fff"><component :is="card.icon" /></el-icon>
        </div>
        <div class="ds-stat-card__info">
          <span class="ds-stat-card__label">{{ card.label }}</span>
          <span class="ds-stat-card__value">{{ formatStatValue(card) }}</span>
        </div>
      </div>
    </div>

    <!-- 图表网格 -->
    <div class="ds-charts">
      <div class="ds-chart-card">
        <div class="ds-chart-card__title">AI 查询量增长趋势</div>
        <v-chart :option="barOption" autoresize style="height: 100%" />
      </div>
      <div class="ds-chart-card">
        <div class="ds-chart-card__title">意图识别置信度趋势</div>
        <v-chart :option="lineOption" autoresize style="height: 100%" />
      </div>
      <div class="ds-chart-card">
        <div class="ds-chart-card__title">AI 意图类型分布</div>
        <v-chart :option="pieOption" autoresize style="height: 100%" />
      </div>
      <div class="ds-chart-card">
        <div class="ds-chart-card__title">工具调用状态分布</div>
        <v-chart :option="statusPieOption" autoresize style="height: 100%" />
      </div>
      <div class="ds-chart-card ds-log-card">
        <div class="ds-chart-card__title">实时 AI Pipeline 执行日志</div>
        <div class="ds-log-list">
          <div class="ds-log-item" v-for="log in recentLogs" :key="log.time + log.uri">
            <span class="ds-log-time">{{ log.time }}</span>
            <span class="ds-log-title" :title="log.title">{{ log.title || log.uri }}</span>
            <span class="ds-log-operator">{{ log.operator }}</span>
            <el-tag size="small" :type="log.status === '0' ? 'success' : 'danger'" class="ds-log-status">
              {{ log.status === '0' ? '成功' : '失败' }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { Aim, Connection, DataAnalysis, Monitor } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { useECharts } from '@/composables/useECharts'
import { use } from 'echarts/core'
import { MapChart } from 'echarts/charts'
import { VisualMapComponent, GeoComponent } from 'echarts/components'
import request from '@/api'

useECharts()
use([MapChart, VisualMapComponent, GeoComponent])

// 注册中国地图 GeoJSON（简化版省份数据）
const chinaGeo = {
  type: 'FeatureCollection',
  features: [
    { type: 'Feature', properties: { name: '北京' }, geometry: { type: 'Point', coordinates: [116.46, 39.92] } },
    { type: 'Feature', properties: { name: '上海' }, geometry: { type: 'Point', coordinates: [121.48, 31.22] } },
    { type: 'Feature', properties: { name: '广东' }, geometry: { type: 'Point', coordinates: [113.23, 23.16] } },
    { type: 'Feature', properties: { name: '浙江' }, geometry: { type: 'Point', coordinates: [120.19, 30.26] } },
    { type: 'Feature', properties: { name: '江苏' }, geometry: { type: 'Point', coordinates: [118.78, 32.04] } },
    { type: 'Feature', properties: { name: '四川' }, geometry: { type: 'Point', coordinates: [104.06, 30.67] } },
    { type: 'Feature', properties: { name: '湖北' }, geometry: { type: 'Point', coordinates: [114.31, 30.52] } },
    { type: 'Feature', properties: { name: '山东' }, geometry: { type: 'Point', coordinates: [117.00, 36.65] } }
  ]
}

// 当前时间
const currentTime = ref('')
let timeTimer: ReturnType<typeof setInterval> | null = null

function updateTime() {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', { hour12: false })
}

// 统计数据
const statCards = ref([
  { label: 'AI 查询次数', value: 12846, icon: DataAnalysis, color: 'linear-gradient(135deg, #5B8DEF, #7BA5F5)' },
  { label: '意图识别置信度', value: 94.6, suffix: '%', icon: Aim, color: 'linear-gradient(135deg, #67C23A, #85CE61)' },
  { label: '工具调用次数', value: 56800, icon: Connection, color: 'linear-gradient(135deg, #E6A23C, #F0C27A)' },
  { label: 'Pipeline 执行日志', value: 3294, icon: Monitor, color: 'linear-gradient(135deg, #16B8A6, #34D399)' }
])

function formatStatValue(card: { value: number; suffix?: string }) {
  return `${Number(card.value).toLocaleString()}${card.suffix || ''}`
}

// 图表数据
const monthlyData = ref([
  { month: '1月', value: 3200 }, { month: '2月', value: 4100 },
  { month: '3月', value: 5200 }, { month: '4月', value: 6800 },
  { month: '5月', value: 7600 }, { month: '6月', value: 9100 },
  { month: '7月', value: 10800 }, { month: '8月', value: 12600 }
])
const userTrend = ref([
  { month: '1月', value: 76 }, { month: '2月', value: 81 },
  { month: '3月', value: 84 }, { month: '4月', value: 87 },
  { month: '5月', value: 89 }, { month: '6月', value: 91 },
  { month: '7月', value: 93 }, { month: '8月', value: 95 }
])
const categoryDistribution = ref([
  { name: '数据查询', value: 46 },
  { name: '文件分析', value: 18 },
  { name: '日志分析', value: 16 },
  { name: '图表生成', value: 14 },
  { name: '通用帮助', value: 6 }
])
const statusDistribution = ref([
  { name: '成功', value: 92 },
  { name: '缓存命中', value: 58 },
  { name: '安全拦截', value: 6 },
  { name: '失败重试', value: 4 }
])

interface PipelineLog {
  time: string
  title?: string
  uri?: string
  operator: string
  status: string
}

const recentLogs = ref<PipelineLog[]>([
  { time: '10:42:31', title: 'DATA_QUERY → NL2SQL Agent → SQL 安全校验 → 查询执行', operator: 'AI', status: '0' },
  { time: '10:39:12', title: 'FILE_ANALYSIS → OCR 抽取 → 摘要生成', operator: 'File', status: '0' },
  { time: '10:35:08', title: 'SEMANTIC_CACHE 命中，跳过 LLM 生成', operator: 'Cache', status: '0' },
  { time: '10:31:55', title: '危险 SQL 被 JSqlParser AST 安全校验拦截', operator: 'Guard', status: '1' },
  { time: '10:28:20', title: 'SSE 推送 6 阶段 Pipeline 进度完成', operator: 'SSE', status: '0' }
])

// 柱状图配置
const barOption = computed(() => ({
  grid: { top: 20, right: 20, bottom: 30, left: 50 },
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: monthlyData.value.map(d => d.month), axisLabel: { color: '#8899aa' }, axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } } },
  yAxis: { type: 'value', axisLabel: { color: '#8899aa' }, splitLine: { lineStyle: { color: 'rgba(255,255,255,0.06)' } } },
  series: [{ type: 'bar', data: monthlyData.value.map(d => d.value), itemStyle: { borderRadius: [4, 4, 0, 0], color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#7BA5F5' }, { offset: 1, color: '#4F7EE8' }] } } }]
}))

// 折线图配置
const lineOption = computed(() => ({
  grid: { top: 20, right: 20, bottom: 30, left: 50 },
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: userTrend.value.map(d => d.month), axisLabel: { color: '#8899aa' }, axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } } },
  yAxis: { type: 'value', axisLabel: { color: '#8899aa' }, splitLine: { lineStyle: { color: 'rgba(255,255,255,0.06)' } } },
  series: [{ type: 'line', data: userTrend.value.map(d => d.value), smooth: true, lineStyle: { color: '#16B8A6', width: 2 }, itemStyle: { color: '#16B8A6' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(22,184,166,0.2)' }, { offset: 1, color: 'rgba(22,184,166,0)' }] } } }]
}))

// 饼图配置
const pieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, textStyle: { color: '#8899aa' } },
  series: [{ type: 'pie', radius: ['45%', '70%'], center: ['50%', '45%'], data: categoryDistribution.value, label: { color: '#8899aa' }, itemStyle: { borderColor: '#0a0e17', borderWidth: 2 } }]
}))

// 状态分布饼图配置
const statusPieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, textStyle: { color: '#8899aa' } },
  series: [{ type: 'pie', radius: ['45%', '70%'], center: ['50%', '45%'], data: statusDistribution.value, label: { color: '#8899aa' }, itemStyle: { borderColor: '#0a0e17', borderWidth: 2 } }]
}))

// 获取数据
async function fetchData() {
  try {
    const res = await request.get('/data-screen/stats')
    const data = res.data
    statCards.value[0].value = data.aiQueries || data.totalData || statCards.value[0].value
    statCards.value[1].value = data.intentConfidence || data.intentAccuracy || statCards.value[1].value
    statCards.value[2].value = data.toolCalls || data.totalLogs || statCards.value[2].value
    statCards.value[3].value = data.pipelineLogs || data.totalLogs || statCards.value[3].value
    monthlyData.value = data.aiQueryTrend || data.monthlyData || monthlyData.value
    userTrend.value = data.intentConfidenceTrend || data.intentAccuracyTrend || data.userTrend || userTrend.value
    categoryDistribution.value = data.intentDistribution || data.categoryDistribution || categoryDistribution.value
    statusDistribution.value = data.toolStatusDistribution || data.statusDistribution || statusDistribution.value
    recentLogs.value = data.aiPipelineLogs || data.recentLogs || recentLogs.value
  } catch {
    // 使用默认数据
  }
}

let refreshTimer: ReturnType<typeof setInterval> | null = null

onMounted(() => {
  updateTime()
  timeTimer = setInterval(updateTime, 1000)
  fetchData()
  refreshTimer = setInterval(fetchData, 30000)
})

onUnmounted(() => {
  if (timeTimer) clearInterval(timeTimer)
  if (refreshTimer) clearInterval(refreshTimer)
})
</script>

<style lang="scss" scoped>
.data-screen {
  height: 100vh;
  width: 100vw;
  background: var(--color-bg);
  color: var(--color-text);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  padding: 0 24px 24px;
}

.ds-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;

  h1 {
    font-size: 22px;
    font-weight: 600;
    letter-spacing: 0.04em;
    background: linear-gradient(90deg, #7BA5F5, #16B8A6);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }

  &__right {
    display: flex;
    align-items: center;
    gap: 24px;
  }
}

.ds-time {
  font-family: 'SF Mono', 'Fira Code', monospace;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.ds-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  flex-shrink: 0;
  margin-bottom: 16px;
}

.ds-stat-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;

  &__icon {
    width: 52px;
    height: 52px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  &__info {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }

  &__label {
    font-size: 13px;
    color: var(--color-text-secondary);
  }

  &__value {
    font-size: 26px;
    font-weight: 700;
    font-family: 'SF Mono', 'Fira Code', monospace;
    color: var(--color-text);
  }
}

.ds-charts {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-template-rows: 1fr 1fr;
  gap: 16px;
  min-height: 0;
}

.ds-chart-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: 12px;
  padding: 16px;
  display: flex;
  flex-direction: column;

  &__title {
    font-size: 14px;
    font-weight: 500;
    color: var(--color-text);
    margin-bottom: 8px;
    flex-shrink: 0;
  }
}

.ds-log-card {
  overflow: hidden;
}

.ds-log-list {
  flex: 1;
  overflow-y: auto;
  padding-right: 4px;
}

.ds-log-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
  border-bottom: 1px solid var(--color-border-light);
  font-size: 12px;
}

.ds-log-time {
  color: var(--color-text-placeholder);
  font-family: 'SF Mono', 'Fira Code', monospace;
  flex-shrink: 0;
  width: 70px;
}

.ds-log-title {
  color: var(--color-text);
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ds-log-operator {
  color: var(--color-text-secondary);
  flex-shrink: 0;
  width: 60px;
  text-align: right;
}

.ds-log-status {
  flex-shrink: 0;
}

@media (max-width: 1200px) {
  .ds-stats { grid-template-columns: repeat(2, 1fr); }
  .ds-charts { grid-template-columns: 1fr; grid-template-rows: repeat(4, 280px); }
}

@media (max-width: 768px) {
  .ds-stats { grid-template-columns: 1fr; }
  .ds-header h1 { font-size: 16px; }
}
</style>
