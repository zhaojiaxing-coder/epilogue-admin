<!--
  个人中心页 — 头像上传hover遮罩 + Tab布局（基本信息/安全设置/操作日志） + 毛玻璃效果
-->
<template>
  <div class="page-container">
    <el-row :gutter="24">
      <!-- ========== 左侧：用户信息卡片（毛玻璃） ========== -->
      <el-col :span="8">
        <el-card class="profile-card glass-card">
          <!-- 头像区域（hover 遮罩） -->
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
            <h3 class="profile-name">{{ userStore.userInfo?.nickname || '管理员' }}</h3>
            <el-tag size="small" effect="plain" round>{{ userStore.userInfo?.role || '超级管理员' }}</el-tag>
          </div>

          <!-- 联系信息 -->
          <div class="profile-meta">
            <div class="meta-item">
              <el-icon :size="16"><Message /></el-icon>
              <span>{{ userStore.userInfo?.email || 'admin@example.com' }}</span>
            </div>
            <div class="meta-item">
              <el-icon :size="16"><Phone /></el-icon>
              <span>{{ userStore.userInfo?.phone || '138****8888' }}</span>
            </div>
            <div class="meta-item">
              <el-icon :size="16"><Calendar /></el-icon>
              <span>注册时间：{{ userStore.userInfo?.createTime || '2024-01-01' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- ========== 右侧：Tab 布局 ========== -->
      <el-col :span="16">
        <el-card class="section-card glass-card">
          <el-tabs v-model="activeTab" class="profile-tabs">
            <!-- Tab1: 基本信息 -->
            <el-tab-pane label="基本信息" name="info">
              <el-descriptions :column="2" border size="large" class="info-descriptions">
                <el-descriptions-item label="昵称" min-width="120">
                  <template v-if="!editing">{{ infoForm.nickname }}</template>
                  <el-input v-else v-model="infoForm.nickname" size="small" />
                </el-descriptions-item>
                <el-descriptions-item label="邮箱">
                  <template v-if="!editing">{{ infoForm.email }}</template>
                  <el-input v-else v-model="infoForm.email" size="small" />
                </el-descriptions-item>
                <el-descriptions-item label="手机号">
                  <template v-if="!editing">{{ infoForm.phone }}</template>
                  <el-input v-else v-model="infoForm.phone" size="small" />
                </el-descriptions-item>
                <el-descriptions-item label="角色">
                  {{ userStore.userInfo?.role || '超级管理员' }}
                </el-descriptions-item>
                <el-descriptions-item label="注册时间" :span="2">
                  {{ userStore.userInfo?.createTime || '2024-01-01' }}
                </el-descriptions-item>
              </el-descriptions>

              <div class="tab-actions">
                <el-button
                  :type="editing ? 'primary' : 'default'"
                  @click="toggleEdit"
                  :icon="editing ? 'Check' : 'Edit'"
                  round
                >
                  {{ editing ? '保存信息' : '编辑信息' }}
                </el-button>
                <el-button v-if="editing" @click="editing = false" round>取消</el-button>
              </div>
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
              <el-timeline class="log-timeline">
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
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 个人中心 — 组合式 API
 * 头像 hover 遮罩 + 三 Tab 布局 + 毛玻璃卡片
 */
import { ref, reactive } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'
import request from '@/api'

const userStore = useUserStore()

// ---------- 头像 hover ----------
const avatarHover = ref(false)
const avatarUrl = ref('')

function triggerUpload() {
  ElMessage.info('头像上传功能（可接入真实上传接口）')
}

// ---------- Tab 状态 ----------
const activeTab = ref('info')

// ---------- 基本信息编辑 ----------
const editing = ref(false)
const infoForm = reactive({
  nickname: userStore.userInfo?.nickname || '',
  email: userStore.userInfo?.email || '',
  phone: userStore.userInfo?.phone || ''
})

function toggleEdit() {
  if (editing.value) {
    userStore.updateUserInfo({ ...infoForm })
    ElMessage.success('个人信息已更新')
  }
  editing.value = !editing.value
}

// ---------- 修改密码 ----------
const pwdFormRef = ref(null)
const pwdLoading = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validateConfirmPwd = (rule, value, callback) => {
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
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  pwdLoading.value = true
  try {
    await request.put('/profile/password', {
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    resetPwdForm()
  } catch {
    // 错误已在拦截器中处理
  } finally {
    pwdLoading.value = false
  }
}

function resetPwdForm() {
  pwdFormRef.value?.resetFields()
}

// ---------- 操作日志 ----------
const operationLogs = [
  { id: 1, content: '登录系统', time: '2024-06-15 09:30:00', type: 'primary', ip: '192.168.1.100' },
  { id: 2, content: '修改了个人信息', time: '2024-06-14 14:22:00', type: 'success', ip: '192.168.1.100' },
  { id: 3, content: '导出了月度数据报表', time: '2024-06-13 10:15:00', type: 'warning', ip: '192.168.1.101' },
  { id: 4, content: '新增了一条数据记录', time: '2024-06-12 16:48:00', type: 'success', ip: '192.168.1.100' },
  { id: 5, content: '修改了系统配置参数', time: '2024-06-11 08:30:00', type: 'danger', ip: '192.168.1.102' },
  { id: 6, content: '密码修改成功', time: '2024-06-10 11:00:00', type: 'info', ip: '192.168.1.100' }
]
</script>

<style lang="scss" scoped>
/* ========== 左侧头像卡片 ========== */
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

/* 头像 hover 遮罩 */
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

/* 联系信息 */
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

/* ========== 右侧 Tab 卡片 ========== */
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

/* 基本信息描述列表 */
.info-descriptions {
  margin-bottom: var(--spacing-lg);
}

.tab-actions {
  display: flex;
  gap: var(--spacing-sm);
  padding-top: var(--spacing-sm);
}

/* 操作日志 */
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

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
