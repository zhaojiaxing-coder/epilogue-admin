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
        <div class="brand-kicker">Epilogue Admin</div>
        <h1 class="brand-title">AI 数据管理工作台</h1>
        <p class="brand-desc">
          面向毕业设计展示的智能后台<br />
          把查询、文件分析与系统管理收束在一个控制台
        </p>
        <div class="brand-orbit">
          <span>Query</span>
          <span>File</span>
          <span>Log</span>
        </div>
        <!-- 特性列表 -->
        <div class="brand-features">
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>Vue3 + TypeScript 前端基座</span>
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
        <h2 class="login-form__title">欢迎回来</h2>
        <p class="login-form__subtitle">登录后进入 AI 数据管理与系统运维中心</p>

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
              <span class="form-link" @click="forgotVisible = true">忘记密码？</span>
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

        <div class="login-register-hint">
          还没有账号？<span class="form-link" @click="registerVisible = true">立即注册</span>
        </div>

        <!-- 提示信息 -->
        <div class="login-tip">
          <el-alert
            title="请输入您的账号和密码登录系统"
            type="info"
            :closable="false"
            show-icon
          />
        </div>
      </div>
    </div>

    <!-- 注册弹窗 -->
    <el-dialog v-model="registerVisible" title="用户注册" width="420px">
      <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" placeholder="3-50 个字符" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="registerForm.password" type="password" placeholder="至少 6 位" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="registerForm.nickname" placeholder="选填" clearable />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="registerForm.phone" placeholder="用于找回密码，选填" clearable />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="registerForm.email" placeholder="用于找回密码，选填" clearable />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="registerLoading" @click="handleRegister">注 册</el-button>
      </template>
    </el-dialog>

    <!-- 忘记密码弹窗 -->
    <el-dialog v-model="forgotVisible" title="找回密码" width="420px">
      <p class="forgot-tip">请输入用户名与注册时预留的手机号或邮箱，核验通过后设置新密码。</p>
      <el-form ref="forgotFormRef" :model="forgotForm" :rules="forgotRules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="forgotForm.username" clearable />
        </el-form-item>
        <el-form-item label="预留信息" prop="credential">
          <el-input v-model="forgotForm.credential" placeholder="预留的手机号或邮箱" clearable />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="forgotForm.newPassword" type="password" placeholder="至少 6 位" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="forgotVisible = false">取消</el-button>
        <el-button type="primary" :loading="forgotLoading" @click="handleForgot">重置密码</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import request from '@/api'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

// 表单数据
const form = reactive({
  username: '',
  password: '',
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
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch {
    // 错误消息已在响应拦截器中统一处理
  } finally {
    loading.value = false
  }
}

// ---------- 注册 ----------
const registerVisible = ref(false)
const registerLoading = ref(false)
const registerFormRef = ref<FormInstance>()
const registerForm = reactive({
  username: '',
  password: '',
  nickname: '',
  phone: '',
  email: ''
})
const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度 3-50 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度至少 6 位', trigger: 'blur' }
  ]
}

async function handleRegister() {
  const valid = await registerFormRef.value?.validate().catch(() => false)
  if (!valid) return
  registerLoading.value = true
  try {
    await request.post('/register', registerForm)
    ElMessage.success('注册成功，请登录')
    registerVisible.value = false
    form.username = registerForm.username
  } catch {
    // 拦截器已提示
  } finally {
    registerLoading.value = false
  }
}

// ---------- 忘记密码 ----------
const forgotVisible = ref(false)
const forgotLoading = ref(false)
const forgotFormRef = ref<FormInstance>()
const forgotForm = reactive({
  username: '',
  credential: '',
  newPassword: ''
})
const forgotRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  credential: [{ required: true, message: '请输入预留手机号或邮箱', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度至少 6 位', trigger: 'blur' }
  ]
}

async function handleForgot() {
  const valid = await forgotFormRef.value?.validate().catch(() => false)
  if (!valid) return
  forgotLoading.value = true
  try {
    await request.post('/forgot-password', forgotForm)
    ElMessage.success('密码重置成功，请用新密码登录')
    forgotVisible.value = false
    form.username = forgotForm.username
  } catch {
    // 拦截器已提示
  } finally {
    forgotLoading.value = false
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
      radial-gradient(circle at 18% 48%, rgba(124,156,255,0.28) 0%, transparent 44%),
      radial-gradient(circle at 78% 20%, rgba(24,200,184,0.24) 0%, transparent 44%),
      linear-gradient(120deg, transparent 0 42%, rgba(255,255,255,0.08) 42% 43%, transparent 43% 100%);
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

.brand-kicker {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  margin-bottom: 14px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 999px;
  color: rgba(255, 255, 255, 0.72);
  font-family: var(--font-family-mono);
  font-size: 11px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  background: rgba(255, 255, 255, 0.08);
}

.brand-title {
  font-family: var(--font-family-display);
  font-size: 42px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 14px;
  letter-spacing: 0.02em;
  text-shadow: 0 14px 34px rgba(0, 0, 0, 0.24);
}

.brand-desc {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.8;
  margin-bottom: 40px;
}

.brand-orbit {
  position: relative;
  width: 250px;
  height: 86px;
  margin: 0 auto 34px;
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 999px;
  transform: rotate(-8deg);

  &::before {
    content: '';
    position: absolute;
    inset: 18px 42px;
    border: 1px dashed rgba(255, 255, 255, 0.16);
    border-radius: inherit;
  }

  span {
    position: absolute;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 58px;
    height: 28px;
    padding: 0 10px;
    border-radius: 999px;
    color: #fff;
    font-family: var(--font-family-mono);
    font-size: 11px;
    letter-spacing: 0.06em;
    background: rgba(255, 255, 255, 0.13);
    backdrop-filter: blur(10px);
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.18);
    transform: rotate(8deg);
  }

  span:nth-child(1) { left: 8px; top: 28px; }
  span:nth-child(2) { right: 0; top: 10px; }
  span:nth-child(3) { right: 54px; bottom: -8px; }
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
  background:
    radial-gradient(circle at 68% 18%, rgba(66, 104, 246, 0.14), transparent 34%),
    rgba(255, 255, 255, 0.72);
  padding: 40px;

  &__card {
    width: 100%;
    max-width: 380px;
    padding: 38px;
    border-radius: 28px;
    background: rgba(255, 255, 255, 0.86);
    box-shadow: 0 32px 80px rgba(40, 62, 110, 0.16);
    border: 1px solid rgba(255, 255, 255, 0.92);
    backdrop-filter: blur(18px);
    -webkit-backdrop-filter: blur(18px);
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
    font-family: var(--font-family-display);
    font-size: 31px;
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
  height: 48px;
  font-size: 16px;
  letter-spacing: 0.2em;
  border-radius: 14px;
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

.login-register-hint {
  margin-top: 12px;
  text-align: center;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.forgot-tip {
  margin: 0 0 16px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  line-height: 1.6;
}
</style>
