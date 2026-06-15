<!--
  404 页面 — 居中大号数字 + 装饰 + 返回首页
-->
<template>
  <div class="not-found">
    <div class="not-found__content">
      <div class="not-found__bg">
        <div class="bg-circle bg-circle--1"></div>
        <div class="bg-circle bg-circle--2"></div>
        <div class="bg-circle bg-circle--3"></div>
      </div>

      <div class="not-found__code">
        <span class="digit">4</span>
        <span class="digit digit--zero">0</span>
        <span class="digit">4</span>
      </div>

      <h2 class="not-found__title">页面不存在</h2>
      <p class="not-found__desc">抱歉，您访问的页面不存在或已被移除</p>

      <el-button type="primary" size="large" round @click="goHome">
        <el-icon><HomeFilled /></el-icon>返回首页
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
function goHome() { router.push('/dashboard') }
</script>

<style lang="scss" scoped>
.not-found {
  height: 100vh; display: flex; align-items: center; justify-content: center; background: var(--color-bg);
  &__content { text-align: center; position: relative; z-index: 1; }
  &__bg { position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%); z-index: -1; }
  &__code { display: flex; align-items: center; justify-content: center; gap: 8px; margin-bottom: 24px; }
  &__title { font-size: 20px; font-weight: 600; color: var(--color-text); margin-bottom: 8px; }
  &__desc { font-size: 14px; color: var(--color-text-secondary); margin-bottom: 32px; }
}

.digit {
  font-size: 120px; font-weight: 800; color: var(--color-primary); line-height: 1;
  font-family: var(--font-family-mono); text-shadow: 0 4px 20px rgba(91, 141, 239, 0.2);
  animation: digit-float 3s ease-in-out infinite;
  &--zero { animation-delay: 0.5s; }
  &:last-child { animation-delay: 1s; }
}

@keyframes digit-float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

.bg-circle {
  position: absolute; border-radius: 50%; border: 2px solid rgba(91, 141, 239, 0.1);
  &--1 { width: 300px; height: 300px; top: -150px; left: -150px; }
  &--2 { width: 200px; height: 200px; top: -100px; right: -100px; border-color: rgba(91, 141, 239, 0.06); }
  &--3 { width: 150px; height: 150px; bottom: -75px; left: 50%; transform: translateX(-50%); border-color: rgba(91, 141, 239, 0.08); }
}
</style>
