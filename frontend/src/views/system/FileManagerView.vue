<template>
  <div class="page-container system-page">
    <section class="system-hero file-hero">
      <div>
        <p class="system-hero__eyebrow">Asset vault</p>
        <h1>文件管理</h1>
        <p>集中查看上传文件的来源、类型和体积，保留可审计的文件资产记录。</p>
      </div>
      <el-upload :show-file-list="false" :http-request="uploadFile">
        <el-button type="primary">上传文件</el-button>
      </el-upload>
    </section>

    <el-card class="glass-card system-card">
      <div class="metric-strip">
        <div class="metric-card">
          <span>文件总数</span>
          <strong>{{ pagination.total }}</strong>
        </div>
        <div class="metric-card">
          <span>当前页体积</span>
          <strong>{{ formatSize(currentPageSize) }}</strong>
        </div>
        <div class="metric-card">
          <span>允许类型</span>
          <strong>12</strong>
        </div>
      </div>

      <div class="filter-strip">
        <el-input
          v-model="query.keyword"
          placeholder="搜索文件名"
          clearable
          class="filter-item filter-item--wide"
          @keyup.enter="handleSearch"
        />
        <div class="filter-actions">
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="rows" stripe border empty-text="暂无文件记录">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="originalName" label="原始文件名" min-width="220" show-overflow-tooltip />
        <el-table-column label="类型" width="96">
          <template #default="{ row }">
            <el-tag effect="plain" :type="fileTypeTag(row.extension)">{{ (row.extension || '-').toUpperCase() }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="大小" width="120">
          <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
        </el-table-column>
        <el-table-column prop="uploader" label="上传人" width="120" />
        <el-table-column prop="createTime" label="上传时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openFile(row)">查看</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        background
        layout="total, sizes, prev, pager, next"
        :total="pagination.total"
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        @current-change="fetchData"
        @size-change="fetchData"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api'
import { useDebounce } from '@/composables/useDebounce'

const loading = ref(false)
const rows = ref<Record<string, any>[]>([])
const query = reactive({ keyword: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })

const keywordRef = ref('')
const debouncedKeyword = useDebounce(keywordRef, 300)

const currentPageSize = computed(() => rows.value.reduce((total, row) => total + Number(row.fileSize || 0), 0))

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/file/list', {
      params: { keyword: debouncedKeyword.value || undefined, page: pagination.page, size: pagination.size }
    })
    rows.value = res.data.rows || []
    pagination.total = res.data.total || 0
  } catch {
    // 错误已在拦截器中处理
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  keywordRef.value = query.keyword
  pagination.page = 1
  fetchData()
}

function handleReset() {
  query.keyword = ''
  handleSearch()
}

async function uploadFile({ file }: { file: File }) {
  try {
    const form = new FormData()
    form.append('file', file)
    await request.post('/file/upload', form)
    ElMessage.success('文件已上传')
    fetchData()
  } catch {
    // 错误已在拦截器中处理
  }
}

function openFile(row: Record<string, any>) {
  window.open(row.fileUrl, '_blank')
}

function handleDelete(row: Record<string, any>) {
  ElMessageBox.confirm('仅删除文件记录，不会影响已生成的业务数据，确定继续吗？', '删除文件记录', { type: 'warning' })
    .then(async () => {
      await request.delete(`/file/${row.id}`)
      ElMessage.success('文件记录已删除')
      fetchData()
    })
    .catch(() => {})
}

function formatSize(size = 0) {
  const value = Number(size || 0)
  if (value < 1024) return `${value} B`
  if (value < 1024 * 1024) return `${(value / 1024).toFixed(1)} KB`
  return `${(value / 1024 / 1024).toFixed(1)} MB`
}

function fileTypeTag(extension: string) {
  const ext = String(extension || '').toLowerCase()
  if (['jpg', 'jpeg', 'png', 'gif'].includes(ext)) return 'success'
  if (['zip'].includes(ext)) return 'warning'
  if (['pdf', 'doc', 'docx', 'xls', 'xlsx'].includes(ext)) return 'primary'
  return 'info'
}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.metric-strip {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.metric-card {
  padding: 14px 16px;
  border-radius: 14px;
  background: rgba(91, 141, 239, 0.07);
  border: 1px solid rgba(91, 141, 239, 0.12);

  span {
    display: block;
    margin-bottom: 8px;
    color: var(--color-text-secondary);
    font-size: 12px;
  }

  strong {
    font-family: var(--font-family-mono);
    font-size: 20px;
    color: var(--color-text);
  }
}

@media (max-width: 768px) {
  .metric-strip {
    grid-template-columns: 1fr;
  }
}
</style>
