<template>
  <div class="page-container system-page">
    <section class="system-hero">
      <div>
        <p class="system-hero__eyebrow">Vocabulary registry</p>
        <h1>字典管理</h1>
        <p>把状态、类型和枚举值沉淀为统一词表，减少页面硬编码和口径漂移。</p>
      </div>
      <el-button type="primary" @click="openTypeDialog()">新增字典</el-button>
    </section>

    <el-card class="glass-card system-card">
      <div class="filter-strip">
        <el-input
          v-model="query.keyword"
          placeholder="搜索字典名称或类型"
          clearable
          class="filter-item filter-item--wide"
          @keyup.enter="handleSearch"
        />
        <div class="filter-actions">
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>

      <div class="dict-grid">
        <section class="dict-panel">
          <div class="panel-title">
            <div>
              <span class="panel-title__label">Type</span>
              <strong>字典类型</strong>
            </div>
            <el-tag effect="plain">{{ pagination.total }} 项</el-tag>
          </div>

          <el-table
            v-loading="loading"
            :data="types"
            stripe
            border
            highlight-current-row
            empty-text="暂无字典类型"
            @row-click="selectType"
          >
            <el-table-column prop="dictName" label="字典名称" min-width="140" show-overflow-tooltip />
            <el-table-column prop="dictType" label="字典类型" min-width="160" show-overflow-tooltip>
              <template #default="{ row }">
                <code class="code-token">{{ row.dictType }}</code>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
                <el-button link type="primary" @click.stop="openTypeDialog(row)">编辑</el-button>
                <el-button link type="danger" @click.stop="deleteType(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            class="pagination"
            background
            layout="total, prev, pager, next"
            :total="pagination.total"
            v-model:current-page="pagination.page"
            @current-change="fetchTypes"
          />
        </section>

        <section class="dict-panel dict-panel--accent">
          <div class="panel-title">
            <div>
              <span class="panel-title__label">Data</span>
              <strong>{{ currentType?.dictName || '请选择字典' }}</strong>
            </div>
            <el-button :disabled="!currentType" type="primary" @click="openDataDialog()">新增数据</el-button>
          </div>

          <el-empty v-if="!currentType" description="点击左侧字典后维护数据项" />
          <el-table v-else :data="dataRows" stripe border empty-text="暂无字典数据">
            <el-table-column prop="label" label="标签" min-width="140" />
            <el-table-column prop="value" label="值" min-width="140">
              <template #default="{ row }">
                <code class="code-token">{{ row.value }}</code>
              </template>
            </el-table-column>
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
                <el-button link type="primary" @click="openDataDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="deleteData(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </section>
      </div>
    </el-card>

    <el-dialog v-model="typeDialog" :title="typeForm.id ? '编辑字典' : '新增字典'" width="460px">
      <el-form :model="typeForm" label-width="90px">
        <el-form-item label="字典名称"><el-input v-model="typeForm.dictName" /></el-form-item>
        <el-form-item label="字典类型"><el-input v-model="typeForm.dictType" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="typeForm.remark" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialog = false">取消</el-button>
        <el-button type="primary" @click="submitType">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="dataDialog" :title="dataForm.id ? '编辑数据' : '新增数据'" width="460px">
      <el-form :model="dataForm" label-width="90px">
        <el-form-item label="标签"><el-input v-model="dataForm.label" /></el-form-item>
        <el-form-item label="值"><el-input v-model="dataForm.value" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="dataForm.sort" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataDialog = false">取消</el-button>
        <el-button type="primary" @click="submitData">保存</el-button>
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
const types = ref([])
const dataRows = ref([])
const currentType = ref(null)
const typeDialog = ref(false)
const dataDialog = ref(false)
const query = reactive({ keyword: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const typeForm = reactive({ id: null, dictName: '', dictType: '', remark: '', status: '0' })
const dataForm = reactive({ id: null, dictType: '', label: '', value: '', sort: 0, status: '0' })

const keywordRef = ref('')
const debouncedKeyword = useDebounce(keywordRef, 300)

async function fetchTypes() {
  loading.value = true
  try {
    const res = await request.get('/system/dict/type/list', {
      params: { keyword: debouncedKeyword.value || undefined, page: pagination.page, size: pagination.size }
    })
    types.value = res.data.rows || []
    pagination.total = res.data.total || 0
    if (currentType.value && !types.value.some((item) => item.id === currentType.value.id)) {
      currentType.value = null
      dataRows.value = []
    }
  } finally {
    loading.value = false
  }
}

async function fetchDataRows() {
  if (!currentType.value) return
  const res = await request.get(`/system/dict/data/${currentType.value.dictType}`)
  dataRows.value = res.data || []
}

function handleSearch() {
  keywordRef.value = query.keyword
  pagination.page = 1
  fetchTypes()
}

function handleReset() {
  query.keyword = ''
  handleSearch()
}

function selectType(row) {
  currentType.value = row
  fetchDataRows()
}

function openTypeDialog(row = {}) {
  Object.assign(typeForm, { id: null, dictName: '', dictType: '', remark: '', status: '0' }, row)
  typeDialog.value = true
}

async function submitType() {
  try {
    if (typeForm.id) await request.put('/system/dict/type', typeForm)
    else await request.post('/system/dict/type', typeForm)
    ElMessage.success('字典已保存')
    typeDialog.value = false
    fetchTypes()
  } catch {
    // 错误已在拦截器中处理
  }
}

function deleteType(row) {
  ElMessageBox.confirm('删除字典类型会影响对应数据项，确定继续吗？', '删除字典', { type: 'warning' })
    .then(async () => {
      await request.delete(`/system/dict/type/${row.id}`)
      ElMessage.success('字典已删除')
      fetchTypes()
    })
    .catch(() => {})
}

function openDataDialog(row = {}) {
  Object.assign(dataForm, { id: null, dictType: currentType.value?.dictType, label: '', value: '', sort: 0, status: '0' }, row)
  dataDialog.value = true
}

async function submitData() {
  try {
    if (dataForm.id) await request.put('/system/dict/data', dataForm)
    else await request.post('/system/dict/data', dataForm)
    ElMessage.success('字典数据已保存')
    dataDialog.value = false
    fetchDataRows()
  } catch {
    // 错误已在拦截器中处理
  }
}

function deleteData(row) {
  ElMessageBox.confirm('确定删除该字典数据吗？', '删除数据', { type: 'warning' })
    .then(async () => {
      await request.delete(`/system/dict/data/${row.id}`)
      ElMessage.success('字典数据已删除')
      fetchDataRows()
    })
    .catch(() => {})
}

onMounted(fetchTypes)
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
    linear-gradient(135deg, rgba(91, 141, 239, 0.12), rgba(230, 162, 60, 0.05)),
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

.dict-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 16px;
}

.dict-panel {
  min-width: 0;
  padding: 16px;
  border: 1px solid var(--color-border-light);
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.72);
}

.dict-panel--accent {
  background:
    linear-gradient(180deg, rgba(91, 141, 239, 0.06), rgba(255, 255, 255, 0.72) 120px),
    rgba(255, 255, 255, 0.72);
}

.panel-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;

  strong {
    display: block;
    font-size: 16px;
  }
}

.panel-title__label {
  display: block;
  margin-bottom: 4px;
  color: var(--color-primary);
  font-family: var(--font-family-mono);
  font-size: 11px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.code-token {
  padding: 2px 6px;
  border-radius: 6px;
  background: var(--color-primary-bg);
  color: var(--color-primary-dark);
  font-family: var(--font-family-mono);
  font-size: 12px;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}

@media (max-width: 1100px) {
  .dict-grid {
    grid-template-columns: 1fr;
  }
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
