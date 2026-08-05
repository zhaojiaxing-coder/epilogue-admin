<!--
  AI 文件分析页面 — 多模态文件理解
  上传图片/PDF → AI 自动 OCR、描述、摘要
-->
<template>
  <div class="page-container">
    <el-drawer v-model="historyVisible" title="文件分析历史" size="380px" :with-header="true">
      <div class="file-history-toolbar">
        <el-input
          v-model="historyKeyword"
          clearable
          size="small"
          placeholder="搜索文件名 / 摘要"
          @keyup.enter="searchHistory"
          @clear="searchHistory"
        />
        <el-select v-model="historyStatus" size="small" placeholder="状态" @change="searchHistory">
          <el-option label="全部" value="" />
          <el-option label="成功" value="0" />
          <el-option label="失败" value="1" />
        </el-select>
        <el-button text size="small" @click="clearHistory">清空</el-button>
      </div>
      <div v-if="historyList.length === 0" class="file-history-empty">
        <el-empty description="暂无文件分析历史" />
      </div>
      <div v-else class="file-history-list">
        <div
          v-for="item in historyList"
          :key="item.id"
          class="file-history-item"
          @click="loadHistory(item)"
        >
          <div class="file-history-item__main">
            <strong>{{ item.fileName || '未命名文件' }}</strong>
            <el-tag :type="item.status === 'SUCCESS' ? 'success' : 'danger'" size="small">
              {{ item.status === 'SUCCESS' ? '成功' : '失败' }}
            </el-tag>
          </div>
          <p>{{ item.summary || item.errorMessage || item.description || '无摘要' }}</p>
          <div class="file-history-item__meta">
            <span>{{ item.fileType || '未知类型' }}</span>
            <span>{{ formatFileSize(item.fileSize) }}</span>
            <span>{{ item.createTime }}</span>
          </div>
          <el-button text type="danger" size="small" @click.stop="deleteHistory(item.id)">删除</el-button>
        </div>
      </div>
      <el-pagination
        v-if="historyTotal > historyPageSize"
        v-model:current-page="historyPage"
        :page-size="historyPageSize"
        :total="historyTotal"
        layout="prev, pager, next"
        small
        @current-change="fetchHistory"
      />
    </el-drawer>

    <!-- 标题区域 -->
    <div class="search-bar file-hero">
      <div class="toolbar">
        <h2 class="toolbar__title">AI 文件分析</h2>
        <p class="toolbar__desc">统一 AI Pipeline：文件意图识别 → 内容抽取 → 多模态理解 → 摘要生成</p>
        <el-button text class="file-history-entry" @click="openHistory">
          历史记录
        </el-button>
        <div class="file-hero__badges">
          <el-tag type="primary" effect="plain">FILE_ANALYSIS</el-tag>
          <el-tag type="success" effect="plain">File Understanding Agent</el-tag>
          <el-tag type="warning" effect="plain">Tool Trace</el-tag>
        </div>
      </div>
    </div>

    <div class="file-workbench">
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

        <div v-if="currentFile" class="selected-file">
          <div>
            <span class="selected-file__label">已选择文件</span>
            <strong>{{ currentFile.name }}</strong>
            <p>{{ fileProfile.typeLabel }} · {{ fileProfile.sizeLabel }}</p>
          </div>
          <el-button type="primary" size="large" :loading="analyzing" @click="handleAnalyze">
            <el-icon><MagicStick /></el-icon>
            开始分析
          </el-button>
        </div>
      </div>

      <!-- 意图与 Agent 说明 -->
      <div class="glass-card file-agent-card">
        <span class="file-agent-card__eyebrow">Intent & Agent</span>
        <h3>{{ currentFile ? '文件理解意图已就绪' : '等待上传文件' }}</h3>
        <p>{{ currentFile ? '系统将根据文件类型选择 OCR / PDF Parse / Vision Summary 工具链。' : '上传图片或 PDF 后，会自动进入文件分析智能体。' }}</p>
        <div class="agent-route">
          <div class="agent-route__node is-active">Intent Recognizer</div>
          <div class="agent-route__arrow">→</div>
          <div class="agent-route__node">File Agent</div>
          <div class="agent-route__arrow">→</div>
          <div class="agent-route__node">Insight Agent</div>
        </div>
      </div>
    </div>

    <!-- Pipeline 状态 -->
    <div v-if="pipelineVisible" class="glass-card file-pipeline-card">
      <div class="file-pipeline-card__header">
        <div>
          <span>AI Pipeline</span>
          <h3>{{ pipelineTitle }}</h3>
        </div>
        <strong>{{ Math.round(pipelineProgress) }}%</strong>
      </div>
      <el-progress :percentage="pipelineProgress" :show-text="false" :status="analyzing ? undefined : 'success'" />
      <div class="file-pipeline-steps">
        <div
          v-for="(step, index) in filePipelineSteps"
          :key="step.key"
          class="file-pipeline-step"
          :class="{ 'is-active': index === activePipelineIndex, 'is-done': index < activePipelineIndex || result }"
        >
          <div class="file-pipeline-step__dot">{{ index < activePipelineIndex || result ? '✓' : index + 1 }}</div>
          <div>
            <strong>{{ step.label }}</strong>
            <p>{{ step.desc }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 分析结果 -->
    <div v-if="result" class="glass-card result-card">
      <div class="result-meta">
        <el-tag type="success" size="small">{{ result.fileType }}</el-tag>
        <span class="meta-name">{{ result.fileName }}</span>
        <span class="meta-time">耗时 {{ result.analysisTimeMs }}ms</span>
      </div>

      <div class="file-insight-panel">
        <div class="file-insight-panel__header">
          <div>
            <span>AI Insight</span>
            <h3>文件内容理解摘要</h3>
          </div>
          <div class="insight-pulse"></div>
        </div>
        <p>{{ result.summary || result.description || '文件已完成智能解析，可查看下方结构化结果。' }}</p>
        <div class="file-insight-grid">
          <div v-for="card in analysisCards" :key="card.label" class="file-insight-card">
            <span>{{ card.label }}</span>
            <strong>{{ card.value }}</strong>
          </div>
        </div>
      </div>

      <!-- 摘要 -->
      <div v-if="result.summary" class="result-section">
        <h4>摘要</h4>
        <div class="result-card summary-card">
          <p>{{ result.summary }}</p>
        </div>
      </div>

      <!-- 内容描述 -->
      <div v-if="result.description" class="result-section">
        <h4>内容描述</h4>
        <div class="result-card">
          <p>{{ result.description }}</p>
        </div>
      </div>

      <!-- OCR 文本 -->
      <div v-if="result.ocrText" class="result-section">
        <h4>OCR 识别文本</h4>
        <div class="result-card">
          <p>{{ result.ocrText }}</p>
        </div>
      </div>

      <!-- 工具调用链路 -->
      <div v-if="resultToolCalls.length" class="file-tool-panel">
        <div class="file-tool-panel__header">
          <span>Tool Execution Chain</span>
          <strong>{{ resultToolCalls.length }} 个工具已调用</strong>
        </div>
        <div class="file-tool-chain">
          <template v-for="(tool, index) in resultToolCalls" :key="tool.name + index">
            <div class="file-tool-node" :class="{ 'is-failure': tool.status === 'FAILURE' }">
              <span>{{ String(index + 1).padStart(2, '0') }}</span>
              <strong>{{ tool.label }}</strong>
              <code>{{ tool.name }}</code>
              <p>{{ tool.message }}</p>
              <em>{{ tool.cost }}ms</em>
            </div>
            <div v-if="index < resultToolCalls.length - 1" class="file-tool-arrow">→</div>
          </template>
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

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { MagicStick, UploadFilled } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { UploadInstance, UploadFile } from 'element-plus'
import request from '@/api'
import type { AiFileHistory, AiFileAnalysisResult } from '@/types/ai'

const uploadRef = ref<UploadInstance>()
const currentFile = ref<File | null>(null)
const analyzing = ref(false)
const result = ref<AiFileAnalysisResult | null>(null)
const errorMsg = ref('')
const activePipelineIndex = ref(0)
const historyVisible = ref(false)
const historyList = ref<AiFileHistory[]>([])
const historyPage = ref(1)
const historyPageSize = ref(10)
const historyTotal = ref(0)
const historyKeyword = ref('')
const historyStatus = ref('')
let pipelineTimer: number | null = null

const filePipelineSteps = [
  { key: 'intent', label: '识别文件意图', desc: '判断图片 / PDF 类型与可用解析策略' },
  { key: 'route', label: '规划 Agent 路由', desc: '选择文件理解智能体与摘要智能体' },
  { key: 'extract', label: '内容抽取', desc: '执行 OCR、PDF 文本抽取或视觉描述' },
  { key: 'summarize', label: '生成摘要', desc: '整合识别文本、描述与关键结论' },
  { key: 'render', label: '渲染结果', desc: '输出摘要卡片、OCR 文本与工具链路' }
]

const pipelineVisible = computed(() => analyzing.value || Boolean(result.value))

const pipelineProgress = computed(() => {
  if (result.value) return 100
  return Math.min(96, ((activePipelineIndex.value + 0.65) / filePipelineSteps.length) * 100)
})

const pipelineTitle = computed(() => {
  if (result.value) return '文件分析完成，已生成结构化结果'
  return filePipelineSteps[activePipelineIndex.value]?.label || 'AI 正在分析文件'
})

const fileProfile = computed(() => {
  if (!currentFile.value) return { typeLabel: '未选择文件', sizeLabel: '0 KB' }
  const size = currentFile.value.size / 1024 / 1024
  return {
    typeLabel: currentFile.value.type || '未知类型',
    sizeLabel: size >= 1 ? `${size.toFixed(2)} MB` : `${Math.max(1, Math.round(currentFile.value.size / 1024))} KB`
  }
})

const analysisCards = computed(() => {
  if (!result.value) return []
  return [
    { label: '文件类型', value: result.value.fileType || fileProfile.value.typeLabel },
    { label: 'OCR 字数', value: `${(result.value.ocrText || '').length} 字` },
    { label: '分析耗时', value: `${result.value.analysisTimeMs || 0}ms` }
  ]
})

const resultToolCalls = computed(() => {
  if (!result.value?.toolCalls?.length) return []
  return result.value.toolCalls.map(tool => ({
    name: tool.toolName,
    label: tool.displayName,
    message: tool.message,
    cost: tool.costMs,
    status: tool.status
  }))
})

function handleFileChange(file: UploadFile) {
  currentFile.value = file.raw ?? null
  result.value = null
  errorMsg.value = ''
  activePipelineIndex.value = 0
}

function handleRemove() {
  currentFile.value = null
  result.value = null
  errorMsg.value = ''
  activePipelineIndex.value = 0
  stopPipelineTimer()
}

function beforeUpload(file: File) {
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
  activePipelineIndex.value = 0
  startPipelineTimer()
  try {
    const formData = new FormData()
    formData.append('file', currentFile.value)
    const res = await request.post('/ai/file/analyze', formData)
    result.value = res.data
    activePipelineIndex.value = filePipelineSteps.length - 1
    fetchHistory()
  } catch (e) {
    const err = e as { response?: { data?: { message?: string; traceId?: string } }; message?: string; traceId?: string }
    const msg = err?.response?.data?.message || err?.message || '分析失败'
    const traceId = err?.response?.data?.traceId || err?.traceId
    errorMsg.value = traceId ? `${msg}（追踪ID：${traceId}）` : msg
  } finally {
    analyzing.value = false
    stopPipelineTimer()
  }
}

async function fetchHistory() {
  try {
    const res = await request.get('/ai/file-history/list', {
      params: {
        page: historyPage.value,
        size: historyPageSize.value,
        keyword: historyKeyword.value || undefined,
        status: historyStatus.value || undefined
      }
    })
    historyList.value = res.data?.rows || []
    historyTotal.value = res.data?.total || 0
  } catch (e) {
    historyList.value = []
    historyTotal.value = 0
  }
}

function openHistory() {
  historyVisible.value = true
  fetchHistory()
}

function searchHistory() {
  historyPage.value = 1
  fetchHistory()
}

function loadHistory(item: AiFileHistory) {
  if (item.status !== 'SUCCESS') {
    errorMsg.value = item.errorMessage || '该历史记录为失败状态，无分析结果可恢复'
    historyVisible.value = false
    return
  }
  result.value = {
    fileName: item.fileName,
    fileType: item.fileType,
    ocrText: item.ocrText,
    description: item.description,
    summary: item.summary,
    analysisTimeMs: item.durationMs
  }
  errorMsg.value = ''
  activePipelineIndex.value = filePipelineSteps.length - 1
  historyVisible.value = false
}

async function deleteHistory(id: number | string) {
  await request.delete(`/ai/file-history/${id}`)
  ElMessage.success('删除成功')
  fetchHistory()
}

async function clearHistory() {
  await ElMessageBox.confirm('确定要清空所有文件分析历史吗？', '清空历史', { type: 'warning' })
  await request.delete('/ai/file-history/clear')
  ElMessage.success('清空成功')
  fetchHistory()
}

function formatFileSize(size?: number) {
  if (!size) return '0 KB'
  const mb = size / 1024 / 1024
  if (mb >= 1) return `${mb.toFixed(2)} MB`
  return `${Math.max(1, Math.round(size / 1024))} KB`
}

function startPipelineTimer() {
  stopPipelineTimer()
  pipelineTimer = window.setInterval(() => {
    activePipelineIndex.value = Math.min(activePipelineIndex.value + 1, filePipelineSteps.length - 2)
  }, 650)
}

function stopPipelineTimer() {
  if (pipelineTimer) {
    clearInterval(pipelineTimer)
    pipelineTimer = null
  }
}

onMounted(() => fetchHistory())
onBeforeUnmount(() => stopPipelineTimer())
</script>

<style lang="scss" scoped>
.file-hero {
  position: relative;
  overflow: hidden;
  background:
    radial-gradient(circle at 100% 0%, rgba(22, 184, 166, 0.16), transparent 32%),
    linear-gradient(135deg, rgba(79, 126, 232, 0.12), rgba(255, 255, 255, 0.86));

  &__badges {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 12px;
  }
}

.file-history-entry {
  position: absolute;
  right: 18px;
  top: 18px;
  color: var(--el-color-primary);
  font-weight: 700;
}

.file-history-toolbar {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 92px auto;
  gap: 8px;
  margin-bottom: 14px;
}

.file-history-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
}

.file-history-item {
  position: relative;
  padding: 12px;
  border: 1px solid rgba(148, 163, 184, 0.18);
  border-radius: 14px;
  background: rgba(248, 250, 252, 0.86);
  cursor: pointer;
  transition: all 0.18s ease;

  &:hover {
    transform: translateY(-1px);
    border-color: rgba(79, 126, 232, 0.28);
    box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
  }

  &__main {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    padding-right: 36px;

    strong {
      min-width: 0;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      font-size: 14px;
    }
  }

  p {
    margin: 8px 0;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    color: var(--el-text-color-secondary);
    font-size: 12px;
    line-height: 1.55;
  }

  &__meta {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    color: var(--el-text-color-secondary);
    font-size: 12px;
  }

  .el-button {
    position: absolute;
    right: 8px;
    top: 6px;
  }
}

.file-history-empty {
  padding: 28px 0;
}

.file-workbench {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(300px, 0.75fr);
  gap: 16px;
  margin-bottom: 16px;
}

.upload-card,
.file-agent-card,
.file-pipeline-card,
.result-card {
  border: 1px solid rgba(148, 163, 184, 0.16);
}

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

.selected-file {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 16px;
  padding: 16px;
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(79, 126, 232, 0.08), rgba(22, 184, 166, 0.06));

  &__label {
    display: block;
    margin-bottom: 4px;
    color: var(--el-text-color-secondary);
    font-size: 12px;
  }

  strong {
    color: var(--el-text-color-primary);
    font-size: 15px;
  }

  p {
    margin: 5px 0 0;
    color: var(--el-text-color-secondary);
    font-size: 12px;
  }
}

.file-agent-card {
  padding: 20px;
  background:
    radial-gradient(circle at 100% 0%, rgba(125, 211, 252, 0.16), transparent 36%),
    linear-gradient(135deg, #0f172a, #1e293b);
  color: #e5edff;

  &__eyebrow {
    color: #2dd4bf;
    font-size: 12px;
    font-weight: 800;
    letter-spacing: 0.14em;
    text-transform: uppercase;
  }

  h3 {
    margin: 8px 0 10px;
    font-size: 20px;
  }

  p {
    margin: 0;
    color: rgba(229, 237, 255, 0.7);
    line-height: 1.65;
    font-size: 13px;
  }
}

.agent-route {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 18px;
  overflow-x: auto;

  &__node {
    flex: 0 0 auto;
    padding: 8px 10px;
    border: 1px solid rgba(125, 211, 252, 0.2);
    border-radius: 999px;
    background: rgba(255, 255, 255, 0.06);
    color: rgba(229, 237, 255, 0.82);
    font-size: 12px;

    &.is-active {
      color: #67e8f9;
      border-color: rgba(103, 232, 249, 0.36);
    }
  }

  &__arrow {
    color: rgba(125, 211, 252, 0.58);
    font-weight: 800;
  }
}

.file-pipeline-card {
  margin-bottom: 16px;
  padding: 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.82);

  &__header {
    display: flex;
    justify-content: space-between;
    gap: 16px;
    margin-bottom: 14px;

    span {
      color: #4f7ee8;
      font-size: 12px;
      font-weight: 800;
      letter-spacing: 0.14em;
      text-transform: uppercase;
    }

    h3 {
      margin: 5px 0 0;
      font-size: 18px;
    }

    strong {
      color: #4f7ee8;
      font-family: 'JetBrains Mono', monospace;
      font-size: 22px;
    }
  }
}

.file-pipeline-steps {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
  margin-top: 16px;
}

.file-pipeline-step {
  display: flex;
  gap: 10px;
  padding: 12px;
  border-radius: 14px;
  background: var(--el-fill-color-lighter);
  border: 1px solid transparent;
  opacity: 0.72;

  &.is-active,
  &.is-done {
    opacity: 1;
    border-color: rgba(79, 126, 232, 0.2);
    background: rgba(79, 126, 232, 0.06);
  }

  &__dot {
    width: 24px;
    height: 24px;
    flex: 0 0 24px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    color: #fff;
    background: #4f7ee8;
    font-size: 12px;
    font-weight: 800;
  }

  strong {
    display: block;
    margin-bottom: 3px;
    font-size: 13px;
  }

  p {
    margin: 0;
    color: var(--el-text-color-secondary);
    font-size: 12px;
    line-height: 1.45;
  }
}

.result-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.file-insight-panel {
  position: relative;
  overflow: hidden;
  padding: 20px;
  border-radius: 18px;
  background:
    radial-gradient(circle at 100% 0%, rgba(45, 212, 191, 0.18), transparent 34%),
    linear-gradient(135deg, #111827, #1e293b);
  color: #e5edff;

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 16px;

    span {
      color: #7dd3fc;
      font-size: 12px;
      font-weight: 800;
      letter-spacing: 0.14em;
      text-transform: uppercase;
    }

    h3 {
      margin: 6px 0 12px;
      font-size: 20px;
    }
  }

  > p {
    margin: 0;
    color: rgba(229, 237, 255, 0.82);
    line-height: 1.75;
  }
}

.insight-pulse {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #2dd4bf;
  animation: pulse-ring 1.8s infinite;
}

.file-insight-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  margin-top: 16px;
}

.file-insight-card {
  padding: 12px;
  border: 1px solid rgba(125, 211, 252, 0.18);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.06);

  span {
    display: block;
    margin-bottom: 6px;
    color: rgba(229, 237, 255, 0.58);
    font-size: 12px;
  }

  strong {
    color: #7dd3fc;
    font-size: 15px;
    word-break: break-word;
  }
}

.file-tool-panel {
  margin-top: 20px;
  padding: 18px;
  border-radius: 18px;
  border: 1px solid rgba(79, 126, 232, 0.16);
  background: linear-gradient(135deg, rgba(248, 250, 252, 0.98), rgba(239, 246, 255, 0.8));

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 16px;
    margin-bottom: 16px;

    span {
      color: #4f7ee8;
      font-size: 12px;
      font-weight: 800;
      letter-spacing: 0.14em;
      text-transform: uppercase;
    }

    strong {
      color: var(--el-text-color-secondary);
      font-size: 13px;
    }
  }
}

.file-tool-chain {
  display: flex;
  align-items: stretch;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 8px;
}

.file-tool-node {
  min-width: 190px;
  flex: 0 0 190px;
  padding: 14px;
  border-radius: 16px;
  border: 1px solid rgba(22, 184, 166, 0.2);
  background: rgba(255, 255, 255, 0.84);

  &.is-failure {
    border-color: rgba(245, 108, 108, 0.3);
  }

  span {
    display: block;
    margin-bottom: 8px;
    color: #4f7ee8;
    font-size: 12px;
    font-weight: 800;
    font-family: 'JetBrains Mono', monospace;
  }

  strong {
    display: block;
    margin-bottom: 6px;
    font-size: 14px;
  }

  code {
    display: inline-block;
    max-width: 100%;
    padding: 2px 7px;
    border-radius: 999px;
    color: #4f7ee8;
    background: rgba(79, 126, 232, 0.09);
    font-size: 12px;
    font-family: 'JetBrains Mono', monospace;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  p {
    margin: 8px 0;
    color: var(--el-text-color-secondary);
    font-size: 12px;
    line-height: 1.5;
  }

  em {
    display: block;
    text-align: right;
    color: var(--el-text-color-secondary);
    font-style: normal;
    font-size: 12px;
    font-family: 'JetBrains Mono', monospace;
  }
}

.file-tool-arrow {
  display: inline-flex;
  align-items: center;
  color: #4f7ee8;
  font-size: 20px;
  font-weight: 800;
  opacity: 0.72;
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

@keyframes pulse-ring {
  0% { box-shadow: 0 0 0 0 rgba(45, 212, 191, 0.55); }
  70% { box-shadow: 0 0 0 12px rgba(45, 212, 191, 0); }
  100% { box-shadow: 0 0 0 0 rgba(45, 212, 191, 0); }
}

@media (max-width: 1100px) {
  .file-workbench,
  .file-pipeline-steps {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .selected-file,
  .file-pipeline-card__header,
  .file-tool-panel__header {
    align-items: flex-start;
    flex-direction: column;
  }

  .file-insight-grid {
    grid-template-columns: 1fr;
  }
}
</style>
