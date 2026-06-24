<!--
  根组件 — 根据登录状态切换布局
-->
<template>
  <!-- 全局 SVG 渐变定义（供 Dashboard 环形仪表盘等组件引用） -->
  <svg width="0" height="0" style="position: absolute; pointer-events: none;">
    <defs>
      <linearGradient id="gaugeGradPrimary" x1="0%" y1="0%" x2="100%" y2="0%">
        <stop offset="0%" stop-color="#4F7EE8" />
        <stop offset="100%" stop-color="#7EA6F7" />
      </linearGradient>
      <linearGradient id="gaugeGradAccent" x1="0%" y1="0%" x2="100%" y2="0%">
        <stop offset="0%" stop-color="#16B8A6" />
        <stop offset="100%" stop-color="#2DD4BF" />
      </linearGradient>
    </defs>
  </svg>

  <router-view v-slot="{ Component, route }">
    <transition name="page-fade" mode="out-in">
      <component :is="Component" :key="route.path" />
    </transition>
  </router-view>
</template>

<script setup lang="ts">
// 根组件，通过路由动态渲染登录页或主布局
</script>

<style>
/* 防止页面加载闪烁 */
body {
  margin: 0;
}
</style>
