// 防抖 composable — 延迟执行回调，适用于搜索输入
import { ref, watch } from 'vue'

export function useDebounce(valueRef, delay = 300) {
  const debouncedValue = ref(valueRef.value)
  let timer = null

  watch(valueRef, (val) => {
    clearTimeout(timer)
    timer = setTimeout(() => {
      debouncedValue.value = val
    }, delay)
  })

  return debouncedValue
}
