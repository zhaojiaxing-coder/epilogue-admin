<!--
  表格骨架屏组件
  基于 el-skeleton 的表格加载占位效果
-->
<template>
  <div class="skeleton-table">
    <!-- 搜索栏骨架 -->
    <div class="skeleton-table__search">
      <el-skeleton :rows="0" animated>
        <template #template>
          <div style="display: flex; gap: 12px; align-items: center;">
            <el-skeleton-item variant="text" style="width: 200px; height: 32px;" />
            <el-skeleton-item variant="text" style="width: 130px; height: 32px;" />
            <el-skeleton-item variant="text" style="width: 80px; height: 32px;" />
            <el-skeleton-item variant="text" style="width: 80px; height: 32px;" />
          </div>
        </template>
      </el-skeleton>
    </div>

    <!-- 操作栏骨架 -->
    <div class="skeleton-table__toolbar">
      <el-skeleton :rows="0" animated>
        <template #template>
          <div style="display: flex; justify-content: space-between; align-items: center;">
            <el-skeleton-item variant="text" style="width: 80px; height: 20px;" />
            <div style="display: flex; gap: 8px;">
              <el-skeleton-item variant="text" style="width: 90px; height: 32px;" />
              <el-skeleton-item variant="text" style="width: 90px; height: 32px;" />
            </div>
          </div>
        </template>
      </el-skeleton>
    </div>

    <!-- 表格骨架 -->
    <div class="skeleton-table__body glass-card">
      <el-skeleton :rows="rowCount" animated>
        <template #template>
          <div style="padding: 16px;">
            <!-- 表头 -->
            <div style="display: flex; gap: 16px; margin-bottom: 16px; padding-bottom: 12px; border-bottom: 1px solid var(--color-border);">
              <el-skeleton-item v-for="n in columns" :key="`h-${n}`" variant="text" :style="{ width: getHeaderWidth(n), height: '16px' }" />
            </div>
            <!-- 数据行 -->
            <div v-for="row in rowCount" :key="`r-${row}`" style="display: flex; gap: 16px; margin-bottom: 14px; align-items: center;">
              <el-skeleton-item v-for="n in columns" :key="`c-${row}-${n}`" variant="text" :style="{ width: getCellWidth(n), height: '14px' }" />
            </div>
          </div>
        </template>
      </el-skeleton>
    </div>

    <!-- 分页骨架 -->
    <div class="skeleton-table__pagination">
      <el-skeleton :rows="0" animated>
        <template #template>
          <div style="display: flex; justify-content: flex-end; gap: 8px;">
            <el-skeleton-item variant="text" style="width: 300px; height: 32px;" />
          </div>
        </template>
      </el-skeleton>
    </div>
  </div>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  rowCount?: number
  columns?: number
}>(), {
  rowCount: 5,
  columns: 8
})

function getHeaderWidth(index: number): string {
  const widths = ['60px', '120px', '120px', '160px', '100px', '80px', '160px', '180px']
  return widths[(index - 1) % widths.length] || '100px'
}

function getCellWidth(index: number): string {
  const widths = ['60px', '120px', '120px', '160px', '100px', '80px', '160px', '180px']
  return widths[(index - 1) % widths.length] || '100px'
}
</script>

<style lang="scss" scoped>
.skeleton-table {
  &__search {
    margin-bottom: 16px;
    padding: 16px 20px;
    border-radius: var(--radius-lg);
    background: rgba(255, 255, 255, 0.6);
    backdrop-filter: blur(12px);
  }

  &__toolbar {
    margin-bottom: 16px;
    padding: 12px 20px;
    border-radius: var(--radius-lg);
    background: rgba(255, 255, 255, 0.6);
    backdrop-filter: blur(12px);
  }

  &__body {
    margin-bottom: 16px;
  }

  &__pagination {
    padding: 8px 0;
  }
}
</style>
