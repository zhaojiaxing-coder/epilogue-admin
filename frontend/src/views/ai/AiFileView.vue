<!--
  AI 文件分析页面 — 多模态文件理解
  上传图片/PDF → AI 自动 OCR、描述、摘要
-->
<template>
  <div class="page-container">
    <!-- 标题区域 -->
    <div class="search-bar">
      <div class="toolbar">
        <h2 class="toolbar__title">AI 文件分析</h2>
        <p class="toolbar__desc">上传图片或 PDF，AI 自动进行 OCR 识别、内容描述和摘要生成</p>
      </div>
    </div>

    <!-- 上传区域 -->
    <div class="glass-card upload-card">
      <el-upload
        ref="uploadRef"
        class="ai-upload"
        drag
        :auto-upload="false"
        :limit="1"
        :on-change="handleFileChange"
        :on-remove="handleRemove"
        :before-upload="beforeUpload"
        accept=".png,.jpg,.jpeg,.gif,.webp,.pdf"
      >
        <el-icon class="ai-upload__icon"><UploadFilled /></el-icon>
        <div class="ai-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="ai-upload__tip">
            支持 PNG、JPG、GIF、WebP、PDF 格式，单文件最大 10MB
          </div>
        </template>
      </el-upload>

      <div v-if="currentFile" style="margin-top: 16px; text-align: center">
        <el-button type="primary" size="large" :loading="analyzing" @click="handleAnalyze">
          <el-icon><MagicStick /></el-icon>
          开始分析
        </el-button>
      </div>
    </div>

    <!-- 分析结果 -->
    <div v-if="result" class="glass-card result-card">
      <div class="result-meta">
        <el-tag type="success" size="small">{{ result.fileType }}</el-tag>
        <span class="meta-name">{{ result.fileName }}</span>
        <span class="meta-time">耗时 {{ result.analysisTimeMs }}ms</span>
      </div>

      <!-- OCR 文本 -->
      <div v-if="result.ocrText" class="result-section">
        <h4>OCR 识别文本</h4>
        <div class="result-card">
          <p>{{ result.ocrText }}</p>
        </div>
      </div>

      <!-- 内容描述 -->
      <div v-if="result.description" class="result-section">
        <h4>内容描述</h4>
        <div class="result-card">
          <p>{{ result.description }}</p>
        </div>
      </div>

      <!-- 摘要 -->
      <div v-if="result.summary" class="result-section">
        <h4>摘要</h4>
        <div class="result-card summary-card">
          <p>{{ result.summary }}</p>
        </div>
      </div>
    </div>

    <!-- 错误提示 -->
    <el-alert
      v-if="errorMsg"
      :title="errorMsg"
      type="error"
      show-icon
      closable
      class="file-error-alert"
      @close="errorMsg = ''"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { MagicStick, UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/api'

const uploadRef = ref(null)
const currentFile = ref(null)
const analyzing = ref(false)
const result = ref(null)
const errorMsg = ref('')

function handleFileChange(file) {
  currentFile.value = file.raw
  result.value = null
  errorMsg.value = ''
}

function handleRemove() {
  currentFile.value = null
  result.value = null
}

function beforeUpload(file) {
  const allowedTypes = ['image/png', 'image/jpeg', 'image/jpg', 'image/gif', 'image/webp', 'application/pdf']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('不支持的文件类型，仅支持 PNG/JPG/GIF/WebP/PDF')
    return false
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过 10MB')
    return false
  }
  return false // 阻止自动上传，手动触发
}

async function handleAnalyze() {
  if (!currentFile.value) {
    ElMessage.warning('请先选择文件')
    return
  }
  analyzing.value = true
  errorMsg.value = ''
  result.value = null
  try {
    const formData = new FormData()
    formData.append('file', currentFile.value)
    const res = await request.post('/ai/file/analyze', formData)
    result.value = res.data
  } catch (e) {
    const msg = e?.response?.data?.message || e.message || '分析失败'
    const traceId = e?.response?.data?.traceId || e.traceId
    errorMsg.value = traceId ? `${msg}（追踪ID：${traceId}）` : msg
  } finally {
    analyzing.value = false
  }
}
</script>

<style lang="scss" scoped>
.ai-upload {
  width: 100%;

  &__icon {
    font-size: 48px;
    color: var(--el-color-primary);
    margin-bottom: 8px;
  }

  &__text {
    font-size: 15px;
    color: var(--el-text-color-regular);

    em {
      color: var(--el-color-primary);
      font-style: normal;
    }
  }

  &__tip {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-top: 8px;
  }
}

.result-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.meta-name {
  font-weight: 500;
}

.meta-time {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin-left: auto;
}

.result-section {
  margin-top: 20px;

  h4 {
    margin: 0 0 10px;
    font-size: 15px;
    font-weight: 600;
  }
}

.result-card {
  background: var(--el-fill-color-light);
  border-radius: 8px;
  padding: 16px;

  p {
    margin: 0;
    line-height: 1.8;
    white-space: pre-wrap;
    word-break: break-word;
  }
}

.summary-card {
  background: linear-gradient(135deg, rgba(79, 126, 232, 0.08), rgba(22, 184, 166, 0.06));
  border: 1px solid rgba(79, 126, 232, 0.15);
}
</style>
