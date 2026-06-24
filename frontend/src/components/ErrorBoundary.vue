<!--
  全局错误边界组件
  使用 Vue3 onErrorCaptured 捕获渲染异常，展示友好错误页
-->
<template>
  <div v-if="hasError" class="error-boundary">
    <div class="error-boundary__card">
      <div class="error-icon">
        <el-icon :size="64" color="#F56C6C"><WarningFilled /></el-icon>
      </div>
      <h2 class="error-title">页面渲染异常</h2>
      <p class="error-desc">
        抱歉，页面在渲染过程中遇到了问题。<br />
        您可以尝试刷新页面或返回首页。
      </p>
      <div class="error-detail" v-if="errorInfo">
        <el-divider />
        <p class="error-detail__text">{{ errorInfo }}</p>
      </div>
      <div class="error-actions">
        <el-button type="primary" @click="handleRefresh">
          <el-icon><Refresh /></el-icon> 刷新页面
        </el-button>
        <el-button @click="handleGoHome">
          <el-icon><HomeFilled /></el-icon> 返回首页
        </el-button>
      </div>
    </div>
  </div>
  <slot v-else />
</template>

<script setup lang="ts">
import { ref, onErrorCaptured } from 'vue'
import { useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import { WarningFilled, Refresh, HomeFilled } from '@element-plus/icons-vue'

const router = useRouter()
const hasError = ref(false)
const errorInfo = ref('')

onErrorCaptured((err: Error, instance, info: string) => {
  hasError.value = true
  errorInfo.value = `${err.message} (${info})`
  console.error('[ErrorBoundary] 捕获到渲染错误:', err, info, instance)
  ElNotification.error({
    title: '页面渲染异常',
    message: err.message,
    duration: 5000
  })
  return false
})

function handleRefresh() {
  window.location.reload()
}

function handleGoHome() {
  hasError.value = false
  errorInfo.value = ''
  router.push('/dashboard')
}
</script>

<style lang="scss" scoped>
.error-boundary {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 24px;
  background: var(--color-bg);

  &__card {
    max-width: 480px;
    width: 100%;
    padding: 48px 40px;
    text-align: center;
    border-radius: 24px;
    background: rgba(255, 255, 255, 0.9);
    backdrop-filter: blur(20px);
    box-shadow: 0 24px 64px rgba(40, 62, 110, 0.12);
    border: 1px solid rgba(255, 255, 255, 0.8);
  }
}

.error-icon {
  margin-bottom: 24px;
}

.error-title {
  font-family: var(--font-family-display);
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text);
  margin-bottom: 12px;
}

.error-desc {
  font-size: 14px;
  color: var(--color-text-secondary);
  line-height: 1.8;
  margin-bottom: 24px;
}

.error-detail {
  margin-bottom: 24px;

  &__text {
    font-size: 12px;
    color: #F56C6C;
    font-family: var(--font-family-mono);
    word-break: break-all;
    background: rgba(245, 108, 108, 0.06);
    padding: 12px;
    border-radius: 8px;
  }
}

.error-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
}
</style>
