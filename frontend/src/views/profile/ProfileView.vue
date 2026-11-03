<!--
  个人中心页 — 头像上传 + Tab布局（基本信息/安全设置/操作日志） + 毛玻璃效果
-->
<template>
  <div class="page-container">
    <el-row :gutter="24">
      <!-- 左侧：用户信息卡片 -->
      <el-col :span="8">
        <el-card class="profile-card glass-card">
          <div
            class="profile-avatar"
            @mouseenter="avatarHover = true"
            @mouseleave="avatarHover = false"
          >
            <div class="avatar-wrapper">
              <el-avatar :size="90" :src="avatarUrl" icon="UserFilled" />
              <transition name="fade">
                <div v-show="avatarHover" class="avatar-overlay" @click="triggerUpload">
                  <el-icon :size="22"><Camera /></el-icon>
                  <span>更换头像</span>
                </div>
              </transition>
            </div>
            <h3 class="profile-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '管理员' }}</h3>
            <el-tag size="small" effect="plain" round>{{ userStore.userInfo?.role || '系统管理员' }}</el-tag>
          </div>

          <div class="profile-meta">
            <div class="meta-item">
              <el-icon :size="16"><Message /></el-icon>
              <span>{{ userStore.userInfo?.email || '未设置邮箱' }}</span>
            </div>
            <div class="meta-item">
              <el-icon :size="16"><Phone /></el-icon>
              <span>{{ userStore.userInfo?.phone || '未设置手机号' }}</span>
            </div>
            <div class="meta-item">
              <el-icon :size="16"><Calendar /></el-icon>
              <span>注册时间：{{ userStore.userInfo?.createTime || '-' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：Tab 布局 -->
      <el-col :span="16">
        <el-card class="section-card glass-card">
          <el-tabs v-model="activeTab" class="profile-tabs">
            <!-- Tab1: 基本信息 -->
            <el-tab-pane label="基本信息" name="info">
              <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="80px" style="max-width: 460px">
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="infoForm.nickname" placeholder="请输入昵称" clearable />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="infoForm.email" placeholder="请输入邮箱" clearable />
                </el-form-item>
                <el-form-item label="手机号">
                  <el-input v-model="infoForm.phone" placeholder="请输入手机号" clearable />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="infoLoading" @click="handleUpdateProfile" round>
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- Tab2: 安全设置 -->
            <el-tab-pane label="安全设置" name="security">
              <el-form
                ref="pwdFormRef"
                :model="pwdForm"
                :rules="pwdRules"
                label-width="100px"
                style="max-width: 460px"
              >
                <el-form-item label="当前密码" prop="oldPassword">
                  <el-input
                    v-model="pwdForm.oldPassword"
                    type="password"
                    show-password
                    placeholder="请输入当前密码"
                  />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="pwdForm.newPassword"
                    type="password"
                    show-password
                    placeholder="请输入新密码（6-20位）"
                  />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input
                    v-model="pwdForm.confirmPassword"
                    type="password"
                    show-password
                    placeholder="请再次输入新密码"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="pwdLoading" @click="handleChangePwd" round>
                    修改密码
                  </el-button>
                  <el-button @click="resetPwdForm" round>重置</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- Tab3: 操作日志 -->
            <el-tab-pane label="操作日志" name="log">
              <el-timeline class="log-timeline" v-if="operationLogs.length > 0">
                <el-timeline-item
                  v-for="log in operationLogs"
                  :key="log.id"
                  :timestamp="log.time"
                  :type="log.type"
                  placement="top"
                  size="large"
                  :hollow="log.type === 'info'"
                >
                  <span class="log-content">{{ log.content }}</span>
                  <span class="log-ip">{{ log.ip }}</span>
                </el-timeline-item>
              </el-timeline>
              <el-empty v-else description="暂无操作日志" />
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>

    <!-- 隐藏的文件上传 input -->
    <input ref="fileInput" type="file" accept="image/*" style="display: none" @change="handleFileChange" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'

interface ProfileLogItem {
  id: number | string
  content: string
  time?: string
  type: string
  ip: string
}
import { Camera } from '@element-plus/icons-vue'
import request from '@/api'

const userStore = useUserStore()

// ---------- 头像 ----------
const avatarHover = ref(false)
const avatarUrl = ref(String(userStore.userInfo?.avatar || ''))
const fileInput = ref<HTMLInputElement | null>(null)

function triggerUpload() {
  fileInput.value?.click()
}

async function handleFileChange(e: Event) {
  const target = e.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  const formData = new FormData()
  formData.append('file', file)
  try {
    const res = await request.post('/file/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    const url = res.data?.fileUrl || res.data?.url
    if (url) {
      avatarUrl.value = url
      await handleUpdateProfile(true)
    }
  } catch {
    ElMessage.error('头像上传失败')
  }
  target.value = ''
}

// ---------- Tab 状态 ----------
const activeTab = ref('info')

// ---------- 基本信息 ----------
const infoFormRef = ref<FormInstance>()
const infoLoading = ref(false)
const infoForm = reactive({
  nickname: '',
  email: '',
  phone: ''
})

const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

function initInfoForm() {
  infoForm.nickname = userStore.userInfo?.nickname || ''
  infoForm.email = String(userStore.userInfo?.email || '')
  infoForm.phone = String(userStore.userInfo?.phone || '')
}

async function handleUpdateProfile(silent = false) {
  const valid = await infoFormRef.value?.validate().catch(() => false)
  if (!valid && !silent) return

  infoLoading.value = true
  try {
    await request.put('/user/profile', {
      nickname: infoForm.nickname,
      email: infoForm.email,
      phone: infoForm.phone,
      avatar: avatarUrl.value
    })
    userStore.updateUserInfo({
      nickname: infoForm.nickname,
      email: infoForm.email,
      phone: infoForm.phone,
      avatar: avatarUrl.value
    })
    if (!silent) ElMessage.success('个人信息已更新')
  } catch {
    // ignore
  } finally {
    infoLoading.value = false
  }
}

// ---------- 修改密码 ----------
const pwdFormRef = ref<FormInstance>()
const pwdLoading = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validateConfirmPwd = (_rule: unknown, value: string, callback: (error?: Error) => void) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度 6-20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPwd, trigger: 'blur' }
  ]
}

async function handleChangePwd() {
  const valid = await pwdFormRef.value?.validate().catch(() => false)
  if (!valid) return
  pwdLoading.value = true
  try {
    await request.put('/user/password', {
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    resetPwdForm()
    setTimeout(() => {
      userStore.logout()
      window.location.href = '/login'
    }, 1500)
  } catch {
    // ignore
  } finally {
    pwdLoading.value = false
  }
}

function resetPwdForm() {
  pwdFormRef.value?.resetFields()
}

// ---------- 操作日志 ----------
const operationLogs = ref<ProfileLogItem[]>([])

async function fetchLogs() {
  try {
    const res = await request.get('/system/operation-log/my', { params: { page: 1, size: 10 } })
    const rows = res.data?.rows || []
    operationLogs.value = rows.map((log: Record<string, unknown>, idx: number) => ({
      id: (log.id as number | string) || idx,
      content: (log.title as string) || (log.requestUri as string) || '未知操作',
      time: log.createTime as string,
      type: log.status === '0' ? 'success' : 'danger',
      ip: (log.operatorIp as string) || '-'
    }))
  } catch {
    operationLogs.value = []
  }
}

onMounted(() => {
  initInfoForm()
  fetchLogs()
})
</script>

<style lang="scss" scoped>
.profile-card {
  text-align: center;
  overflow: visible;
}

.profile-avatar {
  padding: var(--spacing-lg) 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-sm);
}

.avatar-wrapper {
  position: relative;
  cursor: pointer;
  border-radius: 50%;

  :deep(.el-avatar) {
    border: 3px solid var(--color-primary-bg);
    transition: all 0.3s ease;
  }

  &:hover :deep(.el-avatar) {
    border-color: var(--color-primary-light);
  }
}

.avatar-overlay {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #fff;
  font-size: 12px;
  backdrop-filter: blur(2px);
}

.profile-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text);
}

.profile-meta {
  border-top: 1px solid var(--color-border-light);
  padding-top: var(--spacing-md);
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--color-text-secondary);
  padding: 6px 12px;
  border-radius: var(--radius-sm);
  transition: all 0.2s ease;

  &:hover {
    background: var(--color-primary-bg);
    color: var(--color-primary);
  }
}

.section-card {
  min-height: 420px;
}

.profile-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: var(--spacing-lg);
  }

  :deep(.el-tabs__item) {
    font-size: 15px;
    font-weight: 500;
    padding: 0 var(--spacing-lg);
  }
}

.log-timeline {
  padding: 8px 0;
}

.log-content {
  font-size: 14px;
  color: var(--color-text);
  display: block;
  margin-bottom: 2px;
}

.log-ip {
  font-size: 12px;
  color: var(--color-text-secondary);
  font-family: var(--font-family-mono);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
