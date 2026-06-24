// 防抖 composable — 延迟执行回调，适用于搜索输入
import { ref, watch, onUnmounted, type Ref } from 'vue'

export function useDebounce<T>(valueRef: Ref<T>, delay = 300) {
  const debouncedValue = ref(valueRef.value)
  let timer: ReturnType<typeof setTimeout> | null = null

  watch(valueRef, (val) => {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      debouncedValue.value = val
    }, delay)
  })

  onUnmounted(() => {
    if (timer) clearTimeout(timer)
  })

  return debouncedValue
}
