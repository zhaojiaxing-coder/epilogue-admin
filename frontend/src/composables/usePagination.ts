import { ref, shallowRef, reactive } from 'vue'
import request from '@/api'
import type { ApiResponse } from '@/api'
import type { Ref } from 'vue'

export interface PaginationState<T, Q extends Record<string, any>> {
  loading: Ref<boolean>
  rows: Ref<T[]>
  query: Q
  pagination: { page: number; size: number; total: number }
  fetchData: () => Promise<void>
  handleSearch: () => void
  handleReset: (defaultQuery?: Q) => void
  handleSizeChange: (size: number) => void
  handleCurrentChange: (page: number) => void
}

/**
 * 通用分页 Composable
 * @param apiUrl 列表接口地址
 * @param defaultQuery 默认查询参数
 * @param paramsBuilder 自定义请求参数构建（可选）
 */
export function usePagination<T, Q extends Record<string, any> = Record<string, any>>(
  apiUrl: string,
  defaultQuery: Q,
  paramsBuilder?: (query: Q, pagination: { page: number; size: number }) => Record<string, any>
): PaginationState<T, Q> {
  const loading = ref(false)
  const rows = shallowRef<T[]>([])
  const query = reactive<Q>({ ...defaultQuery })
  const pagination = reactive({ page: 1, size: 10, total: 0 })

  async function fetchData() {
    loading.value = true
    try {
      const params = paramsBuilder
        ? paramsBuilder(query as Q, { page: pagination.page, size: pagination.size })
        : { ...query, page: pagination.page, size: pagination.size }
      const res = await request.get<ApiResponse<{ total: number; rows: T[] }>>(apiUrl, { params })
      rows.value = res.data.data?.rows || []
      pagination.total = res.data.data?.total || 0
    } finally {
      loading.value = false
    }
  }

  function handleSearch() {
    pagination.page = 1
    fetchData()
  }

  function handleReset(newDefault?: Q) {
    Object.assign(query, newDefault ?? defaultQuery)
    handleSearch()
  }

  function handleSizeChange(size: number) {
    pagination.size = size
    pagination.page = 1
    fetchData()
  }

  function handleCurrentChange(page: number) {
    pagination.page = page
    fetchData()
  }

  return {
    loading,
    rows,
    query: query as Q,
    pagination,
    fetchData,
    handleSearch,
    handleReset,
    handleSizeChange,
    handleCurrentChange
  }
}
