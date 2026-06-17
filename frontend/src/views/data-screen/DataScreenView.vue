<!--
  数据大屏 — 全屏暗色主题，ECharts 图表自动轮播刷新
-->
<template>
  <div class="data-screen">
    <!-- 顶部标题栏 -->
    <header class="ds-header">
      <h1>毕业设计系统 · 数据大屏</h1>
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
          <span class="ds-stat-card__value">{{ card.value.toLocaleString() }}</span>
        </div>
      </div>
    </div>

    <!-- 图表网格 -->
    <div class="ds-charts">
      <div class="ds-chart-card">
        <div class="ds-chart-card__title">月度销售额</div>
        <v-chart :option="barOption" autoresize style="height: 100%" />
      </div>
      <div class="ds-chart-card">
        <div class="ds-chart-card__title">用户增长趋势</div>
        <v-chart :option="lineOption" autoresize style="height: 100%" />
      </div>
      <div class="ds-chart-card">
        <div class="ds-chart-card__title">分类占比</div>
        <v-chart :option="pieOption" autoresize style="height: 100%" />
      </div>
      <div class="ds-chart-card">
        <div class="ds-chart-card__title">状态分布</div>
        <v-chart :option="statusPieOption" autoresize style="height: 100%" />
      </div>
      <div class="ds-chart-card ds-log-card">
        <div class="ds-chart-card__title">最近操作日志</div>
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

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { UserFilled, ShoppingCart, Coin, Monitor } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, LineChart, PieChart, MapChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TitleComponent, TooltipComponent, VisualMapComponent, GeoComponent } from 'echarts/components'
import request from '@/api'

use([CanvasRenderer, BarChart, LineChart, PieChart, MapChart, GridComponent, LegendComponent, TitleComponent, TooltipComponent, VisualMapComponent, GeoComponent])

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
let timeTimer = null

function updateTime() {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', { hour12: false })
}

// 统计数据
const statCards = ref([
  { label: '总用户数', value: 0, icon: UserFilled, color: 'linear-gradient(135deg, #5B8DEF, #7BA5F5)' },
  { label: '数据总量', value: 0, icon: ShoppingCart, color: 'linear-gradient(135deg, #67C23A, #85CE61)' },
  { label: '文件总数', value: 0, icon: Coin, color: 'linear-gradient(135deg, #E6A23C, #F0C27A)' },
  { label: '操作日志', value: 0, icon: Monitor, color: 'linear-gradient(135deg, #16B8A6, #34D399)' }
])

// 图表数据
const monthlyData = ref([])
const userTrend = ref([])
const categoryDistribution = ref([])
const statusDistribution = ref([])
const recentLogs = ref([])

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
    statCards.value[0].value = data.totalUsers
    statCards.value[1].value = data.totalData
    statCards.value[2].value = data.totalFiles
    statCards.value[3].value = data.totalLogs
    monthlyData.value = data.monthlyData
    userTrend.value = data.userTrend
    categoryDistribution.value = data.categoryDistribution
    statusDistribution.value = data.statusDistribution
    recentLogs.value = data.recentLogs || []
  } catch {
    // 使用默认数据
  }
}

let refreshTimer = null

onMounted(() => {
  updateTime()
  timeTimer = setInterval(updateTime, 1000)
  fetchData()
  refreshTimer = setInterval(fetchData, 30000)
})

onUnmounted(() => {
  clearInterval(timeTimer)
  clearInterval(refreshTimer)
})
</script>

<style lang="scss" scoped>
.data-screen {
  height: 100vh;
  width: 100vw;
  background: #0a0e17;
  color: #fff;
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
  color: rgba(255, 255, 255, 0.6);
}

.ds-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  flex-shrink: 0;
  margin-bottom: 16px;
}

.ds-stat-card {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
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
    color: rgba(255, 255, 255, 0.5);
  }

  &__value {
    font-size: 26px;
    font-weight: 700;
    font-family: 'SF Mono', 'Fira Code', monospace;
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
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 12px;
  padding: 16px;
  display: flex;
  flex-direction: column;

  &__title {
    font-size: 14px;
    font-weight: 500;
    color: rgba(255, 255, 255, 0.7);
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
  border-bottom: 1px solid rgba(255, 255, 255, 0.04);
  font-size: 12px;
}

.ds-log-time {
  color: rgba(255, 255, 255, 0.35);
  font-family: 'SF Mono', 'Fira Code', monospace;
  flex-shrink: 0;
  width: 70px;
}

.ds-log-title {
  color: rgba(255, 255, 255, 0.7);
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ds-log-operator {
  color: rgba(255, 255, 255, 0.45);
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
