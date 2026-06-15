<!--
  根组件 — 根据登录状态切换布局
-->
<template>
  <router-view v-slot="{ Component, route }">
    <transition name="page-fade" mode="out-in">
      <component :is="Component" :key="route.path" />
    </transition>
  </router-view>
</template>

<script setup>
// 根组件，通过路由动态渲染登录页或主布局
</script>

<style>
/* 防止页面加载闪烁 */
body {
  margin: 0;
}
</style>