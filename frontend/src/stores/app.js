/**
 * 应用全局状态 — 侧边栏折叠、标签页管理
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAppStore = defineStore('app', () => {
  // ---------- 侧边栏折叠状态 ----------
  const sidebarCollapsed = ref(false)

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  // ---------- 标签页管理 ----------
  const tabs = ref([])          // 已打开的标签页列表
  const activeTab = ref('')     // 当前激活的标签页路径

  /** 添加或激活标签页 */
  function addTab(route) {
    const { path, meta } = route
    // 隐藏页面不加入标签页
    if (meta.hidden) return

    const exist = tabs.value.find(t => t.path === path)
    if (!exist) {
      tabs.value.push({
        path,
        title: meta.title || path,
        closable: path !== '/dashboard' // 首页不可关闭
      })
    }
    activeTab.value = path
  }

  /** 关闭标签页 */
  function removeTab(path) {
    const idx = tabs.value.findIndex(t => t.path === path)
    if (idx === -1) return

    tabs.value.splice(idx, 1)

    // 如果关闭的是当前激活的标签，切换到前一个
    if (activeTab.value === path) {
      const next = tabs.value[idx] || tabs.value[idx - 1]
      activeTab.value = next ? next.path : ''
    }
  }

  /** 关闭其他标签页 */
  function closeOtherTabs(path) {
    tabs.value = tabs.value.filter(t => t.path === path || t.path === '/dashboard')
    activeTab.value = path
  }

  /** 关闭所有标签页（保留首页） */
  function closeAllTabs() {
    tabs.value = tabs.value.filter(t => t.path === '/dashboard')
    activeTab.value = '/dashboard'
  }

  return {
    sidebarCollapsed,
    toggleSidebar,
    tabs,
    activeTab,
    addTab,
    removeTab,
    closeOtherTabs,
    closeAllTabs
  }
})
