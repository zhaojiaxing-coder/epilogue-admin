<template>
  <div class="page-container system-page">
    <section class="system-hero">
      <div>
        <p class="system-hero__eyebrow">Runtime switches</p>
        <h1>参数配置</h1>
        <p>把系统开关和展示文案集中管理，便于演示、部署和后续主题扩展。</p>
      </div>
      <el-button type="primary" @click="openDialog()">新增参数</el-button>
    </section>

    <el-card class="glass-card system-card">
      <div class="filter-strip">
        <el-input
          v-model="query.keyword"
          placeholder="搜索参数名称或键名"
          clearable
          class="filter-item filter-item--wide"
          @keyup.enter="handleSearch"
        />
        <div class="filter-actions">
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="rows" stripe border empty-text="暂无参数配置">
        <el-table-column prop="configName" label="参数名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="configKey" label="参数键名" min-width="190" show-overflow-tooltip>
          <template #default="{ row }">
            <code class="code-token">{{ row.configKey }}</code>
          </template>
        </el-table-column>
        <el-table-column prop="configValue" label="参数键值" min-width="180" show-overflow-tooltip />
        <el-table-column label="内置" width="90">
          <template #default="{ row }">
            <el-tag :type="row.configType === 'Y' ? 'warning' : 'info'" effect="plain">
              {{ row.configType === 'Y' ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑参数' : '新增参数'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="参数名称"><el-input v-model="form.configName" /></el-form-item>
        <el-form-item label="参数键名"><el-input v-model="form.configKey" /></el-form-item>
        <el-form-item label="参数键值"><el-input v-model="form.configValue" /></el-form-item>
        <el-form-item label="系统内置">
          <el-select v-model="form.configType" class="form-select">
            <el-option label="是" value="Y" />
            <el-option label="否" value="N" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api'
import { useDebounce } from '@/composables/useDebounce'

const loading = ref(false)
const rows = ref([])
const dialogVisible = ref(false)
const query = reactive({ keyword: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const form = reactive({ id: null, configName: '', configKey: '', configValue: '', configType: 'N', remark: '' })

const keywordRef = ref('')
const debouncedKeyword = useDebounce(keywordRef, 300)

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/system/config/list', {
      params: { keyword: debouncedKeyword.value || undefined, page: pagination.page, size: pagination.size }
    })
    rows.value = res.data.rows || []
    pagination.total = res.data.total || 0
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

function openDialog(row = {}) {
  Object.assign(form, { id: null, configName: '', configKey: '', configValue: '', configType: 'N', remark: '' }, row)
  dialogVisible.value = true
}

async function submitForm() {
  try {
    if (form.id) await request.put('/system/config', form)
    else await request.post('/system/config', form)
    ElMessage.success('参数已保存')
    dialogVisible.value = false
    fetchData()
  } catch {
    // 错误已在拦截器中处理
  }
}

function handleDelete(row) {
  ElMessageBox.confirm('删除参数后相关功能会使用默认值，确定继续吗？', '删除参数', { type: 'warning' })
    .then(async () => {
      await request.delete(`/system/config/${row.id}`)
      ElMessage.success('参数已删除')
      fetchData()
    })
    .catch(() => {})
}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.system-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.system-hero {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  padding: 22px 24px;
  border-radius: 18px;
  background:
    linear-gradient(135deg, rgba(91, 141, 239, 0.12), rgba(245, 108, 108, 0.04)),
    repeating-linear-gradient(90deg, rgba(91, 141, 239, 0.12) 0 1px, transparent 1px 18px),
    #fff;
  border: 1px solid rgba(91, 141, 239, 0.14);

  h1 {
    margin: 4px 0 6px;
    font-size: 24px;
    letter-spacing: 0.02em;
  }

  p {
    color: var(--color-text-secondary);
  }
}

.system-hero__eyebrow {
  font-family: var(--font-family-mono);
  font-size: 12px;
  color: var(--color-primary);
  text-transform: uppercase;
  letter-spacing: 0.14em;
}

.system-card {
  :deep(.el-card__body) {
    padding: 20px;
  }
}

.filter-strip {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.filter-item--wide {
  width: 260px;
}

.filter-actions {
  display: flex;
  gap: 8px;
}

.code-token {
  padding: 2px 6px;
  border-radius: 6px;
  background: var(--color-primary-bg);
  color: var(--color-primary-dark);
  font-family: var(--font-family-mono);
  font-size: 12px;
}

.form-select {
  width: 100%;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .system-hero {
    align-items: stretch;
    flex-direction: column;
  }

  .filter-item--wide,
  .filter-actions {
    width: 100%;
  }
}
</style>
