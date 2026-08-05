// 应用全局状态 — 侧边栏折叠、标签页管理、主题切换
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { RouteLocationNormalizedLoaded } from 'vue-router'
import request from '@/api'

type ThemeKey = 'blue' | 'indigo' | 'emerald'
export type { ThemeKey }

interface ThemeConfigItem {
  primary: string
  primaryLight: string
  primaryDark: string
  primaryBg: string
  name: string
}

interface AppMenu {
  path: string
  name?: string
  title?: string
  icon?: string
  children?: AppMenu[]
  [key: string]: unknown
}

interface AppTab {
  path: string
  title: string
  closable: boolean
}

// 主题色配置表
const themeConfig: Record<ThemeKey, ThemeConfigItem> = {
  blue: {
    primary: '#4268F6',
    primaryLight: '#7C9CFF',
    primaryDark: '#243FC7',
    primaryBg: 'rgba(66, 104, 246, 0.10)',
    name: '极光蓝'
  },
  indigo: {
    primary: '#6366F1',
    primaryLight: '#818CF8',
    primaryDark: '#4F46E5',
    primaryBg: 'rgba(99, 102, 241, 0.10)',
    name: '靛蓝'
  },
  emerald: {
    primary: '#10B981',
    primaryLight: '#34D399',
    primaryDark: '#059669',
    primaryBg: 'rgba(16, 185, 129, 0.10)',
    name: '实验绿'
  }
}

export const useAppStore = defineStore('app', () => {
  // ---------- 侧边栏折叠状态 ----------
  const sidebarCollapsed = ref(false)

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  // ---------- 动态菜单 ----------
  const menus = ref<AppMenu[]>([])

  async function fetchMenus() {
    const res = await request.get('/system/menu/routes')
    menus.value = (res.data || []) as AppMenu[]
    return menus.value
  }

  // ---------- 标签页管理 ----------
  const tabs = ref<AppTab[]>([])          // 已打开的标签页列表
  const activeTab = ref('')     // 当前激活的标签页路径

  // 添加或激活标签页
  function addTab(route: RouteLocationNormalizedLoaded) {
    const { path, meta } = route
    // 隐藏页面不加入标签页
    if (meta.hidden) return

    const exist = tabs.value.find(t => t.path === path)
    if (!exist) {
      tabs.value.push({
        path,
        title: String(meta.title || path),
        closable: path !== '/dashboard' // 首页不可关闭
      })
    }
    activeTab.value = path
  }

  // 关闭标签页
  function removeTab(path: string) {
    const idx = tabs.value.findIndex(t => t.path === path)
    if (idx === -1) return

    tabs.value.splice(idx, 1)

    // 如果关闭的是当前激活的标签，切换到前一个
    if (activeTab.value === path) {
      const next = tabs.value[idx] || tabs.value[idx - 1]
      activeTab.value = next ? next.path : ''
    }
  }

  // 关闭其他标签页
  function closeOtherTabs(path: string) {
    tabs.value = tabs.value.filter(t => t.path === path || t.path === '/dashboard')
    activeTab.value = path
  }

  // 关闭所有标签页（保留首页）
  function closeAllTabs() {
    tabs.value = tabs.value.filter(t => t.path === '/dashboard')
    activeTab.value = '/dashboard'
  }

  // ---------- 主题切换 ----------
  const storedTheme = localStorage.getItem('theme') as ThemeKey | null
  const currentTheme = ref<ThemeKey>(storedTheme && storedTheme in themeConfig ? storedTheme : 'blue')

  // 应用主题色到 CSS 变量
  function applyTheme(themeKey: ThemeKey) {
    const theme = themeConfig[themeKey] || themeConfig.blue
    const root = document.documentElement
    root.style.setProperty('--color-primary', theme.primary)
    root.style.setProperty('--color-primary-light', theme.primaryLight)
    root.style.setProperty('--color-primary-dark', theme.primaryDark)
    root.style.setProperty('--color-primary-bg', theme.primaryBg)
    root.style.setProperty('--el-color-primary', theme.primary)
    root.style.setProperty('--el-color-primary-light-3', theme.primaryLight)
    root.style.setProperty('--el-color-primary-light-5', mixColor(theme.primary, '#ffffff', 0.5))
    root.style.setProperty('--el-color-primary-light-7', mixColor(theme.primary, '#ffffff', 0.7))
    root.style.setProperty('--el-color-primary-light-8', mixColor(theme.primary, '#ffffff', 0.8))
    root.style.setProperty('--el-color-primary-light-9', mixColor(theme.primary, '#ffffff', 0.9))
    root.style.setProperty('--el-color-primary-dark-2', theme.primaryDark)
  }

  // 颜色混合辅助函数
  function mixColor(c1: string, c2: string, weight: number) {
    const hex = (x: string) => {
      const n = parseInt(x, 16)
      return isNaN(n) ? 0 : n
    }
    const r1 = hex(c1.slice(1, 3)), g1 = hex(c1.slice(3, 5)), b1 = hex(c1.slice(5, 7))
    const r2 = hex(c2.slice(1, 3)), g2 = hex(c2.slice(3, 5)), b2 = hex(c2.slice(5, 7))
    const r = Math.round(r1 * (1 - weight) + r2 * weight)
    const g = Math.round(g1 * (1 - weight) + g2 * weight)
    const b = Math.round(b1 * (1 - weight) + b2 * weight)
    return `#${r.toString(16).padStart(2, '0')}${g.toString(16).padStart(2, '0')}${b.toString(16).padStart(2, '0')}`
  }

  // 切换主题
  function setTheme(themeKey: ThemeKey) {
    currentTheme.value = themeKey
    localStorage.setItem('theme', themeKey)
    applyTheme(themeKey)
  }

  // 获取当前主题配置
  const themeInfo = computed(() => themeConfig[currentTheme.value])

  // 获取所有可选主题
  const themeOptions = computed(() =>
    Object.entries(themeConfig).map(([key, val]) => ({ key, ...val }))
  )

  // 初始化时应用主题
  applyTheme(currentTheme.value)

  return {
    sidebarCollapsed,
    toggleSidebar,
    menus,
    fetchMenus,
    tabs,
    activeTab,
    addTab,
    removeTab,
    closeOtherTabs,
    closeAllTabs,
    currentTheme,
    themeInfo,
    themeOptions,
    setTheme
  }
})
