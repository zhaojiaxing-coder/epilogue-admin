<!--
  个人中心页 — 用户信息卡片 + 基本信息编辑 + 修改密码
-->
<template>
  <div class="page-container">
    <el-row :gutter="24">
      <!-- 左侧：用户信息卡片 -->
      <el-col :span="8">
        <el-card class="profile-card">
          <div class="profile-avatar">
            <el-avatar :size="80" icon="UserFilled" />
            <h3 class="profile-name">{{ userStore.userInfo?.nickname || '管理员' }}</h3>
            <el-tag size="small" effect="plain">{{ userStore.userInfo?.role || '超级管理员' }}</el-tag>
          </div>
          <div class="profile-meta">
            <div class="meta-item"><el-icon><Message /></el-icon><span>{{ userStore.userInfo?.email || 'admin@example.com' }}</span></div>
            <div class="meta-item"><el-icon><Phone /></el-icon><span>{{ userStore.userInfo?.phone || '138****8888' }}</span></div>
            <div class="meta-item"><el-icon><Calendar /></el-icon><span>注册时间：{{ userStore.userInfo?.createTime || '2024-01-01' }}</span></div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：编辑区域 -->
      <el-col :span="16">
        <!-- 基本信息 -->
        <el-card class="section-card">
          <template #header>
            <div class="section-header">
              <span>基本信息</span>
              <el-button :type="editing ? 'primary' : 'default'" size="small" @click="toggleEdit">{{ editing ? '保存' : '编辑' }}</el-button>
            </div>
          </template>
          <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="90px" :disabled="!editing">
            <el-row :gutter="20">
              <el-col :span="12"><el-form-item label="昵称" prop="nickname"><el-input v-model="infoForm.nickname" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="邮箱" prop="email"><el-input v-model="infoForm.email" /></el-form-item></el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12"><el-form-item label="手机号" prop="phone"><el-input v-model="infoForm.phone" /></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="角色"><el-input :model-value="userStore.userInfo?.role" disabled /></el-form-item></el-col>
            </el-row>
          </el-form>
        </el-card>

        <!-- 修改密码 -->
        <el-card class="section-card">
          <template #header><span class="section-header">修改密码</span></template>
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 460px">
            <el-form-item label="当前密码" prop="oldPassword"><el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入当前密码" /></el-form-item>
            <el-form-item label="新密码" prop="newPassword"><el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" /></el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword"><el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" /></el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="pwdLoading" @click="handleChangePwd">修改密码</el-button>
              <el-button @click="resetPwdForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

// 基本信息编辑
const editing = ref(false)
const infoFormRef = ref(null)
const infoForm = reactive({
  nickname: userStore.userInfo?.nickname || '',
  email: userStore.userInfo?.email || '',
  phone: userStore.userInfo?.phone || ''
})
const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }, { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }]
}

async function toggleEdit() {
  if (editing.value) {
    const valid = await infoFormRef.value.validate().catch(() => false)
    if (!valid) return
    userStore.updateUserInfo({ ...infoForm })
    ElMessage.success('保存成功')
  }
  editing.value = !editing.value
}

// 修改密码
const pwdFormRef = ref(null)
const pwdLoading = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, max: 20, message: '密码长度 6-20 个字符', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: (rule, value, callback) => callback(value !== pwdForm.newPassword ? new Error('两次输入的密码不一致') : undefined), trigger: 'blur' }
  ]
}

async function handleChangePwd() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  pwdLoading.value = true
  setTimeout(() => { ElMessage.success('密码修改成功'); pwdLoading.value = false; resetPwdForm() }, 800)
}

function resetPwdForm() { pwdFormRef.value?.resetFields() }
</script>

<style lang="scss" scoped>
.profile-card { text-align: center; }
.profile-avatar { padding: var(--spacing-lg) 0; display: flex; flex-direction: column; align-items: center; gap: var(--spacing-sm); }
.profile-name { font-size: 18px; font-weight: 600; color: var(--color-text); }
.profile-meta { border-top: 1px solid var(--color-border-light); padding-top: var(--spacing-md); display: flex; flex-direction: column; gap: var(--spacing-sm); }
.meta-item { display: flex; align-items: center; gap: 8px; font-size: 13px; color: var(--color-text-secondary); padding: 4px 0; }
.section-card { margin-bottom: var(--spacing-md); }
.section-header { display: flex; align-items: center; justify-content: space-between; font-weight: 600; }
</style>
