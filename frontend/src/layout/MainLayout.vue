<!--
  主布局组件
  顶部导航栏 + 左侧菜单 + 标签页 + 内容区 + 页脚
-->
<template>
  <div class="main-layout">
    <!-- 左侧菜单 -->
    <SidebarMenu />

    <!-- 右侧主体 -->
    <div class="main-layout__body">
      <!-- 顶部导航 -->
      <TopNavbar />

      <!-- 标签页导航 -->
      <TabNav />

      <!-- 内容区 -->
      <div class="main-layout__content">
        <router-view v-slot="{ Component, route }">
          <transition name="page-slide" mode="out-in">
            <keep-alive :include="cachedViews">
              <component :is="Component" :key="route.path" />
            </keep-alive>
          </transition>
        </router-view>
      </div>

      <!-- 页脚 -->
      <PageFooter />
    </div>
  </div>
</template>

<script setup lang="ts">
import { watch } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import SidebarMenu from '@/components/SidebarMenu.vue'
import TopNavbar from '@/components/TopNavbar.vue'
import TabNav from '@/components/TabNav.vue'
import PageFooter from '@/components/PageFooter.vue'

const route = useRoute()
const appStore = useAppStore()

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
</style>
