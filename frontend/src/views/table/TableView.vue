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
        value-format="YYYY-MM-DD"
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
        <el-dropdown @command="handleExport">
          <el-button>
            <el-icon><Download /></el-icon>导出<el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="excel">导出 Excel</el-dropdown-item>
              <el-dropdown-item command="pdf">导出 PDF</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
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

    <!-- ========== 骨架屏 / 表格 ========== -->
    <SkeletonTable v-if="tableLoading && tableData.length === 0" :row-count="5" :columns="8" />
    <div v-else class="table-container glass-card">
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
          <el-input-number v-model="formData.amount" :min="0" :precision="2" placeholder="请输入金额" style="width: 100%">
            <template #prefix>¥</template>
          </el-input-number>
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

<script setup lang="ts">
/**
 * 数据列表页 — 组合式 API
 * 搜索筛选 + 表格分页 + CRUD 弹窗 + 批量操作
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import request from '@/api'
import { useDebounce } from '@/composables/useDebounce'
import { exportExcel, exportPDF } from '@/composables/useExport'
import SkeletonTable from '@/components/SkeletonTable.vue'

// ---------- 搜索表单 ----------
const searchForm = reactive({
  keyword: '',
  category: '',
  // element-plus daterange + value-format 返回 [开始, 结束] 字符串数组
  dateRange: null as [string, string] | null,
  status: ''
})

// 防抖关键词，避免频繁请求
const keywordRef = ref('')
const debouncedKeyword = useDebounce(keywordRef, 300)

// ---------- 表格数据 ----------
const tableLoading = ref(false)
const tableData = ref<Record<string, any>[]>([])
const selectedRows = ref<Record<string, any>[]>([])

const pagination = reactive({ page: 1, size: 10, total: 0 })

// 分页获取数据
async function fetchData() {
  tableLoading.value = true
  try {
    // 日期区间是 daterange 的两元素数组（value-format 统一成 YYYY-MM-DD），
    // 之前完全没带给后端，导致"选了日期也不生效"。
    const range = searchForm.dateRange
    const params = {
      page: pagination.page,
      size: pagination.size,
      keyword: debouncedKeyword.value || undefined,
      category: searchForm.category || undefined,
      status: searchForm.status || undefined,
      dateFrom: range?.[0] || undefined,
      dateTo: range?.[1] || undefined
    }
    const res = await request.get('/table/list', { params })
    pagination.total = res.data.total
    tableData.value = res.data.rows || []
  } catch (e) {
    // 请求失败时保持空列表
  } finally {
    tableLoading.value = false
  }
}

// 搜索
function handleSearch() {
  keywordRef.value = searchForm.keyword
  pagination.page = 1
  fetchData()
}

// 重置搜索
function handleReset() {
  Object.assign(searchForm, { keyword: '', category: '', dateRange: null, status: '' })
  pagination.page = 1
  fetchData()
}

// 表格选中变化
function handleSelectionChange(rows: Record<string, any>[]) {
  selectedRows.value = rows
}

// ---------- 弹窗 ----------
const dialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const editingId = ref<number | string | null>(null)

const formData = reactive({
  name: '', category: '', amount: undefined, status: '', date: ''
})

const formRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  amount: [
    { required: true, message: '请输入金额', trigger: 'blur' },
    { type: 'number', min: 0, message: '金额必须大于等于 0', trigger: 'blur' }
  ],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  date: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

const dialogTitle = computed(() => editingId.value ? '编辑数据' : '新增数据')

// 打开新增弹窗
function openAddDialog() {
  editingId.value = null
  Object.assign(formData, { name: '', category: '', amount: '', status: '', date: '' })
  dialogVisible.value = true
}

// 打开编辑弹窗
function openEditDialog(row: Record<string, any>) {
  editingId.value = row.id
  Object.assign(formData, {
    name: row.name,
    category: row.category,
    amount: parseFloat(row.amount?.toString().replace('¥', '').replace(',', '')) || 0,
    status: row.status,
    date: row.date
  })
  dialogVisible.value = true
}

// 提交表单
async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const payload = {
      name: formData.name,
      category: formData.category,
      amount: formData.amount,
      status: formData.status,
      date: formData.date
    }
    if (editingId.value) {
      await request.put('/table', { ...payload, id: editingId.value })
      ElMessage.success('编辑成功')
    } else {
      await request.post('/table', payload)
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

// 删除单条
function handleDelete(row: Record<string, any>) {
  ElMessageBox.confirm(
    `确定要删除「${row.name}」吗？此操作不可恢复。`,
    '删除确认',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    await request.delete(`/table/${row.id}`)
    ElMessage.success('删除成功')
    fetchData()
  }).catch(() => {})
}

// 批量删除
function handleBatchDelete() {
  const count = selectedRows.value.length
  ElMessageBox.confirm(
    `确定要删除选中的 ${count} 条数据吗？此操作不可恢复。`,
    '批量删除',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    const ids = selectedRows.value.map(r => r.id)
    await request.delete('/table/batch', { data: ids })
    selectedRows.value = []
    ElMessage.success(`已删除 ${count} 条数据`)
    fetchData()
  }).catch(() => {})
}

onMounted(() => fetchData())

// 导出列定义
const exportColumns = [
  { prop: 'name', label: '名称' },
  { prop: 'category', label: '分类' },
  { prop: 'amount', label: '金额' },
  { prop: 'status', label: '状态' },
  { prop: 'date', label: '日期' }
]

function handleExport(command: string) {
  if (command === 'excel') {
    exportExcel(tableData.value, exportColumns, '数据列表')
  } else if (command === 'pdf') {
    exportPDF(tableData.value, exportColumns, '数据列表', '数据列表报表')
  }
}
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
