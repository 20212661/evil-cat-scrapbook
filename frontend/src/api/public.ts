import { api } from './client'
import type { CatProfile, CatVideo, DiaryDetail, DiaryEntry, GuestbookMessage, HomeData, MemoryItem, PageResult, Photo, Sticker } from './types'

export const publicApi = {
  profile: () => api.get<CatProfile>('/api/profile'),
  home: () => api.get<HomeData>('/api/home'),

  diary: (params: { page?: number; size?: number; year?: number | null }) =>
    api.get<PageResult<DiaryEntry>>('/api/diary', params),
  diaryYears: () => api.get<number[]>('/api/diary/years'),
  diaryDetail: (id: number | string) => api.get<DiaryDetail>(`/api/diary/${id}`),
  likeDiary: (id: number) => api.post<number>(`/api/diary/${id}/like`),

  photos: () => api.get<Photo[]>('/api/photos'),
  likePhoto: (id: number) => api.post<number>(`/api/photos/${id}/like`),

  videos: () => api.get<CatVideo[]>('/api/videos'),
  likeVideo: (id: number) => api.post<number>(`/api/videos/${id}/like`),

  memories: () => api.get<MemoryItem[]>('/api/memories'),
  randomMemory: () => api.get<MemoryItem | null>('/api/memories/random'),

  stickers: () => api.get<Sticker[]>('/api/stickers'),
  downloadSticker: (id: number) => api.post<Sticker>(`/api/stickers/${id}/download`),

  guestbook: (params: { page?: number; size?: number }) =>
    api.get<PageResult<GuestbookMessage>>('/api/guestbook', params),
  submitGuestbook: (data: { nickname: string; content: string; letterStyle: string }) =>
    api.post<GuestbookMessage>('/api/guestbook', data),
}
