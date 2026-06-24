/**
 * ECharts 统一注册 composable
 * 避免各页面重复注册相同的 ECharts 模块
 */
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TitleComponent, TooltipComponent } from 'echarts/components'

let registered = false

export function useECharts() {
  if (registered) return
  use([CanvasRenderer, BarChart, LineChart, PieChart, GridComponent, LegendComponent, TitleComponent, TooltipComponent])
  registered = true
}
