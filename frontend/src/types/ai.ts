// AI 功能相关类型定义 — NL2SQL 查询 & 文件分析
// 字段依据两个 AI 页面(AiQueryView / AiFileView)的模板绑定与脚本用法反推

// ==================== AI 智能查询（NL2SQL） ====================

/** 查询历史记录项 */
export interface AiQueryHistory {
  id: number | string
  queryText: string
  cacheLevel: string
  createTime: string
}

/** 意图识别结果 */
export interface AiIntent {
  intentLabel: string
  reason: string
  targetAgent: string
  confidence: number
}

/** Agent 编排计划 */
export interface AiAgentPlan {
  primaryAgentName?: string
  strategy?: string
  primaryAgent?: string
  collaborationAgents?: string[]
  toolChain?: string[]
}

/** 工具调用轨迹项（查询链路） */
export interface AiToolCall {
  toolName: string
  displayName: string
  message?: string
  status: string
  costMs?: number
}

/** 查询结果数据行（列名 → 值） */
export type AiQueryRow = Record<string, unknown>

/** AI 查询完整结果 */
export interface AiQueryResult {
  intent?: AiIntent
  cacheLevel?: string
  executionTimeMs?: number
  confidence?: number | null
  requiresClarification?: boolean
  clarificationQuestion?: string
  clarificationOptions?: string[]
  summary?: string
  insights?: string[]
  suggestions?: string[]
  chartType?: string
  columns?: string[]
  rows?: AiQueryRow[]
  agentPlan?: AiAgentPlan
  toolCalls?: AiToolCall[]
  generatedSql?: string
}

/** SSE 流事件负载 */
export interface AiQueryStreamData {
  stage?: string
  message?: string
  progress?: number
  result?: AiQueryResult
  payload?: {
    intent?: AiIntent
    [key: string]: unknown
  }
}

// ==================== AI 文件分析 ====================

/** 文件分析历史记录项 */
export interface AiFileHistory {
  id: number | string
  fileName?: string
  fileType?: string
  fileSize?: number
  status: string
  summary?: string
  description?: string
  errorMessage?: string
  ocrText?: string
  durationMs?: number
  createTime?: string
}

/** 文件分析工具调用项（后端原始结构） */
export interface AiFileToolCall {
  toolName: string
  displayName: string
  message?: string
  costMs?: number
  status: string
}

/** 文件分析结果 */
export interface AiFileAnalysisResult {
  fileName?: string
  fileType?: string
  fileSize?: number
  summary?: string
  description?: string
  ocrText?: string
  analysisTimeMs?: number
  toolCalls?: AiFileToolCall[]
}
