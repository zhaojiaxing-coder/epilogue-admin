<!--
  登录页 — 左右分栏布局
  左侧：品牌装饰区（渐变背景 + 动态装饰 + 标语）
  右侧：登录表单
-->
<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <div class="login-brand">
      <div class="login-brand__overlay"></div>
      <!-- 装饰圆形 -->
      <div class="deco-circle deco-circle--1"></div>
      <div class="deco-circle deco-circle--2"></div>
      <div class="deco-circle deco-circle--3"></div>

      <div class="login-brand__content">
        <div class="brand-logo">
          <svg viewBox="0 0 48 48" width="48" height="48">
            <defs>
              <linearGradient id="brandGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="#fff" stop-opacity="1" />
                <stop offset="100%" stop-color="#fff" stop-opacity="0.7" />
              </linearGradient>
            </defs>
            <rect width="48" height="48" rx="12" fill="url(#brandGrad)" opacity="0.2" />
            <text x="24" y="32" text-anchor="middle" fill="white" font-size="26" font-weight="bold">B</text>
          </svg>
        </div>
        <h1 class="brand-title">通用后台管理系统</h1>
        <p class="brand-desc">
          简洁 · 高效 · 优雅<br />
          为毕业设计而生的一站式管理平台
        </p>
        <!-- 特性列表 -->
        <div class="brand-features">
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>Vue3 + Element Plus 技术栈</span>
          </div>
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>响应式布局，多端适配</span>
          </div>
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>模块化架构，易于扩展</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-form">
      <div class="login-form__card">
        <h2 class="login-form__title">欢迎回来</h2>
        <p class="login-form__subtitle">请登录您的账号</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item>
            <div class="form-extra">
              <el-checkbox v-model="form.remember">记住我</el-checkbox>
              <span class="form-link">忘记密码？</span>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 提示信息 -->
        <div class="login-tip">
          <el-alert
            title="演示账号：admin / admin123"
            type="info"
            :closable="false"
            show-icon
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

// 表单数据
const form = reactive({
  username: 'admin',
  password: 'admin123',
  remember: false
})

// 校验规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度 3-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度 6-20 个字符', trigger: 'blur' }
  ]
}

// 登录
async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (err) {
    ElMessage.error(err.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

/* ========== 左侧品牌区 ========== */
.login-brand {
  flex: 1;
  position: relative;
  background: linear-gradient(135deg, #4A7BDF 0%, #5B8DEF 40%, #7BA5F5 70%, #A3C2F8 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;

  &__overlay {
    position: absolute;
    inset: 0;
    background:
      radial-gradient(circle at 20% 50%, rgba(255,255,255,0.1) 0%, transparent 50%),
      radial-gradient(circle at 80% 20%, rgba(255,255,255,0.08) 0%, transparent 50%);
  }

  &__content {
    position: relative;
    z-index: 1;
    text-align: center;
    padding: 40px;
  }
}

/* 装饰圆形 */
.deco-circle {
  position: absolute;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.15);

  &--1 {
    width: 300px;
    height: 300px;
    top: -100px;
    right: -80px;
    animation: float 8s ease-in-out infinite;
  }

  &--2 {
    width: 200px;
    height: 200px;
    bottom: -60px;
    left: -40px;
    animation: float 6s ease-in-out infinite reverse;
  }

  &--3 {
    width: 100px;
    height: 100px;
    top: 40%;
    left: 60%;
    animation: float 7s ease-in-out infinite 1s;
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(5deg); }
}

/* 品牌内容 */
.brand-logo {
  margin-bottom: 24px;
}

.brand-title {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 12px;
  letter-spacing: 2px;
}

.brand-desc {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.8;
  margin-bottom: 40px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: flex-start;
  max-width: 240px;
  margin: 0 auto;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(255, 255, 255, 0.85);
  font-size: 14px;
}

.feature-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.6);
  flex-shrink: 0;
}

/* ========== 右侧登录表单 ========== */
.login-form {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-card);
  padding: 40px;

  &__card {
    width: 100%;
    max-width: 380px;
  }

  &__title {
    font-size: 26px;
    font-weight: 700;
    color: var(--color-text);
    margin-bottom: 8px;
  }

  &__subtitle {
    font-size: 14px;
    color: var(--color-text-secondary);
    margin-bottom: 36px;
  }
}

/* 表单额外操作 */
.form-extra {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.form-link {
  font-size: 13px;
  color: var(--color-primary);
  cursor: pointer;

  &:hover {
    color: var(--color-primary-light);
  }
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 4px;
  border-radius: var(--radius-md);
}

/* 提示信息 */
.login-tip {
  margin-top: 24px;

  :deep(.el-alert) {
    border-radius: var(--radius-md);
  }
}

/* 响应式 */
@media (max-width: 768px) {
  .login-brand {
    display: none;
  }

  .login-form {
    width: 100%;
  }
}
</style>
