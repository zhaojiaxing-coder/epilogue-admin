<!--
  面包屑导航组件
  根据当前路由自动生成面包屑路径
-->
<template>
  <el-breadcrumb separator="/">
    <el-breadcrumb-item :to="{ path: '/dashboard' }">
      <el-icon :size="14"><HomeFilled /></el-icon>
    </el-breadcrumb-item>
    <el-breadcrumb-item
      v-for="item in breadcrumbs"
      :key="item.path"
      :to="item.path ? { path: item.path } : undefined"
    >
      {{ item.title }}
    </el-breadcrumb-item>
  </el-breadcrumb>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { HomeFilled } from '@element-plus/icons-vue'

const route = useRoute()

// 根据路由 meta 生成面包屑
const breadcrumbs = computed(() => {
  const matched = route.matched.filter(r => r.meta.title && !r.meta.hidden)
  return matched.map(r => ({
    title: r.meta.title,
    path: r.path
  }))
})
</script>

<style lang="scss" scoped>
:deep(.el-breadcrumb) {
  font-size: 13px;
  line-height: 1;
}
</style>
