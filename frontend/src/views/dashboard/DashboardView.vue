<!--
  数据看板页 — 实时数据流动画 + 发光图表 + 脉冲指示器
  视觉方向：深色数据卡片在浅色背景上的高对比，配合发光渐变和实时脉冲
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
      <!-- Hero 区：实时状态仪表 -->
      <section class="dashboard-hero">
        <div class="hero-content">
          <div class="hero-live-indicator">
            <span class="live-pulse"></span>
            <span class="live-text">EPILOGUE AI OPS</span>
          </div>
          <h1>AI 智能分析控制中心</h1>
          <p>实时追踪自然语言查询、意图识别、工具调用与缓存命中效果</p>
          <div class="hero-chips">
            <span>NL2SQL</span>
            <span>Vision OCR</span>
            <span>Semantic Cache</span>
          </div>
        </div>
        <div class="hero-gauges">
          <div class="gauge-item">
            <svg class="gauge-ring" viewBox="0 0 100 100">
              <circle class="gauge-track" cx="50" cy="50" r="42" />
              <circle
                class="gauge-fill gauge-fill--primary"
                cx="50" cy="50" r="42"
                :stroke-dasharray="`${systemHealth * 2.64} 264`"
              />
            </svg>
            <div class="gauge-label">
              <strong>{{ systemHealth }}%</strong>
              <span>AI 服务健康</span>
            </div>
          </div>
          <div class="gauge-item">
            <svg class="gauge-ring" viewBox="0 0 100 100">
              <circle class="gauge-track" cx="50" cy="50" r="42" />
              <circle
                class="gauge-fill gauge-fill--accent"
                cx="50" cy="50" r="42"
                :stroke-dasharray="`${apiUptime * 2.64} 264`"
              />
            </svg>
            <div class="gauge-label">
              <strong>{{ apiUptime }}%</strong>
              <span>SSE 可用</span>
            </div>
          </div>
        </div>
      </section>

      <!-- 统计卡片：发光边框 + 实时跳动 -->
      <div class="stat-cards">
        <div
          v-for="(card, idx) in statCards"
          :key="card.label"
          class="stat-card"
          :class="{ 'stat-card--glow': card.trend > 10 }"
          :style="{ animationDelay: `${idx * 0.1}s` }"
        >
          <div class="stat-card__glow-border"></div>
          <div
            class="stat-card__icon"
            :style="{ background: `linear-gradient(135deg, ${card.gradient[0]}, ${card.gradient[1]})` }"
          >
            <el-icon :size="22" color="#fff"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-card__info">
            <div class="stat-card__label">{{ card.label }}</div>
            <div class="stat-card__value">
              <span class="stat-card__number" :class="{ 'number-pop': numberPopped[idx] }">
                {{ formatNumber(card.displayValue) }}
              </span>
              <span class="stat-card__trend" :class="card.trend > 0 ? 'up' : 'down'">
                <el-icon :size="12"><component :is="card.trend > 0 ? 'CaretTop' : 'CaretBottom'" /></el-icon>
                {{ Math.abs(card.trend) }}%
              </span>
            </div>
          </div>
          <!-- 迷你柱状图背景 -->
          <div class="stat-card__sparkline">
            <div
              v-for="(h, i) in card.sparkline"
              :key="i"
              class="spark-bar"
              :style="{ height: `${h}%`, animationDelay: `${i * 0.08}s` }"
            />
          </div>
        </div>
      </div>

      <!-- 图表 + 活动 左右两栏 -->
      <div class="dashboard-grid">
        <!-- 左侧：图表区 -->
        <div class="dashboard-grid__left">
          <!-- 柱状图：发光填充 + 顶部光晕 -->
          <div class="chart-card chart-card--bar">
            <div class="chart-card__header">
              <div class="chart-header-left">
                <span class="chart-card__title">AI 查询调用趋势</span>
                <span class="chart-card__live">
                  <span class="live-dot"></span>
                  实时
                </span>
              </div>
              <span class="chart-card__sub">单位：次</span>
            </div>
            <div class="bar-chart">
              <div class="bar-item" v-for="(bar, idx) in barData" :key="bar.month">
                <div class="bar-value">{{ bar.value.toLocaleString() }}</div>
                <div class="bar-fill-wrapper">
                  <div
                    class="bar-fill"
                    :class="{ 'bar-fill--glow': idx === barData.length - 1 }"
                    :style="{ height: (bar.value / maxBarValue * 100) + '%' }"
                  >
                    <div class="bar-fill__top-glow"></div>
                  </div>
                </div>
                <div class="bar-label">{{ bar.month }}</div>
              </div>
            </div>
          </div>

          <!-- 折线图：发光描边 + 动态绘制 -->
          <div class="chart-card chart-card--line">
            <div class="chart-card__header">
              <div class="chart-header-left">
                <span class="chart-card__title">意图识别准确率趋势</span>
                <span class="chart-card__live">
                  <span class="live-dot"></span>
                  实时
                </span>
              </div>
              <span class="chart-card__sub">单位：%</span>
            </div>
            <div class="line-chart">
              <svg viewBox="0 0 400 160" class="line-svg">
                <defs>
                  <linearGradient id="lineGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stop-color="#4F7EE8" stop-opacity="0.35" />
                    <stop offset="100%" stop-color="#4F7EE8" stop-opacity="0" />
                  </linearGradient>
                  <filter id="lineGlow" x="-20%" y="-20%" width="140%" height="140%">
                    <feGaussianBlur stdDeviation="3" result="blur" />
                    <feMerge>
                      <feMergeNode in="blur" />
                      <feMergeNode in="SourceGraphic" />
                    </feMerge>
                  </filter>
                </defs>
                <polygon :points="areaPoints" fill="url(#lineGrad)" />
                <polyline
                  :points="linePoints"
                  fill="none"
                  stroke="#4F7EE8"
                  stroke-width="2.5"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  filter="url(#lineGlow)"
                  class="line-path"
                />
                <circle
                  v-for="(point, idx) in lineDots"
                  :key="idx"
                  :cx="point.x"
                  :cy="point.y"
                  r="4"
                  fill="#fff"
                  stroke="#4F7EE8"
                  stroke-width="2.5"
                  class="line-dot"
                  :style="{ animationDelay: `${0.8 + idx * 0.1}s` }"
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
          <div class="chart-card activity-card">
            <div class="chart-card__header">
              <div class="chart-header-left">
                <span class="chart-card__title">AI 执行链路动态</span>
                <span class="chart-card__live">
                  <span class="live-dot"></span>
                  实时
                </span>
              </div>
            </div>
            <div class="activity-list">
              <div
                v-for="(item, idx) in activities"
                :key="item.id"
                class="activity-item"
                :class="{ 'activity-item--new': idx === 0 }"
                :style="{ animationDelay: `${idx * 0.1}s` }"
              >
                <div class="activity-item__timeline">
                  <div class="activity-item__dot" :class="`activity-item__dot--${item.type}`"></div>
                  <div v-if="idx < activities.length - 1" class="activity-item__line"></div>
                </div>
                <div class="activity-item__content">
                  <div class="activity-item__text">{{ item.content }}</div>
                  <div class="activity-item__meta">
                    <span class="activity-item__user">{{ item.user }}</span>
                    <span class="activity-item__time">{{ item.time }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 最新 AI 调用记录 -->
      <div class="table-container">
        <div class="toolbar">
          <span class="toolbar__title">最新 AI 调用记录</span>
          <el-button type="primary" size="small" round>查看更多</el-button>
        </div>
        <el-table :data="recentData" stripe style="width: 100%">
          <el-table-column type="index" label="#" width="60" align="center" />
          <el-table-column prop="name" label="用户问题" min-width="220" show-overflow-tooltip />
          <el-table-column prop="category" label="识别意图" width="140">
            <template #default="{ row }">
              <el-tag :type="row.tagType" size="small" effect="plain">{{ row.category }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="工具链" min-width="170" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.statusType" size="small" effect="plain">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="date" label="耗时" width="120" />
        </el-table>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
/**
 * 数据看板 — 实时数据流动画版
 * 特征：发光图表、脉冲指示器、数字跳动、动态绘制
 */
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'

// ---------- 加载状态 ----------
const loading = ref(true)

// ---------- 实时仪表盘 ----------
const systemHealth = ref(96)
const apiUptime = ref(99.6)

// ---------- 统计卡片数据（含 sparkline） ----------
const statCards = reactive([
  {
    label: 'AI 查询次数', value: 12846, trend: 18.5, displayValue: 0,
    icon: 'Search', gradient: ['#5B8DEF', '#7BA5F5'],
    sparkline: [40, 55, 45, 70, 60, 85, 75, 90]
  },
  {
    label: '意图识别准确率', value: 94.6, trend: 6.2, displayValue: 0,
    icon: 'Aim', gradient: ['#67C23A', '#85CE61'],
    sparkline: [30, 45, 60, 50, 80, 65, 90, 75]
  },
  {
    label: '工具调用次数', value: 56800, trend: 21.7, displayValue: 0,
    icon: 'Connection', gradient: ['#E6A23C', '#F0C27A'],
    sparkline: [42, 52, 64, 58, 72, 80, 86, 92]
  },
  {
    label: '缓存命中率', value: 72.8, trend: 15.8, displayValue: 0,
    icon: 'DataAnalysis', gradient: ['#F56C6C', '#F89898'],
    sparkline: [20, 35, 30, 55, 45, 70, 85, 95]
  }
])

const numberPopped = ref([false, false, false, false])

function formatNumber(num: number) {
  if (!Number.isInteger(num)) {
    return num.toFixed(1) + '%'
  }
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  }
  return num.toLocaleString()
}

// ---------- 数字滚动动画 ----------
let animFrameIds: number[] = []

function easeOutCubic(t: number) {
  return 1 - Math.pow(1 - t, 3)
}

function animateNumber(card: (typeof statCards)[number], duration = 1200) {
  const target = card.value
  const startTime = performance.now()

  function step(currentTime: number) {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    const eased = easeOutCubic(progress)
    card.displayValue = Number.isInteger(target) ? Math.round(target * eased) : Number((target * eased).toFixed(1))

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
  { month: '1月', value: 3200 }, { month: '2月', value: 4100 },
  { month: '3月', value: 5200 }, { month: '4月', value: 6800 },
  { month: '5月', value: 7600 }, { month: '6月', value: 9100 },
  { month: '7月', value: 10800 }, { month: '8月', value: 12600 }
]
const maxBarValue = Math.max(...barData.map(b => b.value))

// ---------- 折线图数据 ----------
const lineMonths = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月']
const lineValues = [76, 81, 84, 87, 89, 91, 93, 95]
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
  { id: 1, content: '识别 DATA_QUERY 意图并路由到 NL2SQL Agent', user: 'Intent', time: '10 分钟前', type: 'primary' },
  { id: 2, content: '完成 SQL 安全校验与只读查询执行', user: 'Tool', time: '18 分钟前', type: 'success' },
  { id: 3, content: '语义缓存命中，跳过 LLM 生成阶段', user: 'Cache', time: '30 分钟前', type: 'warning' },
  { id: 4, content: '文件分析 Pipeline 生成 OCR 摘要', user: 'File Agent', time: '1 小时前', type: 'success' },
  { id: 5, content: 'SSE 推送查询进度并完成图表渲染', user: 'Stream', time: '2 小时前', type: 'info' }
]

// ---------- 最新数据表格 ----------
const recentData = [
  { name: '统计本月各角色用户数量', category: 'DATA_QUERY', amount: 'intent → sql → validate → query', status: '已完成', tagType: '', statusType: 'success', date: '842ms' },
  { name: '分析最近登录失败日志', category: 'LOG_ANALYSIS', amount: 'intent → log_search → insight', status: '已完成', tagType: 'warning', statusType: 'success', date: '1260ms' },
  { name: '上传 PDF 并提取摘要', category: 'FILE_ANALYSIS', amount: 'detect → extract → summarize', status: '进行中', tagType: 'success', statusType: 'warning', date: '2100ms' },
  { name: '生成用户增长折线图', category: 'CHART_GENERATION', amount: 'query → chart → render', status: '已完成', tagType: 'danger', statusType: 'success', date: '980ms' },
  { name: '如何使用 AI 查询功能', category: 'GENERAL_HELP', amount: 'intent → help_template', status: '缓存命中', tagType: 'info', statusType: 'info', date: '86ms' }
]

// ---------- 生命周期 ----------
const timeoutIds: ReturnType<typeof setTimeout>[] = []

onMounted(() => {
  const t1 = setTimeout(() => {
    loading.value = false
    const t2 = setTimeout(() => {
      statCards.forEach((card, i) => {
        const t3 = setTimeout(() => {
          animateNumber(card, 1200)
          // 数字跳动完成后触发 pop 效果
          const t4 = setTimeout(() => {
            numberPopped.value[i] = true
            const t5 = setTimeout(() => { numberPopped.value[i] = false }, 400)
            timeoutIds.push(t5)
          }, 1250)
          timeoutIds.push(t4)
        }, i * 150)
        timeoutIds.push(t3)
      })
    }, 100)
    timeoutIds.push(t2)
  }, 800)
  timeoutIds.push(t1)
})

onUnmounted(() => {
  timeoutIds.forEach(id => clearTimeout(id))
  animFrameIds.forEach(id => cancelAnimationFrame(id))
})
</script>

<style lang="scss" scoped>
/* ========== Hero 区域：实时状态仪表 ========== */
.dashboard-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: var(--spacing-md);
  padding: 24px 28px;
  border-radius: 20px;
  background:
    radial-gradient(circle at 74% 28%, rgba(24, 200, 184, 0.22), transparent 34%),
    radial-gradient(circle at 12% 10%, rgba(124, 156, 255, 0.2), transparent 30%),
    linear-gradient(135deg, rgba(13, 20, 38, 0.97), rgba(26, 38, 67, 0.94));
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow:
    0 20px 40px rgba(17, 24, 39, 0.25),
    inset 0 1px 0 rgba(255, 255, 255, 0.06);
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -10%;
    width: 400px;
    height: 400px;
    background: radial-gradient(circle, rgba(66, 104, 246, 0.18), transparent 70%);
    pointer-events: none;
  }

  &::after {
    content: '';
    position: absolute;
    inset: 0;
    pointer-events: none;
    background-image:
      linear-gradient(rgba(255, 255, 255, 0.045) 1px, transparent 1px),
      linear-gradient(90deg, rgba(255, 255, 255, 0.045) 1px, transparent 1px);
    background-size: 26px 26px;
    mask-image: linear-gradient(90deg, rgba(0,0,0,0.72), transparent 80%);
  }
}

.hero-content {
  position: relative;
  z-index: 1;

  h1 {
    margin: 8px 0 6px;
    font-family: var(--font-family-display);
    font-size: 34px;
    line-height: 1.25;
    letter-spacing: -0.02em;
    color: #fff;
    font-weight: 700;
  }

  p {
    color: rgba(255, 255, 255, 0.55);
    font-size: 14px;
  }
}

.hero-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 18px;

  span {
    padding: 6px 10px;
    border: 1px solid rgba(255, 255, 255, 0.12);
    border-radius: 999px;
    color: rgba(255, 255, 255, 0.74);
    font-family: var(--font-family-mono);
    font-size: 11px;
    background: rgba(255, 255, 255, 0.06);
  }
}

.hero-live-indicator {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.live-pulse {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #16B8A6;
  box-shadow: 0 0 0 0 rgba(22, 184, 166, 0.7);
  animation: livePulse 2s ease-in-out infinite;
}

@keyframes livePulse {
  0% { box-shadow: 0 0 0 0 rgba(22, 184, 166, 0.7); }
  70% { box-shadow: 0 0 0 8px rgba(22, 184, 166, 0); }
  100% { box-shadow: 0 0 0 0 rgba(22, 184, 166, 0); }
}

.live-text {
  font-family: var(--font-family-mono);
  font-size: 11px;
  color: #16B8A6;
  letter-spacing: 0.12em;
  font-weight: 600;
}

/* 仪表盘 */
.hero-gauges {
  display: flex;
  gap: 24px;
  position: relative;
  z-index: 1;
}

.gauge-item {
  position: relative;
  width: 80px;
  height: 80px;
}

.gauge-ring {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.gauge-track {
  fill: none;
  stroke: rgba(255, 255, 255, 0.08);
  stroke-width: 8;
  stroke-linecap: round;
}

.gauge-fill {
  fill: none;
  stroke-width: 8;
  stroke-linecap: round;
  transition: stroke-dasharray 1.5s cubic-bezier(0.4, 0, 0.2, 1);

  &--primary {
    stroke: url(#gaugeGradPrimary);
  }

  &--accent {
    stroke: url(#gaugeGradAccent);
  }
}

.gauge-label {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;

  strong {
    font-family: var(--font-family-mono);
    font-size: 18px;
    color: #fff;
    font-weight: 700;
    letter-spacing: -0.02em;
  }

  span {
    font-size: 10px;
    color: rgba(255, 255, 255, 0.45);
    margin-top: 2px;
  }
}

/* ========== 统计卡片：发光边框 + 实时跳动 ========== */
.stat-card {
  background: var(--color-bg-card);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 18px;
  padding: var(--spacing-lg);
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  box-shadow: var(--shadow-card);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  overflow: hidden;
  position: relative;
  border: 1px solid rgba(255, 255, 255, 0.76);
  animation: cardSlideUp 0.6s cubic-bezier(0.16, 1, 0.3, 1) both;

  @keyframes cardSlideUp {
    from {
      opacity: 0;
      transform: translateY(20px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }

  &__glow-border {
    position: absolute;
    inset: -1px;
    border-radius: var(--radius-lg);
    opacity: 0;
    transition: opacity 0.4s ease;
    pointer-events: none;
    background: linear-gradient(135deg, rgba(79, 126, 232, 0.5), rgba(22, 184, 166, 0.3));
    z-index: 0;
  }

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 16px 40px rgba(79, 126, 232, 0.12);

    .stat-card__glow-border {
      opacity: 1;
    }
  }

  &--glow .stat-card__glow-border {
    opacity: 0.6;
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
    position: relative;
    z-index: 1;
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
    transition: transform 0.3s cubic-bezier(0.16, 1, 0.3, 1);

    &.number-pop {
      animation: numberPop 0.4s cubic-bezier(0.16, 1, 0.3, 1);
    }
  }

  @keyframes numberPop {
    0% { transform: scale(1); }
    50% { transform: scale(1.15); }
    100% { transform: scale(1); }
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

  /* 迷你柱状图背景 */
  &__sparkline {
    position: absolute;
    bottom: 0;
    right: 0;
    left: 0;
    height: 32px;
    display: flex;
    align-items: flex-end;
    justify-content: flex-end;
    gap: 3px;
    padding: 0 16px 12px;
    opacity: 0.15;
    pointer-events: none;
    z-index: 0;
  }
}

.spark-bar {
  width: 4px;
  background: linear-gradient(180deg, var(--color-primary-light), var(--color-primary));
  border-radius: 2px 2px 0 0;
  animation: sparkGrow 0.8s cubic-bezier(0.16, 1, 0.3, 1) both;

  @keyframes sparkGrow {
    from { transform: scaleY(0); }
    to { transform: scaleY(1); }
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
      font-size: 22px;
    }
  }

  .hero-gauges {
    justify-content: flex-start;
  }
}

/* ========== 图表卡片 ========== */
.chart-card {
  background: var(--color-bg-card);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 18px;
  box-shadow: var(--shadow-card);
  padding: var(--spacing-lg);
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.6);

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

  &__live {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    font-size: 11px;
    color: var(--color-accent);
    font-weight: 500;
    margin-left: 10px;
    font-family: var(--font-family-mono);
  }
}

.chart-header-left {
  display: flex;
  align-items: center;
}

.live-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--color-accent);
  box-shadow: 0 0 0 0 rgba(22, 184, 166, 0.6);
  animation: livePulse 2s ease-in-out infinite;
}

/* ========== 柱状图：发光填充 + 顶部光晕 ========== */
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
  transition: height 1s cubic-bezier(0.4, 0, 0.2, 1);
  min-height: 4px;
  position: relative;

  &__top-glow {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 20px;
    background: linear-gradient(180deg, rgba(255, 255, 255, 0.4), transparent);
    border-radius: 6px 6px 0 0;
    opacity: 0;
    transition: opacity 0.4s ease;
  }

  &:hover .bar-fill__top-glow {
    opacity: 1;
  }

  &--glow {
    background: linear-gradient(180deg, #7EA6F7, #4F7EE8, #315EC7);
    box-shadow: 0 0 20px rgba(79, 126, 232, 0.4);
    animation: barGlow 2s ease-in-out infinite alternate;

    .bar-fill__top-glow {
      opacity: 1;
    }
  }
}

@keyframes barGlow {
  from { box-shadow: 0 0 15px rgba(79, 126, 232, 0.3); }
  to { box-shadow: 0 0 25px rgba(79, 126, 232, 0.5); }
}

.bar-label {
  font-size: 11px;
  color: var(--color-text-secondary);
  margin-top: 6px;
}

/* ========== 折线图：发光描边 + 动态绘制 ========== */
.line-chart { position: relative; }
.line-svg { width: 100%; height: auto; }

.line-path {
  stroke-dasharray: 1000;
  stroke-dashoffset: 1000;
  animation: lineDraw 1.5s cubic-bezier(0.4, 0, 0.2, 1) forwards;
}

@keyframes lineDraw {
  to { stroke-dashoffset: 0; }
}

.line-dot {
  opacity: 0;
  animation: dotAppear 0.4s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

@keyframes dotAppear {
  from {
    opacity: 0;
    transform: scale(0);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.line-labels {
  display: flex;
  justify-content: space-between;
  padding: 0 5%;
  margin-top: 4px;

  span { font-size: 11px; color: var(--color-text-secondary); }
}

/* ========== 活动时间线：自定义样式 ========== */
.activity-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.activity-list {
  flex: 1;
  padding: 4px 0;
}

.activity-item {
  display: flex;
  gap: 14px;
  padding: 12px 0;
  animation: activitySlideIn 0.5s cubic-bezier(0.16, 1, 0.3, 1) both;

  @keyframes activitySlideIn {
    from {
      opacity: 0;
      transform: translateX(-10px);
    }
    to {
      opacity: 1;
      transform: translateX(0);
    }
  }

  &--new {
    .activity-item__dot {
      animation: newDotPulse 2s ease-in-out infinite;
    }
  }

  &__timeline {
    display: flex;
    flex-direction: column;
    align-items: center;
    flex-shrink: 0;
    width: 20px;
  }

  &__dot {
    width: 10px;
    height: 10px;
    border-radius: 50%;
    border: 2.5px solid;
    background: #fff;
    flex-shrink: 0;

    &--primary {
      border-color: var(--color-primary);
      box-shadow: 0 0 0 3px rgba(79, 126, 232, 0.12);
    }

    &--success {
      border-color: var(--color-success);
      box-shadow: 0 0 0 3px rgba(103, 194, 58, 0.12);
    }

    &--warning {
      border-color: var(--color-warning);
      box-shadow: 0 0 0 3px rgba(230, 162, 60, 0.12);
    }

    &--info {
      border-color: var(--color-info);
      box-shadow: 0 0 0 3px rgba(144, 147, 153, 0.12);
    }
  }

  &__line {
    flex: 1;
    width: 1.5px;
    background: linear-gradient(180deg, var(--color-border), transparent);
    margin-top: 4px;
    min-height: 20px;
  }

  &__content {
    flex: 1;
    min-width: 0;
    padding-top: 1px;
  }

  &__text {
    font-size: 13px;
    color: var(--color-text);
    line-height: 1.5;
    margin-bottom: 4px;
  }

  &__meta {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  &__user {
    font-size: 12px;
    color: var(--color-primary);
    font-weight: 500;
  }

  &__time {
    font-size: 11px;
    color: var(--color-text-placeholder);
  }
}

@keyframes newDotPulse {
  0%, 100% { box-shadow: 0 0 0 3px rgba(79, 126, 232, 0.12); }
  50% { box-shadow: 0 0 0 6px rgba(79, 126, 232, 0.06); }
}

/* ========== 表格容器 ========== */
.table-container {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: var(--spacing-lg);
  border: 1px solid rgba(255, 255, 255, 0.6);
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--spacing-md);

  &__title {
    font-size: 16px;
    font-weight: 600;
    color: var(--color-text);
  }
}
</style>
