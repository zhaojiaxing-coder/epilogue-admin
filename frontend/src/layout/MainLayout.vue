<!--
  主布局组件
  顶部导航栏 + 左侧菜单 + 标签页 + 内容区 + 页脚
-->
<template>
  <div class="main-layout">
    <!-- 移动端汉堡菜单按钮 -->
    <div class="mobile-menu-btn" @click="mobileDrawerVisible = true">
      <el-icon :size="24"><Menu /></el-icon>
    </div>

    <!-- 移动端抽屉侧边栏 -->
    <el-drawer
      v-model="mobileDrawerVisible"
      direction="ltr"
      size="240px"
      :with-header="false"
      class="mobile-sidebar-drawer"
    >
      <SidebarMenu class="mobile-sidebar" />
    </el-drawer>

    <!-- 左侧菜单 -->
    <SidebarMenu class="desktop-sidebar" />

    <!-- 右侧主体 -->
    <div class="main-layout__body">
      <!-- 顶部导航 -->
      <TopNavbar />

      <!-- 标签页导航 -->
      <TabNav />

      <!-- 内容区 -->
      <div class="main-layout__content">
        <ErrorBoundary>
          <router-view v-slot="{ Component, route }">
            <transition name="page-slide" mode="out-in">
              <keep-alive :include="cachedViews">
                <component :is="Component" :key="route.path" />
              </keep-alive>
            </transition>
          </router-view>
        </ErrorBoundary>
      </div>

      <!-- 页脚 -->
      <PageFooter />
    </div>
  </div>
</template>

<script setup lang="ts">
import { watch, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import SidebarMenu from '@/components/SidebarMenu.vue'
import TopNavbar from '@/components/TopNavbar.vue'
import TabNav from '@/components/TabNav.vue'
import PageFooter from '@/components/PageFooter.vue'
import ErrorBoundary from '@/components/ErrorBoundary.vue'
import { Menu } from '@element-plus/icons-vue'

const route = useRoute()
const appStore = useAppStore()
const mobileDrawerVisible = ref(false)

// 需要缓存的页面组件名
const cachedViews = ['Dashboard', 'Table', 'Profile']

// 监听路由变化，自动添加标签页
watch(
  () => route.path,
  () => appStore.addTab(route),
  { immediate: true }
)
</script>

<style lang="scss" scoped>
.main-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;

  &__body {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    min-width: 0;
  }

  &__content {
    flex: 1;
    overflow-y: auto;
    background: transparent;
    position: relative;
  }
}

/* 移动端汉堡菜单按钮 */
.mobile-menu-btn {
  display: none;
  position: fixed;
  top: 12px;
  left: 12px;
  z-index: 2000;
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(12px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border: 1px solid rgba(0, 0, 0, 0.06);
}

/* 响应式：小于 768px 隐藏桌面侧边栏，显示汉堡菜单 */
@media (max-width: 768px) {
  .mobile-menu-btn {
    display: flex;
  }

  .desktop-sidebar {
    display: none !important;
  }

  .main-layout__body {
    width: 100%;
  }
}

/* 抽屉内侧边栏样式 */
:deep(.mobile-sidebar-drawer) {
  .el-drawer__body {
    padding: 0;
    background: #111827;
  }

  .mobile-sidebar {
    width: 100% !important;
    height: 100%;
  }
}
</style>
