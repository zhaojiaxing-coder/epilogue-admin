/**
 * 状态/类型字典常量映射
 * 与后端枚举/字典保持一致，避免各页面硬编码
 */

/** 用户状态映射 */
export const USER_STATUS_MAP: Record<string, { label: string; type: 'success' | 'danger' | 'info' | 'warning' }> = {
  '0': { label: '正常', type: 'success' },
  '1': { label: '停用', type: 'danger' }
}

/** 操作日志业务类型映射 */
export const BUSINESS_TYPE_MAP: Record<string, string> = {
  LOGIN: '登录',
  LOGOUT: '登出',
  QUERY: '查询',
  CREATE: '新增',
  UPDATE: '修改',
  DELETE: '删除',
  UPLOAD: '上传',
  CLEAN: '清空',
  OTHER: '其他'
}

/** 操作日志业务类型标签颜色 */
export function businessTypeTag(type: string): 'primary' | 'success' | 'warning' | 'danger' | 'info' {
  switch (type) {
    case 'CREATE': return 'success'
    case 'UPDATE': return 'primary'
    case 'DELETE': return 'danger'
    case 'LOGIN':
    case 'LOGOUT': return 'info'
    case 'UPLOAD': return 'warning'
    default: return 'info'
  }
}

/** 文件类型标签映射 */
export const FILE_TYPE_MAP: Record<string, { label: string; type: 'primary' | 'success' | 'warning' | 'danger' | 'info' }> = {
  image: { label: '图片', type: 'success' },
  document: { label: '文档', type: 'primary' },
  video: { label: '视频', type: 'warning' },
  audio: { label: '音频', type: 'info' },
  other: { label: '其他', type: 'info' }
}

/** 缓存级别映射 */
export const CACHE_LEVEL_MAP: Record<string, { label: string; type: 'success' | 'warning' | 'info' }> = {
  L1: { label: 'L1 本地缓存', type: 'success' },
  L2: { label: 'L2 分布式缓存', type: 'warning' },
  NONE: { label: '无缓存', type: 'info' }
}
