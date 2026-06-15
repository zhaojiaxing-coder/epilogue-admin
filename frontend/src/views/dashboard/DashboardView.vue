<!--
  数据看板页 — 统计卡片 + 简易图表 + 最新数据表格
-->
<template>
  <div class="page-container">
    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card" v-for="card in statCards" :key="card.label">
        <div class="stat-card__icon" :style="{ background: card.bg }">
          <el-icon :size="22" :color="card.color"><component :is="card.icon" /></el-icon>
        </div>
        <div class="stat-card__info">
          <div class="stat-card__label">{{ card.label }}</div>
          <div class="stat-card__value">
            <span class="stat-card__number">{{ card.value }}</span>
            <span class="stat-card__trend" :class="card.trend > 0 ? 'up' : 'down'">
              <el-icon :size="12"><component :is="card.trend > 0 ? 'CaretTop' : 'CaretBottom'" /></el-icon>
              {{ Math.abs(card.trend) }}%
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="chart-row">
      <!-- 柱状图 -->
      <div class="chart-card">
        <div class="chart-card__header">
          <span class="chart-card__title">月度访问量</span>
          <span class="chart-card__sub">单位：次</span>
        </div>
        <div class="bar-chart">
          <div class="bar-item" v-for="bar in barData" :key="bar.month">
            <div class="bar-value">{{ bar.value }}</div>
            <div class="bar-fill-wrapper">
              <div
                class="bar-fill"
                :style="{ height: (bar.value / maxBarValue * 100) + '%' }"
              ></div>
            </div>
            <div class="bar-label">{{ bar.month }}</div>
          </div>
        </div>
      </div>

      <!-- 折线图区域 -->
      <div class="chart-card">
        <div class="chart-card__header">
          <span class="chart-card__title">用户增长趋势</span>
          <span class="chart-card__sub">单位：人</span>
        </div>
        <div class="line-chart">
          <svg viewBox="0 0 400 160" class="line-svg">
            <defs>
              <linearGradient id="lineGrad" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stop-color="#5B8DEF" stop-opacity="0.2" />
                <stop offset="100%" stop-color="#5B8DEF" stop-opacity="0" />
              </linearGradient>
            </defs>
            <polygon :points="areaPoints" fill="url(#lineGrad)" />
            <polyline :points="linePoints" fill="none" stroke="#5B8DEF" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" />
            <circle
              v-for="(point, idx) in lineDots"
              :key="idx"
              :cx="point.x"
              :cy="point.y"
              r="4"
              fill="#fff"
              stroke="#5B8DEF"
              stroke-width="2.5"
            />
          </svg>
          <div class="line-labels">
            <span v-for="m in lineMonths" :key="m">{{ m }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 最新数据表格 -->
    <div class="table-container">
      <div class="toolbar">
        <span class="toolbar__title">最新数据</span>
        <el-button type="primary" size="small">查看更多</el-button>
      </div>
      <el-table :data="recentData" stripe style="width: 100%">
        <el-table-column type="index" label="#" width="60" align="center" />
        <el-table-column prop="name" label="名称" min-width="150" />
        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <el-tag :type="row.tagType" size="small">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120" sortable />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.statusType" size="small" effect="plain">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="date" label="日期" width="140" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

// 统计卡片数据
const statCards = [
  { label: '总用户数', value: '12,846', trend: 12.5, icon: 'UserFilled', color: '#5B8DEF', bg: 'rgba(91,141,239,0.1)' },
  { label: '订单总量', value: '8,234', trend: 8.2, icon: 'ShoppingCart', color: '#67C23A', bg: 'rgba(103,194,58,0.1)' },
  { label: '销售额', value: '¥56.8万', trend: -3.1, icon: 'Coin', color: '#E6A23C', bg: 'rgba(230,162,60,0.1)' },
  { label: '转化率', value: '24.6%', trend: 15.8, icon: 'TrendCharts', color: '#F56C6C', bg: 'rgba(245,108,108,0.1)' }
]

// 柱状图数据
const barData = [
  { month: '1月', value: 3200 },
  { month: '2月', value: 2800 },
  { month: '3月', value: 4500 },
  { month: '4月', value: 3800 },
  { month: '5月', value: 5200 },
  { month: '6月', value: 6100 },
  { month: '7月', value: 5800 },
  { month: '8月', value: 7200 }
]

const maxBarValue = Math.max(...barData.map(b => b.value))

// 折线图数据
const lineMonths = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月']
const lineValues = [120, 280, 450, 620, 890, 1100, 1450, 1680]
const maxLine = Math.max(...lineValues)
const W = 400, H = 160, PAD = 20

const lineDots = computed(() =>
  lineValues.map((v, i) => ({
    x: PAD + (i / (lineValues.length - 1)) * (W - 2 * PAD),
    y: H - PAD - (v / maxLine) * (H - 2 * PAD)
  }))
)

const linePoints = computed(() =>
  lineDots.value.map(d => `${d.x},${d.y}`).join(' ')
)

const areaPoints = computed(() => {
  const dots = lineDots.value
  return `${dots[0].x},${H - PAD} ` + dots.map(d => `${d.x},${d.y}`).join(' ') + ` ${dots[dots.length - 1].x},${H - PAD}`
})

// 最新数据表格
const recentData = [
  { name: '项目 Alpha', category: '科技', amount: '¥12,500', status: '已完成', tagType: '', statusType: 'success', date: '2024-06-01' },
  { name: '项目 Beta', category: '教育', amount: '¥8,200', status: '进行中', tagType: 'warning', statusType: '', date: '2024-06-03' },
  { name: '项目 Gamma', category: '金融', amount: '¥23,100', status: '待审核', tagType: 'danger', statusType: 'warning', date: '2024-06-05' },
  { name: '项目 Delta', category: '医疗', amount: '¥15,800', status: '已完成', tagType: '', statusType: 'success', date: '2024-06-08' },
  { name: '项目 Epsilon', category: '零售', amount: '¥6,400', status: '已取消', tagType: 'info', statusType: 'info', date: '2024-06-10' }
]
</script>

<style lang="scss" scoped>
.stat-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  box-shadow: var(--shadow-card);
  transition: all 0.3s ease;
  cursor: pointer;

  &:hover {
    transform: translateY(-4px);
    box-shadow: var(--shadow-card-hover);
  }

  &__icon {
    width: 52px;
    height: 52px;
    border-radius: var(--radius-lg);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  &__info { flex: 1; min-width: 0; }

  &__label {
    font-size: 13px;
    color: var(--color-text-secondary);
    margin-bottom: 6px;
  }

  &__value {
    display: flex;
    align-items: baseline;
    gap: 8px;
  }

  &__number {
    font-size: 24px;
    font-weight: 700;
    color: var(--color-text);
    font-family: var(--font-family-mono);
  }

  &__trend {
    font-size: 12px;
    display: flex;
    align-items: center;
    gap: 2px;

    &.up { color: var(--color-success); }
    &.down { color: var(--color-danger); }
  }
}

.chart-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-md);
}

@media (max-width: 900px) {
  .chart-row { grid-template-columns: 1fr; }
}

.chart-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: var(--spacing-lg);

  &__header {
    display: flex;
    align-items: baseline;
    gap: 8px;
    margin-bottom: var(--spacing-lg);
  }

  &__title { font-size: 15px; font-weight: 600; color: var(--color-text); }
  &__sub { font-size: 12px; color: var(--color-text-secondary); }
}

.bar-chart {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  height: 180px;
  gap: 4px;
}

.bar-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  height: 100%;
}

.bar-value {
  font-size: 11px;
  color: var(--color-text-secondary);
  margin-bottom: 4px;
  font-family: var(--font-family-mono);
}

.bar-fill-wrapper {
  flex: 1;
  width: 100%;
  max-width: 36px;
  display: flex;
  align-items: flex-end;
  background: var(--color-bg);
  border-radius: 6px 6px 0 0;
  overflow: hidden;
}

.bar-fill {
  width: 100%;
  background: linear-gradient(180deg, var(--color-primary-light), var(--color-primary));
  border-radius: 6px 6px 0 0;
  transition: height 0.6s ease;
  min-height: 4px;
}

.bar-label {
  font-size: 11px;
  color: var(--color-text-secondary);
  margin-top: 6px;
}

.line-chart { position: relative; }

.line-svg { width: 100%; height: auto; }

.line-labels {
  display: flex;
  justify-content: space-between;
  padding: 0 5%;
  margin-top: 4px;

  span { font-size: 11px; color: var(--color-text-secondary); }
}
</style>
