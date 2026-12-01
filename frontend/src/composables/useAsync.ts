import { onMounted, ref, shallowRef } from 'vue'

export interface AsyncState<T> {
  data: ReturnType<typeof shallowRef<T | null>>
  loading: ReturnType<typeof ref<boolean>>
  error: ReturnType<typeof ref<string | null>>
  reload: () => Promise<void>
}

/** 极简的请求状态封装：data / loading / error / reload。 */
export function useAsync<T>(fn: () => Promise<T>, options: { immediate?: boolean } = {}): AsyncState<T> {
  const data = shallowRef<T | null>(null)
  const loading = ref(false)
  const error = ref<string | null>(null)

  async function reload() {
    loading.value = true
    error.value = null
    try {
      data.value = await fn()
    } catch (e) {
      error.value = (e as Error).message || '加载失败'
    } finally {
      loading.value = false
    }
  }

  if (options.immediate !== false) onMounted(reload)

  return { data, loading, error, reload }
}
