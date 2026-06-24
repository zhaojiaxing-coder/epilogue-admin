<!--
  页脚组件
-->
<template>
  <div class="page-footer">
    <span>Copyright &copy; {{ year }} {{ appTitle }}. All Rights Reserved.</span>
  </div>
</template>

<script setup lang="ts">
const year = new Date().getFullYear()
const appTitle = import.meta.env.VITE_APP_TITLE || '毕业设计系统'
</script>

<style lang="scss" scoped>
.page-footer {
  height: var(--footer-height);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: var(--color-text-secondary);
  background: var(--color-bg-card);
  border-top: 1px solid var(--color-border-light);
  flex-shrink: 0;
}
</style>
