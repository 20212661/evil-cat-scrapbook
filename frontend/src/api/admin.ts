import { api } from './client'
import type {
  AdminStats, CatProfile, CatVideo, DiaryEntry, GuestbookMessage, MemoryItem, PageResult, Photo, Sticker, UploadedFile,
} from './types'

export const adminApi = {
  auth: {
    login: (password: string) => api.post<{ token: string; expiresAt: string }>('/api/admin/auth/login', { password }),
    logout: () => api.post<void>('/api/admin/auth/logout'),
    me: () => api.get<{ role: string }>('/api/admin/auth/me'),
  },

  stats: () => api.get<AdminStats>('/api/admin/stats'),

  upload: (file: File, onProgress?: (percent: number) => void) => {
    const form = new FormData()
    form.append('file', file)
    return api.raw
      .post<{ code: number; message: string; data: UploadedFile }>('/api/admin/upload', form, {
        // 视频可能要传好几分钟，上传不设超时
        timeout: 0,
        onUploadProgress: (e) => onProgress?.(e.total ? Math.round((e.loaded / e.total) * 100) : 0),
      })
      .then((r) => {
        if (r.data.code !== 0) throw new Error(r.data.message)
        return r.data.data
      })
  },

  diary: {
    page: (params: { page?: number; size?: number; keyword?: string; published?: boolean | null }) =>
      api.get<PageResult<DiaryEntry>>('/api/admin/diary', params),
    get: (id: number | string) => api.get<DiaryEntry>(`/api/admin/diary/${id}`),
    create: (data: Partial<DiaryEntry>) => api.post<DiaryEntry>('/api/admin/diary', data),
    update: (id: number, data: Partial<DiaryEntry>) => api.put<DiaryEntry>(`/api/admin/diary/${id}`, data),
    remove: (id: number) => api.delete<void>(`/api/admin/diary/${id}`),
    publish: (id: number, value: boolean) =>
      api.patch<DiaryEntry>(`/api/admin/diary/${id}/publish?value=${value}`),
    saveLayout: (id: number, layoutJson: string, preview: string | null) =>
      api.put<DiaryEntry>(`/api/admin/diary/${id}/layout`, { layoutJson, preview }),
  },

  photos: {
    list: () => api.get<Photo[]>('/api/admin/photos'),
    create: (data: Partial<Photo>) => api.post<Photo>('/api/admin/photos', data),
    update: (id: number, data: Partial<Photo>) => api.put<Photo>(`/api/admin/photos/${id}`, data),
    remove: (id: number) => api.delete<void>(`/api/admin/photos/${id}`),
    reorder: (items: { id: number; sortOrder: number }[]) => api.put<void>('/api/admin/photos/sort', items),
  },

  videos: {
    list: () => api.get<CatVideo[]>('/api/admin/videos'),
    create: (data: Partial<CatVideo>) => api.post<CatVideo>('/api/admin/videos', data),
    update: (id: number, data: Partial<CatVideo>) => api.put<CatVideo>(`/api/admin/videos/${id}`, data),
    remove: (id: number) => api.delete<void>(`/api/admin/videos/${id}`),
    reorder: (items: { id: number; sortOrder: number }[]) => api.put<void>('/api/admin/videos/sort', items),
  },

  memories: {
    list: () => api.get<MemoryItem[]>('/api/admin/memories'),
    create: (data: Partial<MemoryItem>) => api.post<MemoryItem>('/api/admin/memories', data),
    update: (id: number, data: Partial<MemoryItem>) => api.put<MemoryItem>(`/api/admin/memories/${id}`, data),
    remove: (id: number) => api.delete<void>(`/api/admin/memories/${id}`),
  },

  stickers: {
    list: () => api.get<Sticker[]>('/api/admin/stickers'),
    create: (data: Partial<Sticker>) => api.post<Sticker>('/api/admin/stickers', data),
    update: (id: number, data: Partial<Sticker>) => api.put<Sticker>(`/api/admin/stickers/${id}`, data),
    remove: (id: number) => api.delete<void>(`/api/admin/stickers/${id}`),
  },

  guestbook: {
    page: (params: { page?: number; size?: number; approved?: boolean | null }) =>
      api.get<PageResult<GuestbookMessage>>('/api/admin/guestbook', params),
    pendingCount: () => api.get<{ pending: number }>('/api/admin/guestbook/pending-count'),
    update: (id: number, data: Partial<GuestbookMessage>) =>
      api.put<GuestbookMessage>(`/api/admin/guestbook/${id}`, data),
    remove: (id: number) => api.delete<void>(`/api/admin/guestbook/${id}`),
  },

  profile: {
    get: () => api.get<CatProfile>('/api/admin/profile'),
    save: (data: CatProfile) => api.put<CatProfile>('/api/admin/profile', data),
  },
}
