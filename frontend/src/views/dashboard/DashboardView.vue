<!--
  数据看板页 — 骨架屏加载 + 数字滚动动画 + 渐变图标 + 左右两栏布局 + 毛玻璃效果
-->
<template>
  <div class="page-container">
    <!-- ========== 骨架屏加载态 ========== -->
    <template v-if="loading">
      <div class="stat-cards">
        <div v-for="i in 4" :key="i" class="stat-card-skeleton">
          <div class="skeleton skeleton-icon"></div>
          <div style="flex:1">
            <div class="skeleton skeleton-text"></div>
            <div class="skeleton skeleton-number"></div>
          </div>
        </div>
      </div>
      <div class="chart-skeleton-row">
        <div class="skeleton chart-skeleton"></div>
        <div class="skeleton chart-skeleton"></div>
      </div>
      <div class="skeleton chart-skeleton" style="height:200px"></div>
    </template>

    <!-- ========== 真实内容 ========== -->
    <template v-else>
      <section class="dashboard-hero glass-card">
        <div>
          <p class="section-eyebrow">Graduation admin blueprint</p>
          <h1>通用后台模板控制台</h1>
          <p>用一套稳定的管理基础能力承接不同毕业设计主题：数据、表单、文件、菜单与系统配置都可以继续扩展。</p>
        </div>
        <div class="hero-meter">
          <span>Ready</span>
          <strong>92%</strong>
        </div>
      </section>

      <!-- 统计卡片 -->
      <div class="stat-cards">
        <div
          v-for="card in statCards"
          :key="card.label"
          class="stat-card glass-card"
        >
          <div
            class="stat-card__icon"
            :style="{ background: `linear-gradient(135deg, ${card.gradient[0]}, ${card.gradient[1]})` }"
          >
            <el-icon :size="22" color="#fff"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-card__info">
            <div class="stat-card__label">{{ card.label }}</div>
            <div class="stat-card__value">
              <span class="stat-card__number">{{ card.displayValue }}</span>
              <span class="stat-card__trend" :class="card.trend > 0 ? 'up' : 'down'">
                <el-icon :size="12"><component :is="card.trend > 0 ? 'CaretTop' : 'CaretBottom'" /></el-icon>
                {{ Math.abs(card.trend) }}%
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 图表 + 活动 左右两栏 -->
      <div class="dashboard-grid">
        <!-- 左侧：图表区 -->
        <div class="dashboard-grid__left">
          <!-- 柱状图 -->
          <div class="chart-card glass-card">
            <div class="chart-card__header">
              <span class="chart-card__title">月度访问量</span>
              <span class="chart-card__sub">单位：次</span>
            </div>
            <div class="bar-chart">
              <div class="bar-item" v-for="bar in barData" :key="bar.month">
                <div class="bar-value">{{ bar.value.toLocaleString() }}</div>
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

          <!-- 折线图 -->
          <div class="chart-card glass-card">
            <div class="chart-card__header">
              <span class="chart-card__title">用户增长趋势</span>
              <span class="chart-card__sub">单位：人</span>
            </div>
            <div class="line-chart">
              <svg viewBox="0 0 400 160" class="line-svg">
                <defs>
                  <linearGradient id="lineGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stop-color="var(--color-primary)" stop-opacity="0.2" />
                    <stop offset="100%" stop-color="var(--color-primary)" stop-opacity="0" />
                  </linearGradient>
                </defs>
                <polygon :points="areaPoints" fill="url(#lineGrad)" />
                <polyline
                  :points="linePoints"
                  fill="none"
                  stroke="var(--color-primary)"
                  stroke-width="2.5"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                />
                <circle
                  v-for="(point, idx) in lineDots"
                  :key="idx"
                  :cx="point.x"
                  :cy="point.y"
                  r="4"
                  fill="#fff"
                  stroke="var(--color-primary)"
                  stroke-width="2.5"
                />
              </svg>
              <div class="line-labels">
                <span v-for="m in lineMonths" :key="m">{{ m }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧：最近活动 -->
        <div class="dashboard-grid__right">
          <div class="chart-card glass-card activity-card">
            <div class="chart-card__header">
              <span class="chart-card__title">最近活动</span>
              <el-tag size="small" round>实时</el-tag>
            </div>
            <el-timeline class="activity-timeline">
              <el-timeline-item
                v-for="item in activities"
                :key="item.id"
                :timestamp="item.time"
                :type="item.type"
                placement="top"
                size="large"
              >
                <span class="activity-content">{{ item.content }}</span>
                <span class="activity-user">{{ item.user }}</span>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>
      </div>

      <!-- 最新数据表格 -->
      <div class="table-container glass-card">
        <div class="toolbar">
          <span class="toolbar__title">最新数据</span>
          <el-button type="primary" size="small" round>查看更多</el-button>
        </div>
        <el-table :data="recentData" stripe style="width: 100%">
          <el-table-column type="index" label="#" width="60" align="center" />
          <el-table-column prop="name" label="名称" min-width="150" show-overflow-tooltip />
          <el-table-column prop="category" label="分类" width="120">
            <template #default="{ row }">
              <el-tag :type="row.tagType" size="small" effect="plain">{{ row.category }}</el-tag>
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
    </template>
  </div>
</template>

<script setup>
/**
 * 数据看板 — 组合式 API
 * 骨架屏加载 → 数字滚动动画 → 图表渲染
 */
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'

// ---------- 加载状态 ----------
const loading = ref(true)

// ---------- 统计卡片数据 ----------
const statCards = reactive([
  {
    label: '总用户数', value: 12846, trend: 12.5, displayValue: 0,
    icon: 'UserFilled', gradient: ['#5B8DEF', '#7BA5F5']
  },
  {
    label: '订单总量', value: 8234, trend: 8.2, displayValue: 0,
    icon: 'ShoppingCart', gradient: ['#67C23A', '#85CE61']
  },
  {
    label: '销售额', value: 568000, trend: -3.1, displayValue: 0,
    icon: 'Coin', gradient: ['#E6A23C', '#F0C27A']
  },
  {
    label: '转化率', value: 24.6, trend: 15.8, displayValue: 0,
    icon: 'TrendCharts', gradient: ['#F56C6C', '#F89898']
  }
])

// ---------- 数字滚动动画 ----------
let animFrameIds = []

// easeOutCubic 缓动函数
function easeOutCubic(t) {
  return 1 - Math.pow(1 - t, 3)
}

// 启动单个数字的递增动画
function animateNumber(card, duration = 1200) {
  const target = card.value
  const startTime = performance.now()

  function step(currentTime) {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    const eased = easeOutCubic(progress)
    card.displayValue = Math.round(target * eased)

    if (progress < 1) {
      animFrameIds.push(requestAnimationFrame(step))
    } else {
      card.displayValue = target
    }
  }

  animFrameIds.push(requestAnimationFrame(step))
}

// ---------- 柱状图数据 ----------
const barData = [
  { month: '1月', value: 3200 }, { month: '2月', value: 2800 },
  { month: '3月', value: 4500 }, { month: '4月', value: 3800 },
  { month: '5月', value: 5200 }, { month: '6月', value: 6100 },
  { month: '7月', value: 5800 }, { month: '8月', value: 7200 }
]
const maxBarValue = Math.max(...barData.map(b => b.value))

// ---------- 折线图数据 ----------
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
  return `${dots[0].x},${H - PAD} ` +
    dots.map(d => `${d.x},${d.y}`).join(' ') +
    ` ${dots[dots.length - 1].x},${H - PAD}`
})

// ---------- 最近活动 ----------
const activities = [
  { id: 1, content: '新增了项目「智能数据分析平台」', user: '管理员', time: '10 分钟前', type: 'primary' },
  { id: 2, content: '更新了用户权限配置', user: '系统', time: '30 分钟前', type: 'success' },
  { id: 3, content: '完成了月度数据报表导出', user: '张三', time: '1 小时前', type: 'warning' },
  { id: 4, content: '审核通过了项目「在线教育系统」', user: '李四', time: '2 小时前', type: 'success' },
  { id: 5, content: '系统自动备份数据库完成', user: '系统', time: '3 小时前', type: 'info' }
]

// ---------- 最新数据表格 ----------
const recentData = [
  { name: '项目 Alpha', category: '科技', amount: '¥12,500', status: '已完成', tagType: '', statusType: 'success', date: '2024-06-01' },
  { name: '项目 Beta', category: '教育', amount: '¥8,200', status: '进行中', tagType: 'warning', statusType: '', date: '2024-06-03' },
  { name: '项目 Gamma', category: '金融', amount: '¥23,100', status: '待审核', tagType: 'danger', statusType: 'warning', date: '2024-06-05' },
  { name: '项目 Delta', category: '医疗', amount: '¥15,800', status: '已完成', tagType: '', statusType: 'success', date: '2024-06-08' },
  { name: '项目 Epsilon', category: '零售', amount: '¥6,400', status: '已取消', tagType: 'info', statusType: 'info', date: '2024-06-10' }
]

// ---------- 生命周期 ----------
const timeoutIds = []

onMounted(() => {
  // 模拟数据加载
  const t1 = setTimeout(() => {
    loading.value = false
    // 加载完成后启动数字动画
    const t2 = setTimeout(() => {
      statCards.forEach((card, i) => {
        const t3 = setTimeout(() => animateNumber(card, 1200), i * 150)
        timeoutIds.push(t3)
      })
    }, 100)
    timeoutIds.push(t2)
  }, 800)
  timeoutIds.push(t1)
})

onUnmounted(() => {
  // 清理所有定时器和动画帧
  timeoutIds.forEach(id => clearTimeout(id))
  animFrameIds.forEach(id => cancelAnimationFrame(id))
})
</script>

<style lang="scss" scoped>
/* ========== 统计卡片 ========== */
.stat-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  box-shadow: var(--shadow-card);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  overflow: hidden;
  position: relative;

  // 卡片右上角装饰光晕
  &::after {
    content: '';
    position: absolute;
    top: -20px;
    right: -20px;
    width: 80px;
    height: 80px;
    border-radius: 50%;
    background: var(--color-primary-bg);
    opacity: 0;
    transition: all 0.4s ease;
  }

  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 12px 28px rgba(91, 141, 239, 0.15);

    &::after {
      opacity: 1;
      transform: scale(1.5);
    }
  }

  &__icon {
    width: 52px;
    height: 52px;
    border-radius: var(--radius-lg);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  &__info {
    flex: 1;
    min-width: 0;
    position: relative;
    z-index: 1;
  }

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
    font-size: 26px;
    font-weight: 700;
    color: var(--color-text);
    font-family: var(--font-family-mono);
    letter-spacing: -0.5px;
  }

  &__trend {
    font-size: 12px;
    display: flex;
    align-items: center;
    gap: 2px;
    font-weight: 500;

    &.up { color: var(--color-success); }
    &.down { color: var(--color-danger); }
  }
}

.dashboard-hero {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: var(--spacing-md);
  padding: 26px 28px;
  border-radius: 22px;
  background:
    linear-gradient(135deg, rgba(79, 126, 232, 0.14), rgba(22, 184, 166, 0.08)),
    repeating-linear-gradient(90deg, rgba(79, 126, 232, 0.13) 0 1px, transparent 1px 22px),
    rgba(255, 255, 255, 0.86) !important;

  h1 {
    margin: 8px 0;
    font-size: 28px;
    line-height: 1.25;
    letter-spacing: -0.02em;
    color: var(--color-text);
  }

  p:not(.section-eyebrow) {
    max-width: 680px;
    color: var(--color-text-secondary);
    line-height: 1.7;
  }
}

.hero-meter {
  min-width: 132px;
  padding: 16px;
  border-radius: 18px;
  background: rgba(17, 24, 39, 0.88);
  color: #fff;
  text-align: right;
  box-shadow: 0 18px 36px rgba(17, 24, 39, 0.18);

  span {
    display: block;
    margin-bottom: 4px;
    font-family: var(--font-family-mono);
    font-size: 12px;
    color: rgba(255, 255, 255, 0.62);
    text-transform: uppercase;
    letter-spacing: 0.14em;
  }

  strong {
    font-family: var(--font-family-mono);
    font-size: 30px;
    letter-spacing: -0.04em;
  }
}

/* ========== 左右两栏布局 ========== */
.dashboard-grid {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-md);

  &__left {
    display: flex;
    flex-direction: column;
    gap: var(--spacing-md);
  }

  &__right {
    display: flex;
  }
}

@media (max-width: 1100px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .dashboard-hero {
    flex-direction: column;
    align-items: stretch;

    h1 {
      font-size: 23px;
    }
  }

  .hero-meter {
    text-align: left;
  }
}

/* ========== 图表卡片 ========== */
.chart-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: var(--spacing-lg);
  transition: all 0.3s ease;

  &:hover {
    box-shadow: var(--shadow-card-hover);
  }

  &__header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: var(--spacing-lg);
  }

  &__title {
    font-size: 15px;
    font-weight: 600;
    color: var(--color-text);
  }

  &__sub {
    font-size: 12px;
    color: var(--color-text-secondary);
  }
}

/* ========== 柱状图 ========== */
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
  transition: height 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  min-height: 4px;
}

.bar-label {
  font-size: 11px;
  color: var(--color-text-secondary);
  margin-top: 6px;
}

/* ========== 折线图 ========== */
.line-chart { position: relative; }
.line-svg { width: 100%; height: auto; }

.line-labels {
  display: flex;
  justify-content: space-between;
  padding: 0 5%;
  margin-top: 4px;

  span { font-size: 11px; color: var(--color-text-secondary); }
}

/* ========== 活动时间线 ========== */
.activity-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.activity-timeline {
  flex: 1;
  padding: 8px 0;
}

.activity-content {
  font-size: 13px;
  color: var(--color-text);
  display: block;
  margin-bottom: 2px;
}

.activity-user {
  font-size: 12px;
  color: var(--color-text-secondary);
}
</style>
