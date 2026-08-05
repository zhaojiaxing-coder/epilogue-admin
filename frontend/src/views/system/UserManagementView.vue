<!--
  用户管理页 — 搜索 + 表格 + 分页 + 新增/编辑弹窗 + 重置密码 + 状态切换
-->
<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar glass-search">
      <el-input
        v-model="searchForm.keyword"
        placeholder="请输入用户名/昵称/邮箱搜索"
        clearable
        style="width: 260px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="searchForm.status" placeholder="状态筛选" clearable style="width: 130px">
        <el-option label="正常" value="0" />
        <el-option label="停用" value="1" />
      </el-select>
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>搜索
      </el-button>
      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>重置
      </el-button>
    </div>

    <!-- 操作栏 -->
    <div class="toolbar">
      <span class="toolbar__title">用户管理</span>
      <div class="toolbar__actions">
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>新增用户
        </el-button>
      </div>
    </div>

    <!-- 骨架屏 / 表格 -->
    <SkeletonTable v-if="tableLoading && tableData.length === 0" :row-count="5" :columns="8" />
    <div v-else class="table-container glass-card">
      <el-table :data="tableData" stripe style="width: 100%" v-loading="tableLoading">
        <el-table-column type="index" label="#" width="60" align="center" />
        <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip />
        <el-table-column prop="nickname" label="昵称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="email" label="邮箱" min-width="160" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" :type="isAdminRole(row.role) ? 'danger' : ''">
              {{ displayRole(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === '0' ? 'success' : 'info'" size="small" effect="plain">
              {{ row.status === '0' ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <div class="action-btns">
              <el-button type="primary" link size="small" @click="openEditDialog(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="warning" link size="small" @click="handleResetPassword(row)">
                <el-icon><Key /></el-icon>重置密码
              </el-button>
              <el-button :type="row.status === '0' ? 'info' : 'success'" link size="small" @click="handleToggleStatus(row)">
                {{ row.status === '0' ? '停用' : '启用' }}
              </el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" clearable :disabled="!!editingId" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!editingId">
          <el-input v-model="formData.password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="formData.nickname" placeholder="请输入昵称" clearable />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="formData.email" placeholder="请输入邮箱" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="formData.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="formData.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="系统管理员" value="系统管理员" />
            <el-option label="普通用户" value="普通用户" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false" round>取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit" round>确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import request from '@/api'
import SkeletonTable from '@/components/SkeletonTable.vue'

const searchForm = reactive({ keyword: '', status: '' })
const tableLoading = ref(false)
const tableData = ref<Record<string, any>[]>([])
const pagination = reactive({ page: 1, size: 10, total: 0 })

function isAdminRole(role: string) {
  return role === '系统管理员'
}

function displayRole(role: string) {
  return isAdminRole(role) ? '系统管理员' : (role || '普通用户')
}

async function fetchData() {
  tableLoading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      keyword: searchForm.keyword || undefined,
      status: searchForm.status || undefined
    }
    const res = await request.get('/user/list', { params })
    pagination.total = res.data.total
    tableData.value = res.data.rows || []
  } catch {
    // ignore
  } finally {
    tableLoading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  fetchData()
}

function handleReset() {
  Object.assign(searchForm, { keyword: '', status: '' })
  pagination.page = 1
  fetchData()
}

const dialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const editingId = ref<number | string | null>(null)

const formData = reactive({
  username: '', password: '', nickname: '', email: '', phone: '', role: '普通用户'
})

const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const dialogTitle = computed(() => editingId.value ? '编辑用户' : '新增用户')

function openAddDialog() {
  editingId.value = null
  Object.assign(formData, { username: '', password: '', nickname: '', email: '', phone: '', role: '普通用户' })
  dialogVisible.value = true
}

function openEditDialog(row: Record<string, any>) {
  editingId.value = row.id
  Object.assign(formData, {
    username: row.username,
    password: '',
    nickname: row.nickname,
    email: row.email,
    phone: row.phone,
    role: displayRole(row.role)
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const payload: {
      username: string
      nickname: string
      email: string
      phone: string
      role: string
      password?: string
    } = {
      username: formData.username,
      nickname: formData.nickname,
      email: formData.email,
      phone: formData.phone,
      role: formData.role
    }
    if (!editingId.value) {
      payload.password = formData.password
    }
    if (editingId.value) {
      await request.put(`/user/${editingId.value}`, payload)
      ElMessage.success('编辑成功')
    } else {
      await request.post('/user', payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch {
    // 错误已在拦截器中处理
  } finally {
    submitLoading.value = false
  }
}

function handleDelete(row: Record<string, any>) {
  ElMessageBox.confirm(`确定要删除用户「${row.username}」吗？`, '删除确认', {
    confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    await request.delete(`/user/${row.id}`)
    ElMessage.success('删除成功')
    fetchData()
  }).catch(() => {})
}

function handleResetPassword(row: Record<string, any>) {
  ElMessageBox.confirm(`确定要重置用户「${row.username}」的密码吗？重置后密码为 123456。`, '重置密码', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    await request.put(`/user/${row.id}/reset-password`)
    ElMessage.success('密码已重置为 123456')
  }).catch(() => {})
}

async function handleToggleStatus(row: Record<string, any>) {
  try {
    await request.put(`/user/${row.id}/status`)
    ElMessage.success(row.status === '0' ? '已停用' : '已启用')
    fetchData()
  } catch {
    // 错误已在拦截器中处理
  }
}

onMounted(() => fetchData())
</script>

<style lang="scss" scoped>
.action-btns {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
