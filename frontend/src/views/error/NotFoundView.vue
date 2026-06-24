<!--
  404 页面 — SVG 描边动画数字 + 装饰元素 + 返回首页
-->
<template>
  <div class="not-found">
    <!-- 装饰背景 -->
    <div class="not-found__bg">
      <div class="bg-circle bg-circle--1"></div>
      <div class="bg-circle bg-circle--2"></div>
      <div class="bg-circle bg-circle--3"></div>
      <div class="bg-dots"></div>
    </div>

    <div class="not-found__content">
      <!-- SVG 描边动画 404 -->
      <svg class="not-found__svg" viewBox="0 0 320 140" xmlns="http://www.w3.org/2000/svg">
        <!-- 数字 4 -->
        <polyline
          class="digit-path"
          points="80,20 30,80 30,120"
          fill="none"
          stroke="var(--color-primary)"
          stroke-width="6"
          stroke-linecap="round"
          stroke-linejoin="round"
        />
        <polyline
          class="digit-path digit-path--delay"
          points="30,80 90,120"
          fill="none"
          stroke="var(--color-primary)"
          stroke-width="6"
          stroke-linecap="round"
          stroke-linejoin="round"
        />
        <!-- 数字 0 -->
        <ellipse
          class="digit-path digit-path--delay2"
          cx="160"
          cy="70"
          rx="35"
          ry="45"
          fill="none"
          stroke="var(--color-primary)"
          stroke-width="6"
          stroke-linecap="round"
        />
        <!-- 数字 4 -->
        <polyline
          class="digit-path digit-path--delay3"
          points="240,20 190,80 190,120"
          fill="none"
          stroke="var(--color-primary)"
          stroke-width="6"
          stroke-linecap="round"
          stroke-linejoin="round"
        />
        <polyline
          class="digit-path digit-path--delay4"
          points="190,80 250,120"
          fill="none"
          stroke="var(--color-primary)"
          stroke-width="6"
          stroke-linecap="round"
          stroke-linejoin="round"
        />
      </svg>

      <h2 class="not-found__title">页面不存在</h2>
      <p class="not-found__desc">抱歉，您访问的页面不存在或已被移除</p>

      <el-button type="primary" size="large" round @click="goHome">
        <el-icon><HomeFilled /></el-icon>返回首页
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { HomeFilled } from '@element-plus/icons-vue'

const router = useRouter()
function goHome() {
  router.push('/dashboard')
}
</script>

<style lang="scss" scoped>
.not-found {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg);
  overflow: hidden;
  position: relative;

  &__content {
    text-align: center;
    position: relative;
    z-index: 1;
  }

  &__bg {
    position: absolute;
    inset: 0;
    pointer-events: none;
  }

  &__svg {
    width: 320px;
    height: 140px;
    margin: 0 auto 24px;
    display: block;
  }

  &__title {
    font-size: 20px;
    font-weight: 600;
    color: var(--color-text);
    margin-bottom: 8px;
  }

  &__desc {
    font-size: 14px;
    color: var(--color-text-secondary);
    margin-bottom: 36px;
  }
}

/* ========== SVG 描边动画 ========== */
.digit-path {
  stroke-dasharray: 400;
  stroke-dashoffset: 400;
  animation: draw-path 1.2s ease forwards;
}

.digit-path--delay {
  animation-delay: 0.3s;
}

.digit-path--delay2 {
  animation-delay: 0.6s;
}

.digit-path--delay3 {
  animation-delay: 0.9s;
}

.digit-path--delay4 {
  animation-delay: 1.2s;
}

@keyframes draw-path {
  to {
    stroke-dashoffset: 0;
  }
}

/* ========== 装饰圆形 ========== */
.bg-circle {
  position: absolute;
  border-radius: 50%;
  border: 2px solid rgba(91, 141, 239, 0.1);

  &--1 {
    width: 360px;
    height: 360px;
    top: -120px;
    right: -100px;
    animation: float-circle 10s ease-in-out infinite;
  }

  &--2 {
    width: 240px;
    height: 240px;
    bottom: -80px;
    left: -60px;
    border-color: rgba(91, 141, 239, 0.06);
    animation: float-circle 8s ease-in-out infinite reverse;
  }

  &--3 {
    width: 160px;
    height: 160px;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    border-color: rgba(91, 141, 239, 0.05);
    border-style: dashed;
    animation: float-circle 12s ease-in-out infinite 2s;
  }
}

@keyframes float-circle {
  0%, 100% {
    transform: translate(0, 0) rotate(0deg);
  }
  33% {
    transform: translate(10px, -15px) rotate(3deg);
  }
  66% {
    transform: translate(-5px, 10px) rotate(-2deg);
  }
}

/* ========== 点阵装饰 ========== */
.bg-dots {
  position: absolute;
  top: 15%;
  right: 20%;
  width: 80px;
  height: 80px;
  background-image: radial-gradient(circle, rgba(91, 141, 239, 0.12) 1.5px, transparent 1.5px);
  background-size: 16px 16px;
  animation: float-circle 9s ease-in-out infinite 1s;
}
</style>
