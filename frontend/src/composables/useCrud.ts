import { ref, shallowRef } from 'vue'
import request from '@/api'
import type { ApiResponse } from '@/api'
import { confirmDelete } from '@/utils/confirm'
import type { Ref } from 'vue'

export interface CrudState<T> {
  dialogVisible: Ref<boolean>
  dialogTitle: Ref<string>
  isEdit: Ref<boolean>
  form: Ref<Partial<T>>
  submitLoading: Ref<boolean>
  openCreate: (defaultForm?: Partial<T>) => void
  openEdit: (row: T, pickFields?: (keyof T)[]) => void
  closeDialog: () => void
  handleSubmit: (apiUrl: string, idField?: keyof T, onSuccess?: () => void) => Promise<void>
  handleDelete: (apiUrl: string, id: string | number, onSuccess?: () => void) => Promise<void>
}

/**
 * 通用 CRUD Composable
 * @param defaultForm 表单默认值
 */
export function useCrud<T extends Record<string, any>>(defaultForm: Partial<T> = {}): CrudState<T> {
  const dialogVisible = ref(false)
  const dialogTitle = ref('')
  const isEdit = ref(false)
  const form = shallowRef<Partial<T>>({ ...defaultForm })
  const submitLoading = ref(false)

  function openCreate(override?: Partial<T>) {
    isEdit.value = false
    dialogTitle.value = '新增'
    form.value = { ...defaultForm, ...override }
    dialogVisible.value = true
  }

  function openEdit(row: T, pickFields?: (keyof T)[]) {
    isEdit.value = true
    dialogTitle.value = '编辑'
    if (pickFields && pickFields.length > 0) {
      const picked: Partial<T> = {}
      pickFields.forEach((k) => {
        picked[k] = row[k]
      })
      form.value = { ...picked }
    } else {
      form.value = { ...row }
    }
    dialogVisible.value = true
  }

  function closeDialog() {
    dialogVisible.value = false
    form.value = { ...defaultForm }
  }

  async function handleSubmit(apiUrl: string, idField: keyof T = 'id' as keyof T, onSuccess?: () => void) {
    submitLoading.value = true
    try {
      if (isEdit.value && form.value[idField]) {
        await request.put<ApiResponse<any>>(`${apiUrl}/${form.value[idField]}`, form.value)
      } else {
        await request.post<ApiResponse<any>>(apiUrl, form.value)
      }
      closeDialog()
      onSuccess?.()
    } finally {
      submitLoading.value = false
    }
  }

  async function handleDelete(apiUrl: string, id: string | number, onSuccess?: () => void) {
    await confirmDelete('确定要删除该记录吗？', () => request.delete(`${apiUrl}/${id}`), onSuccess)
  }

  return {
    dialogVisible,
    dialogTitle,
    isEdit,
    form,
    submitLoading,
    openCreate,
    openEdit,
    closeDialog,
    handleSubmit,
    handleDelete
  }
}
