<!--
  标签页导航组件
  显示已打开的页面标签，支持关闭、右键菜单
-->
<template>
  <div class="tab-nav" v-if="appStore.tabs.length > 0">
    <div class="tab-nav__list">
      <div
        v-for="tab in appStore.tabs"
        :key="tab.path"
        class="tab-nav__item"
        :class="{ active: appStore.activeTab === tab.path }"
        @click="switchTab(tab.path)"
        @contextmenu.prevent="showContextMenu($event, tab)"
      >
        <span class="tab-nav__title">{{ tab.title }}</span>
        <span
          v-if="tab.closable"
          class="tab-nav__close"
          @click.stop="appStore.removeTab(tab.path)"
        >
          <el-icon :size="12"><Close /></el-icon>
        </span>
      </div>
    </div>

    <!-- 右键菜单 -->
    <div
      v-if="contextMenu.visible"
      class="tab-context-menu"
      :style="{ left: contextMenu.x + 'px', top: contextMenu.y + 'px' }"
    >
      <div class="tab-context-menu__item" @click="closeCurrent">关闭当前</div>
      <div class="tab-context-menu__item" @click="closeOthers">关闭其他</div>
      <div class="tab-context-menu__item" @click="closeAll">关闭所有</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { Close } from '@element-plus/icons-vue'

const router = useRouter()
const appStore = useAppStore()

// 右键菜单状态
const contextMenu = reactive({
  visible: false,
  x: 0,
  y: 0,
  path: ''
})

// 切换标签页
function switchTab(path: string) {
  appStore.activeTab = path
  router.push(path)
}

// 显示右键菜单
function showContextMenu(event: MouseEvent, tab: { path: string }) {
  contextMenu.visible = true
  contextMenu.x = event.clientX
  contextMenu.y = event.clientY
  contextMenu.path = tab.path
}

// 关闭当前
function closeCurrent() {
  appStore.removeTab(contextMenu.path)
  contextMenu.visible = false
}

// 关闭其他
function closeOthers() {
  appStore.closeOtherTabs(contextMenu.path)
  contextMenu.visible = false
}

// 关闭所有
function closeAll() {
  appStore.closeAllTabs()
  contextMenu.visible = false
}

// 点击空白处关闭右键菜单
function hideContextMenu() {
  contextMenu.visible = false
}

onMounted(() => document.addEventListener('click', hideContextMenu))
onUnmounted(() => document.removeEventListener('click', hideContextMenu))
</script>

<style lang="scss" scoped>
.tab-nav {
  height: var(--tab-height);
  background: rgba(255, 255, 255, 0.58);
  backdrop-filter: blur(18px);
  -webkit-backdrop-filter: blur(18px);
  display: flex;
  align-items: center;
  padding: 0 var(--spacing-sm);
  box-shadow: 0 1px 0 rgba(23, 32, 51, 0.05);
  z-index: 99;
  position: relative;

  &__list {
    display: flex;
    align-items: center;
    gap: 4px;
    overflow-x: auto;
    height: 100%;

    &::-webkit-scrollbar {
      height: 0;
    }
  }

  &__item {
    display: flex;
    align-items: center;
    gap: 6px;
    height: 31px;
    padding: 0 13px;
    border-radius: 999px;
    font-size: 13px;
    color: var(--color-text-secondary);
    cursor: pointer;
    white-space: nowrap;
    transition: all 0.25s ease;
    user-select: none;

    &:hover {
      background: rgba(255, 255, 255, 0.76);
      color: var(--color-text);
    }

    &.active {
      background: linear-gradient(135deg, var(--color-primary-bg), rgba(24, 200, 184, 0.1));
      color: var(--color-primary);
      font-weight: 500;
      box-shadow: inset 0 0 0 1px rgba(66, 104, 246, 0.12), 0 8px 18px rgba(66, 104, 246, 0.08);
    }
  }

  &__close {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 16px;
    height: 16px;
    border-radius: 50%;
    transition: all 0.2s ease;

    &:hover {
      background: rgba(0, 0, 0, 0.1);
      color: var(--color-danger);
    }
  }
}

/* 右键菜单 */
.tab-context-menu {
  position: fixed;
  z-index: 9999;
  background: var(--color-bg-card);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-popup);
  border: 1px solid var(--color-border-light);
  padding: 4px 0;
  min-width: 120px;

  &__item {
    padding: 8px 16px;
    font-size: 13px;
    color: var(--color-text);
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      background: var(--color-primary-bg);
      color: var(--color-primary);
    }
  }
}
</style>
