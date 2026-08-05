import { ElMessageBox, ElMessage } from 'element-plus'

/**
 * 统一封装删除确认弹窗
 * @param message 确认提示文本
 * @param apiCall 删除 API 调用函数（需返回 Promise）
 * @param onSuccess 删除成功后的回调（如刷新列表）
 */
export async function confirmDelete(
  message: string,
  apiCall: () => Promise<unknown>,
  onSuccess?: () => void
): Promise<void> {
  try {
    await ElMessageBox.confirm(message, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await apiCall()
    ElMessage.success('删除成功')
    onSuccess?.()
  } catch (error: unknown) {
    if (error !== 'cancel') {
      const message = error instanceof Error ? error.message : '删除失败'
      ElMessage.error(message)
    }
  }
}
