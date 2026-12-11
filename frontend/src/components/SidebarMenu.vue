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
          <path d="M9 10h14v3H9zm0 6h14v3H9zm0 6h9v3H9z" fill="white" />
        </svg>
      </div>
      <transition name="fade">
        <span v-show="!appStore.sidebarCollapsed" class="sidebar-logo__text">Epilogue AI</span>
      </transition>
    </div>

    <!-- 菜单列表 -->
    <el-menu
      :default-active="activeMenu"
      :collapse="appStore.sidebarCollapsed"
      :collapse-transition="false"
      background-color="#111827"
      text-color="#86909C"
      active-text-color="#5B8DEF"
      router
      class="sidebar-menu__el"
    >
      <el-menu-item v-for="menu in visibleMenus" :key="menu.id || menu.path" :index="menu.path">
        <el-icon><component :is="iconMap[menu.icon || 'Menu'] || iconMap.Menu" /></el-icon>
        <template #title>{{ menu.title }}</template>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import type { Component } from 'vue'
import { ChatDotRound, Collection, DataAnalysis, Document, Edit, Folder, List, Menu, Odometer, Picture, Setting, User, UserFilled } from '@element-plus/icons-vue'

const route = useRoute()
const appStore = useAppStore()
const userStore = useUserStore()

const iconMap: Record<string, Component> = { ChatDotRound, Collection, DataAnalysis, Document, Edit, Folder, List, Menu, Odometer, Picture, Setting, User, UserFilled }

const fallbackMenus = [
  { id: 1, title: '系统首页', path: '/dashboard', icon: 'Odometer', hidden: false },
  { id: 2, title: '数据列表', path: '/table', icon: 'List', hidden: false },
  { id: 3, title: '表单页面', path: '/form', icon: 'Edit', hidden: false },
  { id: 4, title: '个人中心', path: '/profile', icon: 'User', hidden: false },
  { id: 5, title: 'AI 智能查询', path: '/ai-query', icon: 'ChatDotRound', hidden: false },
  { id: 6, title: 'AI 文件分析', path: '/ai-file', icon: 'Picture', hidden: false },
  { id: 7, title: '用户管理', path: '/user', icon: 'UserFilled', hidden: false },
  { id: 8, title: '操作日志', path: '/operation-log', icon: 'Document', hidden: false },
  { id: 9, title: '文件管理', path: '/file', icon: 'Folder', hidden: false },
  { id: 10, title: '字典管理', path: '/dict', icon: 'Collection', hidden: false },
  { id: 11, title: '参数配置', path: '/config', icon: 'Setting', hidden: false },
  { id: 12, title: '数据大屏', path: '/data-screen', icon: 'DataAnalysis', hidden: false }
]

// 与后端 MenuServiceImpl.ADMIN_ONLY_PATHS 保持一致：普通用户不展示管理员入口
const ADMIN_ONLY_PATHS = ['/operation-log', '/dict', '/config', '/user', '/ai-query']

const visibleMenus = computed(() => {
  const menus = appStore.menus.length ? appStore.menus : fallbackMenus
  return menus.filter(menu => !menu.hidden && (userStore.isAdmin || !ADMIN_ONLY_PATHS.includes(menu.path)))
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
  background:
    radial-gradient(circle at 24px 18px, rgba(24, 200, 184, 0.22), transparent 90px),
    linear-gradient(180deg, rgba(66, 104, 246, 0.18), transparent 260px),
    var(--color-sidebar);
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  overflow: hidden;
  position: relative;

  &::after {
    content: '';
    position: absolute;
    inset: 0;
    pointer-events: none;
    background-image:
      linear-gradient(rgba(255, 255, 255, 0.035) 1px, transparent 1px),
      linear-gradient(90deg, rgba(255, 255, 255, 0.035) 1px, transparent 1px);
    background-size: 22px 22px;
    mask-image: linear-gradient(180deg, rgba(0, 0, 0, 0.8), transparent 72%);
  }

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
  position: relative;
  z-index: 1;

  &__icon {
    flex-shrink: 0;
    display: flex;
    align-items: center;
    filter: drop-shadow(0 10px 18px rgba(66, 104, 246, 0.25));
  }

  &__text {
    font-family: var(--font-family-display);
    font-size: 17px;
    font-weight: 700;
    color: #fff;
    white-space: nowrap;
    letter-spacing: 0.02em;
  }
}

/* Element Plus 菜单覆盖 */
.sidebar-menu__el {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  border-right: none;
  padding: 8px 0;
  position: relative;
  z-index: 1;

  // 菜单项
  :deep(.el-menu-item) {
    height: 48px;
    line-height: 48px;
    margin: 3px 10px;
    border-radius: 10px;
    font-size: 14px;
    transition: all 0.25s ease;
    position: relative;

    &:hover {
      background: rgba(255, 255, 255, 0.07) !important;
      color: #fff !important;
      transform: translateX(2px);
    }

    &.is-active {
      background: linear-gradient(135deg, rgba(66, 104, 246, 0.28), rgba(24, 200, 184, 0.13)) !important;
      color: var(--color-primary-light) !important;
      font-weight: 500;
      box-shadow:
        inset 0 0 0 1px rgba(124, 156, 255, 0.18),
        0 12px 28px rgba(0, 0, 0, 0.12);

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
