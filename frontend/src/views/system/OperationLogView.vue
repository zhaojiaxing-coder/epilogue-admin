<template>
  <div class="page-container system-page">
    <section class="system-hero">
      <div>
        <p class="system-hero__eyebrow">Audit trail</p>
        <h1>操作日志</h1>
        <p>记录关键请求的操作者、入口、耗时和结果，便于答辩时说明系统审计能力。</p>
      </div>
      <el-button type="danger" plain @click="handleClean">清空日志</el-button>
    </section>

    <el-card class="glass-card system-card">
      <div class="filter-strip">
        <el-input
          v-model="query.keyword"
          placeholder="搜索模块、地址或操作人"
          clearable
          class="filter-item filter-item--wide"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="query.businessType" placeholder="业务类型" clearable class="filter-item">
          <el-option label="查询" value="QUERY" />
          <el-option label="新增" value="CREATE" />
          <el-option label="修改" value="UPDATE" />
          <el-option label="删除" value="DELETE" />
          <el-option label="上传" value="UPLOAD" />
          <el-option label="登录" value="LOGIN" />
          <el-option label="登出" value="LOGOUT" />
        </el-select>
        <el-select v-model="query.status" placeholder="执行状态" clearable class="filter-item">
          <el-option label="成功" value="0" />
          <el-option label="失败" value="1" />
        </el-select>
        <div class="filter-actions">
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
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="rows" stripe border empty-text="暂无操作日志">
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="log-detail">
              <div class="log-detail__item">
                <span class="log-detail__label">调用方法</span>
                <code>{{ row.method || '-' }}</code>
              </div>
              <div class="log-detail__item">
                <span class="log-detail__label">请求参数</span>
                <pre>{{ formatJson(row.params) }}</pre>
              </div>
              <div class="log-detail__item">
                <span class="log-detail__label">返回结果</span>
                <pre>{{ formatJson(row.result) }}</pre>
              </div>
              <div v-if="row.errorMsg" class="log-detail__item log-detail__item--error">
                <span class="log-detail__label">失败信息</span>
                <pre>{{ row.errorMsg }}</pre>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="模块" width="120" />
        <el-table-column label="类型" width="96">
          <template #default="{ row }">
            <el-tag effect="plain" :type="businessTypeTag(row.businessType)">{{ businessTypeText(row.businessType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestMethod" label="方法" width="86" />
        <el-table-column prop="requestUri" label="请求地址" min-width="220" show-overflow-tooltip />
        <el-table-column prop="operatorName" label="操作人" width="120" />
        <el-table-column prop="operatorIp" label="IP" width="140" />
        <el-table-column label="耗时" width="110">
          <template #default="{ row }">{{ row.costTime }} ms</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === '0' ? 'success' : 'danger'">
              {{ row.status === '0' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="errorMsg" label="失败信息" min-width="180" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api'
import { useDebounce } from '@/composables/useDebounce'
import { exportExcel, exportPDF } from '@/composables/useExport'

const loading = ref(false)
const rows = ref<Record<string, any>[]>([])
const query = reactive({ keyword: '', businessType: '', status: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })

const keywordRef = ref('')
const debouncedKeyword = useDebounce(keywordRef, 300)

const businessTypeMap: Record<string, string> = {
  QUERY: '查询',
  CREATE: '新增',
  UPDATE: '修改',
  DELETE: '删除',
  CLEAN: '清空',
  UPLOAD: '上传',
  LOGIN: '登录',
  LOGOUT: '登出'
}

function businessTypeText(type: string) {
  return businessTypeMap[type] || type || '其他'
}

function businessTypeTag(type: string) {
  if (['DELETE', 'CLEAN'].includes(type)) return 'danger'
  if (['CREATE', 'UPLOAD'].includes(type)) return 'success'
  if (type === 'UPDATE') return 'warning'
  return 'info'
}

function formatJson(value: string) {
  if (!value) return '-'
  try {
    return JSON.stringify(JSON.parse(value), null, 2)
  } catch (e) {
    return value
  }
}

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/system/operation-log/list', {
      params: { keyword: debouncedKeyword.value || undefined, businessType: query.businessType || undefined, status: query.status || undefined, page: pagination.page, size: pagination.size }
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
  Object.assign(query, { keyword: '', businessType: '', status: '' })
  handleSearch()
}

function handleDelete(row: Record<string, any>) {
  ElMessageBox.confirm('删除后无法在页面中恢复，确定继续吗？', '删除日志', { type: 'warning' })
    .then(async () => {
      await request.delete(`/system/operation-log/${row.id}`)
      ElMessage.success('日志已删除')
      fetchData()
    })
    .catch(() => {})
}

function handleClean() {
  ElMessageBox.confirm('这会清空所有审计记录，请确认已完成备份。', '清空日志', { type: 'warning' })
    .then(async () => {
      await request.delete('/system/operation-log/clean')
      ElMessage.success('日志已清空')
      fetchData()
    })
    .catch(() => {})
}

onMounted(fetchData)

const exportColumns = [
  { prop: 'title', label: '模块' },
  { prop: 'businessType', label: '类型' },
  { prop: 'requestMethod', label: '方法' },
  { prop: 'requestUri', label: '请求地址' },
  { prop: 'operatorName', label: '操作人' },
  { prop: 'operatorIp', label: 'IP' },
  { prop: 'costTime', label: '耗时(ms)' },
  { prop: 'status', label: '状态' },
  { prop: 'errorMsg', label: '失败信息' },
  { prop: 'createTime', label: '时间' }
]

function handleExport(command: string) {
  const data: Record<string, any>[] = rows.value.map(r => ({
    ...r,
    businessType: businessTypeText(r.businessType),
    status: r.status === '0' ? '成功' : '失败'
  }))
  if (command === 'excel') {
    exportExcel(data, exportColumns, '操作日志')
  } else if (command === 'pdf') {
    exportPDF(data, exportColumns, '操作日志', '操作日志报表')
  }
}
</script>

<style lang="scss" scoped>
.log-detail {
  display: grid;
  gap: 12px;
  padding: 8px 16px 16px 48px;

  &__item {
    display: grid;
    gap: 6px;
  }

  &__label {
    color: var(--el-text-color-secondary);
    font-size: 13px;
  }

  code,
  pre {
    margin: 0;
    padding: 10px 12px;
    border-radius: 8px;
    background: var(--el-fill-color-light);
    color: var(--el-text-color-primary);
    white-space: pre-wrap;
    word-break: break-all;
  }

  &__item--error pre {
    color: var(--el-color-danger);
    background: var(--el-color-danger-light-9);
  }
}
</style>
