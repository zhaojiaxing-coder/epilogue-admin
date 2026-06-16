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
        <h1 class="brand-title">毕业设计系统</h1>
        <p class="brand-desc">
          蓝图式后台模板<br />
          先搭好通用能力，再承接任何主题
        </p>
        <!-- 特性列表 -->
        <div class="brand-features">
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>Vue3 + Element Plus 前端基座</span>
          </div>
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>菜单、文件、日志、字典可扩展</span>
          </div>
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>适合答辩展示的完整管理闭环</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-form">
      <div class="login-form__card">
        <p class="login-form__eyebrow">Admin workspace</p>
        <h2 class="login-form__title">进入管理工作台</h2>
        <p class="login-form__subtitle">使用演示账号体验系统能力</p>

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
  background: var(--color-bg);
}

/* ========== 左侧品牌区 ========== */
.login-brand {
  flex: 1;
  position: relative;
  background:
    linear-gradient(135deg, rgba(17, 24, 39, 0.92), rgba(49, 94, 199, 0.9)),
    repeating-linear-gradient(90deg, rgba(255, 255, 255, 0.08) 0 1px, transparent 1px 26px);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;

  &__overlay {
    position: absolute;
    inset: 0;
    background:
      radial-gradient(circle at 18% 48%, rgba(126,166,247,0.24) 0%, transparent 44%),
      radial-gradient(circle at 78% 20%, rgba(22,184,166,0.22) 0%, transparent 44%);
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
  font-size: 32px;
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
  background: rgba(255, 255, 255, 0.88);
  padding: 40px;

  &__card {
    width: 100%;
    max-width: 380px;
    padding: 34px;
    border-radius: 24px;
    background: rgba(255, 255, 255, 0.78);
    box-shadow: 0 24px 60px rgba(23, 32, 51, 0.1);
    border: 1px solid rgba(255, 255, 255, 0.8);
  }

  &__eyebrow {
    margin-bottom: 10px;
    font-family: var(--font-family-mono);
    font-size: 12px;
    color: var(--color-primary);
    text-transform: uppercase;
    letter-spacing: 0.14em;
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
