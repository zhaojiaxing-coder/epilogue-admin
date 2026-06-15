<!--
  表单页 — 新增/编辑模式，卡片式布局，完整校验
-->
<template>
  <div class="page-container">
    <el-card class="form-card">
      <template #header>
        <div class="form-card__header">
          <span>{{ isEdit ? '编辑记录' : '新增记录' }}</span>
          <el-tag v-if="isEdit" type="info" size="small">ID: {{ route.params.id }}</el-tag>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" label-position="right">
        <!-- 基本信息 -->
        <div class="form-section">
          <div class="form-section__title">基本信息</div>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="项目名称" prop="name"><el-input v-model="form.name" placeholder="请输入项目名称" /></el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="项目分类" prop="category">
                <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
                  <el-option label="科技" value="科技" /><el-option label="教育" value="教育" />
                  <el-option label="金融" value="金融" /><el-option label="医疗" value="医疗" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="负责人" prop="owner"><el-input v-model="form.owner" placeholder="请输入负责人" /></el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="联系电话" prop="phone"><el-input v-model="form.phone" placeholder="请输入联系电话" /></el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 详细信息 -->
        <div class="form-section">
          <div class="form-section__title">详细信息</div>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="预算金额" prop="budget"><el-input v-model="form.budget" placeholder="请输入预算金额"><template #prefix>¥</template></el-input></el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="截止日期" prop="deadline">
                <el-date-picker v-model="form.deadline" type="date" placeholder="请选择截止日期" style="width: 100%" value-format="YYYY-MM-DD" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="优先级" prop="priority">
                <el-radio-group v-model="form.priority">
                  <el-radio value="high">高</el-radio><el-radio value="medium">中</el-radio><el-radio value="low">低</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="是否公开" prop="isPublic">
                <el-switch v-model="form.isPublic" active-text="公开" inactive-text="私有" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="项目描述" prop="description">
            <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入项目描述" maxlength="500" show-word-limit />
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button @click="router.back()">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">{{ isEdit ? '保存修改' : '立即创建' }}</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const formRef = ref(null)
const submitLoading = ref(false)

const form = reactive({
  name: '', category: '', owner: '', phone: '', budget: '', deadline: '', priority: 'medium', isPublic: true, description: ''
})

const rules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }, { min: 2, max: 50, message: '长度 2-50 个字符', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  owner: [{ required: true, message: '请输入负责人', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  budget: [{ required: true, message: '请输入预算金额', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止日期', trigger: 'change' }],
  description: [{ required: true, message: '请输入项目描述', trigger: 'blur' }]
}

onMounted(() => {
  if (isEdit.value) {
    Object.assign(form, { name: '示例项目', category: '科技', owner: '张三', phone: '13800138000', budget: '50000', deadline: '2024-12-31', priority: 'high', isPublic: true, description: '这是一个示例项目描述，用于演示编辑模式下的数据回填效果。' })
  }
})

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  setTimeout(() => {
    ElMessage.success(isEdit.value ? '修改成功' : '创建成功')
    submitLoading.value = false
    router.push('/table')
  }, 800)
}
</script>

<style lang="scss" scoped>
.form-card { max-width: 900px; }
.form-card__header { display: flex; align-items: center; justify-content: space-between; }

.form-section {
  margin-bottom: var(--spacing-lg);
  &__title {
    font-size: 15px; font-weight: 600; color: var(--color-text);
    padding-bottom: var(--spacing-sm); margin-bottom: var(--spacing-md);
    border-bottom: 1px solid var(--color-border-light);
    position: relative; padding-left: 12px;
    &::before {
      content: ''; position: absolute; left: 0; top: 50%; transform: translateY(-50%);
      width: 3px; height: 16px; background: var(--color-primary); border-radius: 2px;
    }
  }
}

.form-actions {
  display: flex; justify-content: center; gap: var(--spacing-md);
  padding-top: var(--spacing-lg); border-top: 1px solid var(--color-border-light);
}
</style>
