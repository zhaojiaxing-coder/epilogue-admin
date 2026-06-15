<!--
  数据列表页 — 毛玻璃搜索栏 + 表格 + 分页 + 新增/编辑弹窗 + 批量删除
-->
<template>
  <div class="page-container">
    <!-- ========== 搜索栏（毛玻璃） ========== -->
    <div class="search-bar glass-search">
      <el-input
        v-model="searchForm.keyword"
        placeholder="请输入关键词搜索"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="searchForm.category" placeholder="分类筛选" clearable style="width: 150px">
        <el-option label="科技" value="科技" />
        <el-option label="教育" value="教育" />
        <el-option label="金融" value="金融" />
        <el-option label="医疗" value="医疗" />
      </el-select>
      <el-date-picker
        v-model="searchForm.dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        style="width: 260px"
      />
      <el-select v-model="searchForm.status" placeholder="状态筛选" clearable style="width: 130px">
        <el-option label="已完成" value="已完成" />
        <el-option label="进行中" value="进行中" />
        <el-option label="待审核" value="待审核" />
      </el-select>
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>搜索
      </el-button>
      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>重置
      </el-button>
    </div>

    <!-- ========== 操作栏 ========== -->
    <div class="toolbar">
      <span class="toolbar__title">数据列表</span>
      <div class="toolbar__actions">
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>新增
        </el-button>
        <el-button
          type="danger"
          :disabled="selectedRows.length === 0"
          @click="handleBatchDelete"
        >
          <el-icon><Delete /></el-icon>
          批量删除{{ selectedRows.length > 0 ? `(${selectedRows.length})` : '' }}
        </el-button>
      </div>
    </div>

    <!-- ========== 表格 ========== -->
    <div class="table-container glass-card">
      <el-table
        :data="tableData"
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
        v-loading="tableLoading"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column type="index" label="#" width="60" align="center" />
        <el-table-column prop="name" label="名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" round>{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120" sortable />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.statusType" size="small" effect="plain" round>
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="date" label="日期" width="130" sortable />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <div class="action-btns">
              <el-button type="primary" link size="small" @click="openEditDialog(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <span class="action-divider">|</span>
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

    <!-- ========== 新增/编辑弹窗 ========== -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="520px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入名称" clearable />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="formData.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="科技" value="科技" />
            <el-option label="教育" value="教育" />
            <el-option label="金融" value="金融" />
            <el-option label="医疗" value="医疗" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input v-model="formData.amount" placeholder="请输入金额">
            <template #prefix>¥</template>
          </el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="已完成" value="已完成" />
            <el-option label="进行中" value="进行中" />
            <el-option label="待审核" value="待审核" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="date">
          <el-date-picker
            v-model="formData.date"
            type="date"
            placeholder="请选择日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false" round>取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit" round>
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 数据列表页 — 组合式 API
 * 搜索筛选 + 表格分页 + CRUD 弹窗 + 批量操作
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// ---------- 搜索表单 ----------
const searchForm = reactive({
  keyword: '',
  category: '',
  dateRange: null,
  status: ''
})

// ---------- 表格数据 ----------
const tableLoading = ref(false)
const tableData = ref([])
const selectedRows = ref([])

// 模拟数据源
const mockData = Array.from({ length: 35 }, (_, i) => ({
  id: i + 1,
  name: `项目 ${String.fromCharCode(65 + (i % 26))}${Math.floor(i / 26) + 1}`,
  category: ['科技', '教育', '金融', '医疗'][i % 4],
  amount: `¥${(Math.random() * 50000 + 1000).toFixed(0)}`,
  status: ['已完成', '进行中', '待审核'][i % 3],
  statusType: ['success', '', 'warning'][i % 3],
  date: `2024-0${(i % 9) + 1}-${String((i % 28) + 1).padStart(2, '0')}`
}))

const pagination = reactive({ page: 1, size: 10, total: mockData.length })

/** 分页获取数据 */
function fetchData() {
  tableLoading.value = true
  setTimeout(() => {
    const start = (pagination.page - 1) * pagination.size
    tableData.value = mockData.slice(start, start + pagination.size)
    tableLoading.value = false
  }, 300)
}

/** 搜索 */
function handleSearch() {
  pagination.page = 1
  let filtered = [...mockData]
  if (searchForm.keyword) {
    filtered = filtered.filter(d => d.name.includes(searchForm.keyword))
  }
  if (searchForm.category) {
    filtered = filtered.filter(d => d.category === searchForm.category)
  }
  if (searchForm.status) {
    filtered = filtered.filter(d => d.status === searchForm.status)
  }
  pagination.total = filtered.length
  tableData.value = filtered.slice(0, pagination.size)
}

/** 重置搜索 */
function handleReset() {
  Object.assign(searchForm, { keyword: '', category: '', dateRange: null, status: '' })
  pagination.page = 1
  pagination.total = mockData.length
  fetchData()
}

/** 表格选中变化 */
function handleSelectionChange(rows) {
  selectedRows.value = rows
}

// ---------- 弹窗 ----------
const dialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const editingId = ref(null)

const formData = reactive({
  name: '', category: '', amount: '', status: '', date: ''
})

const formRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  date: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

const dialogTitle = computed(() => editingId.value ? '编辑数据' : '新增数据')

/** 打开新增弹窗 */
function openAddDialog() {
  editingId.value = null
  Object.assign(formData, { name: '', category: '', amount: '', status: '', date: '' })
  dialogVisible.value = true
}

/** 打开编辑弹窗 */
function openEditDialog(row) {
  editingId.value = row.id
  Object.assign(formData, {
    name: row.name,
    category: row.category,
    amount: row.amount.replace('¥', ''),
    status: row.status,
    date: row.date
  })
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  setTimeout(() => {
    if (editingId.value) {
      const item = mockData.find(d => d.id === editingId.value)
      if (item) {
        Object.assign(item, {
          name: formData.name,
          category: formData.category,
          amount: `¥${formData.amount}`,
          status: formData.status,
          statusType: formData.status === '已完成' ? 'success' : formData.status === '待审核' ? 'warning' : '',
          date: formData.date
        })
      }
      ElMessage.success('编辑成功')
    } else {
      mockData.unshift({
        id: mockData.length + 1,
        name: formData.name,
        category: formData.category,
        amount: `¥${formData.amount}`,
        status: formData.status,
        statusType: formData.status === '已完成' ? 'success' : formData.status === '待审核' ? 'warning' : '',
        date: formData.date
      })
      ElMessage.success('新增成功')
    }
    pagination.total = mockData.length
    dialogVisible.value = false
    submitLoading.value = false
    fetchData()
  }, 500)
}

/** 删除单条 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除「${row.name}」吗？此操作不可恢复。`,
    '删除确认',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
  ).then(() => {
    const idx = mockData.findIndex(d => d.id === row.id)
    if (idx > -1) mockData.splice(idx, 1)
    pagination.total = mockData.length
    ElMessage.success('删除成功')
    fetchData()
  }).catch(() => {})
}

/** 批量删除 */
function handleBatchDelete() {
  const count = selectedRows.value.length
  ElMessageBox.confirm(
    `确定要删除选中的 ${count} 条数据吗？此操作不可恢复。`,
    '批量删除',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
  ).then(() => {
    const ids = new Set(selectedRows.value.map(r => r.id))
    for (let i = mockData.length - 1; i >= 0; i--) {
      if (ids.has(mockData[i].id)) mockData.splice(i, 1)
    }
    pagination.total = mockData.length
    selectedRows.value = []
    ElMessage.success(`已删除 ${count} 条数据`)
    fetchData()
  }).catch(() => {})
}

onMounted(() => fetchData())
</script>

<style lang="scss" scoped>
/* 操作按钮分割线 */
.action-btns {
  display: flex;
  align-items: center;
  gap: 4px;
}

.action-divider {
  color: var(--color-border);
  font-size: 12px;
  user-select: none;
}
</style>
