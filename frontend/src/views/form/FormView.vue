<!--
  表单页 — 新增/编辑模式，三区段卡片式布局，完整校验 + 文件上传
-->
<template>
  <div class="page-container">
    <el-card class="form-card glass-card">
      <template #header>
        <div class="form-card__header">
          <span>{{ isEdit ? '编辑记录' : '新增记录' }}</span>
          <el-tag v-if="isEdit" type="info" size="small" round>ID: {{ route.params.id }}</el-tag>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" label-position="right">
        <!-- ========== 基本信息 ========== -->
        <div class="form-section">
          <div class="form-section__title">基本信息</div>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="项目名称" prop="name">
                <el-input v-model="form.name" placeholder="请输入项目名称" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="项目分类" prop="category">
                <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
                  <el-option label="科技" value="科技" />
                  <el-option label="教育" value="教育" />
                  <el-option label="金融" value="金融" />
                  <el-option label="医疗" value="医疗" />
                  <el-option label="零售" value="零售" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="项目描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              placeholder="请输入项目描述信息"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- ========== 详细信息 ========== -->
        <div class="form-section">
          <div class="form-section__title">详细信息</div>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="价格" prop="price">
                <el-input-number
                  v-model="form.price"
                  :min="0"
                  :max="999999"
                  :precision="2"
                  :controls="true"
                  placeholder="请输入价格"
                  style="width: 100%"
                >
                  <template #prefix>¥</template>
                </el-input-number>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="库存" prop="stock">
                <el-input-number
                  v-model="form.stock"
                  :min="0"
                  :max="99999"
                  :step="1"
                  placeholder="请输入库存数量"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="负责人" prop="owner">
                <el-input v-model="form.owner" placeholder="请输入负责人" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="联系电话" prop="phone">
                <el-input v-model="form.phone" placeholder="请输入联系电话" clearable />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="优先级" prop="priority">
                <el-radio-group v-model="form.priority">
                  <el-radio-button value="high">高优先级</el-radio-button>
                  <el-radio-button value="medium">中优先级</el-radio-button>
                  <el-radio-button value="low">低优先级</el-radio-button>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="状态" prop="status">
                <el-switch
                  v-model="form.status"
                  active-text="启用"
                  inactive-text="禁用"
                  inline-prompt
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- ========== 附加信息 ========== -->
        <div class="form-section">
          <div class="form-section__title">附加信息</div>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="生效日期" prop="effectiveDate">
                <el-date-picker
                  v-model="form.effectiveDate"
                  type="date"
                  placeholder="请选择生效日期"
                  style="width: 100%"
                  value-format="YYYY-MM-DD"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="截止日期" prop="deadline">
                <el-date-picker
                  v-model="form.deadline"
                  type="date"
                  placeholder="请选择截止日期"
                  style="width: 100%"
                  value-format="YYYY-MM-DD"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="附件上传" prop="file">
            <el-upload
              class="form-upload"
              drag
              :auto-upload="false"
              :limit="1"
              :on-exceed="handleExceed"
              :on-change="handleFileChange"
              accept=".pdf,.doc,.docx,.xls,.xlsx,.zip"
            >
              <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
              <div class="el-upload__text">
                拖拽文件到此处或 <em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  支持 PDF、Word、Excel、ZIP 格式，单个文件不超过 10MB
                </div>
              </template>
            </el-upload>
          </el-form-item>
        </div>

        <!-- 操作按钮 -->
        <div class="form-actions">
          <el-button @click="router.back()" round>取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit" round>
            {{ isEdit ? '保存修改' : '立即创建' }}
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
/**
 * 表单页 — 组合式 API
 * 新增/编辑双模式，三区段表单 + 文件上传
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, UploadUserFile } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import request from '@/api'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const formRef = ref<FormInstance>()
const submitLoading = ref(false)

// ---------- 表单数据 ----------
const form = reactive({
  name: '',
  category: '',
  description: '',
  price: null as number | null,
  stock: null as number | null,
  owner: '',
  phone: '',
  priority: 'medium',
  status: true,
  effectiveDate: '',
  deadline: '',
  file: null as UploadUserFile | null
})

// ---------- 校验规则 ----------
const rules = {
  name: [
    { required: true, message: '请输入项目名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度 2-50 个字符', trigger: 'blur' }
  ],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  description: [{ required: true, message: '请输入项目描述', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  owner: [{ required: true, message: '请输入负责人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  effectiveDate: [{ required: true, message: '请选择生效日期', trigger: 'change' }],
  deadline: [{ required: true, message: '请选择截止日期', trigger: 'change' }]
}

// ---------- 文件上传 ----------
function handleFileChange(file: UploadUserFile) {
  form.file = file
}

function handleExceed() {
  ElMessage.warning('最多只能上传 1 个文件')
}

// ---------- 编辑模式数据回填 ----------
onMounted(async () => {
  if (isEdit.value) {
    try {
      const res = await request.get(`/table/${route.params.id}`)
      const data = res.data
      Object.assign(form, {
        name: data.name || '',
        category: data.category || '',
        description: data.description || '',
        price: data.amount || null,
        stock: data.stock || null,
        owner: data.owner || '',
        phone: data.phone || '',
        priority: data.priority || 'medium',
        status: data.status === '已完成',
        effectiveDate: data.date || '',
        deadline: data.deadline || ''
      })
    } catch (e) {
      ElMessage.error('加载数据失败')
      router.push('/table')
    }
  }
})

// ---------- 提交 ----------
async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const payload = {
      name: form.name,
      category: form.category,
      description: form.description,
      amount: form.price,
      status: form.status ? '已完成' : '进行中',
      date: form.effectiveDate
    }
    if (isEdit.value) {
      await request.put('/table', { ...payload, id: route.params.id })
      ElMessage.success('修改成功')
    } else {
      await request.post('/table', payload)
      ElMessage.success('创建成功')
    }
    router.push('/table')
  } catch {
    // 错误已在拦截器中处理
  } finally {
    submitLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
.form-card {
  max-width: 960px;
}

.form-card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
  font-size: 16px;
}

/* ========== 表单区段 ========== */
.form-section {
  margin-bottom: var(--spacing-xl);

  &__title {
    font-size: 15px;
    font-weight: 600;
    color: var(--color-text);
    padding-bottom: var(--spacing-sm);
    margin-bottom: var(--spacing-lg);
    border-bottom: 1px solid var(--color-border-light);
    position: relative;
    padding-left: 14px;

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 3px;
      height: 18px;
      background: linear-gradient(180deg, var(--color-primary), var(--color-primary-light));
      border-radius: 2px;
    }
  }
}

/* ========== 上传区域 ========== */
.form-upload {
  :deep(.el-upload-dragger) {
    border-radius: var(--radius-lg);
    border: 2px dashed var(--color-border);
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--color-primary-light);
      background: var(--color-primary-bg);
    }
  }
}

/* ========== 操作按钮 ========== */
.form-actions {
  display: flex;
  justify-content: center;
  gap: var(--spacing-md);
  padding-top: var(--spacing-lg);
  border-top: 1px solid var(--color-border-light);
}
</style>
