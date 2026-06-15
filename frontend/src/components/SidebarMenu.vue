<!--
  侧边栏菜单组件
  支持折叠/展开，选中项左侧渐变高亮条
-->
<template>
  <div class="sidebar-menu" :class="{ collapsed: appStore.sidebarCollapsed }">
    <!-- Logo 区域 -->
    <div class="sidebar-logo">
      <div class="sidebar-logo__icon">
        <svg viewBox="0 0 32 32" width="28" height="28">
          <defs>
            <linearGradient id="logoGrad" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stop-color="#5B8DEF" />
              <stop offset="100%" stop-color="#7BA5F5" />
            </linearGradient>
          </defs>
          <rect width="32" height="32" rx="8" fill="url(#logoGrad)" />
          <text x="16" y="22" text-anchor="middle" fill="white" font-size="18" font-weight="bold">B</text>
        </svg>
      </div>
      <transition name="fade">
        <span v-show="!appStore.sidebarCollapsed" class="sidebar-logo__text">后台管理系统</span>
      </transition>
    </div>

    <!-- 菜单列表 -->
    <el-menu
      :default-active="activeMenu"
      :collapse="appStore.sidebarCollapsed"
      :collapse-transition="false"
      background-color="#1D2129"
      text-color="#86909C"
      active-text-color="#5B8DEF"
      router
      class="sidebar-menu__el"
    >
      <el-menu-item v-for="menu in visibleMenus" :key="menu.id || menu.path" :index="menu.path">
        <el-icon><component :is="iconMap[menu.icon] || iconMap.Menu" /></el-icon>
        <template #title>{{ menu.title }}</template>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { Collection, Document, Edit, Folder, List, Menu, Odometer, Setting, User } from '@element-plus/icons-vue'

const route = useRoute()
const appStore = useAppStore()

const iconMap = { Collection, Document, Edit, Folder, List, Menu, Odometer, Setting, User }

const fallbackMenus = [
  { id: 1, title: '系统首页', path: '/dashboard', icon: 'Odometer', hidden: false },
  { id: 2, title: '数据列表', path: '/table', icon: 'List', hidden: false },
  { id: 3, title: '表单页面', path: '/form', icon: 'Edit', hidden: false },
  { id: 4, title: '个人中心', path: '/profile', icon: 'User', hidden: false }
]

const visibleMenus = computed(() => {
  const menus = appStore.menus.length ? appStore.menus : fallbackMenus
  return menus.filter(menu => !menu.hidden)
})

// 当前激活的菜单项
const activeMenu = computed(() => route.path)

onMounted(() => {
  appStore.fetchMenus().catch(() => {})
})
</script>

<style lang="scss" scoped>
.sidebar-menu {
  width: var(--sidebar-width);
  height: 100%;
  background: var(--color-sidebar);
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  overflow: hidden;

  &.collapsed {
    width: var(--sidebar-collapsed-width);
  }
}

/* Logo 区域 */
.sidebar-logo {
  height: var(--header-height);
  display: flex;
  align-items: center;
  padding: 0 18px;
  gap: 10px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;

  &__icon {
    flex-shrink: 0;
    display: flex;
    align-items: center;
  }

  &__text {
    font-size: 16px;
    font-weight: 600;
    color: #fff;
    white-space: nowrap;
    letter-spacing: 1px;
  }
}

/* Element Plus 菜单覆盖 */
.sidebar-menu__el {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  border-right: none;
  padding: 8px 0;

  // 菜单项
  :deep(.el-menu-item) {
    height: 48px;
    line-height: 48px;
    margin: 2px 8px;
    border-radius: 8px;
    font-size: 14px;
    transition: all 0.25s ease;
    position: relative;

    &:hover {
      background-color: var(--color-sidebar-hover) !important;
      color: #fff !important;
    }

    &.is-active {
      background: linear-gradient(135deg, rgba(91, 141, 239, 0.2), rgba(91, 141, 239, 0.08)) !important;
      color: var(--color-primary-light) !important;
      font-weight: 500;

      // 左侧高亮指示条
      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 3px;
        height: 20px;
        background: linear-gradient(180deg, var(--color-primary), var(--color-primary-light));
        border-radius: 0 3px 3px 0;
      }
    }
  }

  // 图标
  :deep(.el-icon) {
    font-size: 18px;
  }
}

/* 折叠过渡 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
