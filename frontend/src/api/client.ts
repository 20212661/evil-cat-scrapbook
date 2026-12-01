import axios, { type AxiosRequestConfig } from 'axios'
import type { Result } from './types'
import { clearAdminToken, getAdminToken } from '@/composables/useAdminAuth'

export class ApiError extends Error {
  code: number
  constructor(message: string, code = 0) {
    super(message)
    this.name = 'ApiError'
    this.code = code
  }
}

const http = axios.create({ baseURL: '/', timeout: 60000 })

http.interceptors.request.use((config) => {
  const token = getAdminToken()
  if (token && config.url?.startsWith('/api/admin')) {
    config.headers.set('X-Admin-Token', token)
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data as Result<unknown>
    if (body && typeof body === 'object' && typeof body.code === 'number' && body.code !== 0) {
      return Promise.reject(new ApiError(body.message || '出错了', body.code))
    }
    return response
  },
  (error) => {
    const status: number | undefined = error.response?.status
    const isAdminApi = error.config?.url?.startsWith('/api/admin')
    if (status === 401 && isAdminApi) {
      clearAdminToken()
      if (!window.location.pathname.startsWith('/admin/login')) {
        window.location.href = '/admin/login'
      }
    }
    const message = error.response?.data?.message || (error.code === 'ECONNABORTED' ? '请求超时了' : '网络好像开小差了')
    return Promise.reject(new ApiError(message, status ?? 0))
  },
)

async function request<T>(config: AxiosRequestConfig): Promise<T> {
  const res = await http.request<Result<T>>(config)
  return res.data.data
}

export const api = {
  get: <T>(url: string, params?: Record<string, unknown>) => request<T>({ url, method: 'GET', params }),
  post: <T>(url: string, data?: unknown, config?: AxiosRequestConfig) =>
    request<T>({ url, method: 'POST', data, ...config }),
  put: <T>(url: string, data?: unknown) => request<T>({ url, method: 'PUT', data }),
  patch: <T>(url: string, data?: unknown) => request<T>({ url, method: 'PATCH', data }),
  delete: <T>(url: string) => request<T>({ url, method: 'DELETE' }),
  /** 原始 axios 实例，给需要监听上传进度的场景用 */
  raw: http,
}
