<!--
  页脚组件
-->
<template>
  <div class="page-footer">
    <span>Copyright &copy; {{ year }} 通用后台管理系统. All Rights Reserved.</span>
  </div>
</template>

<script setup>
const year = new Date().getFullYear()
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
