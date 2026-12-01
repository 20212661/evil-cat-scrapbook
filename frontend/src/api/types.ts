// 与后端实体一一对应的类型定义

export interface Result<T> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
  pages: number
}

export type MediaType = 'none' | 'image' | 'video'

export interface CatProfile {
  id?: number
  name: string
  englishName: string
  avatarUrl: string
  profession: string
  hobbies: string
  lifeGoal: string
  catchphrase: string
  bio: string
  /** 逗号分隔 */
  personalityTags: string
  favoriteThings: string
  fearThings: string
  birthday: string
  updatedAt?: string
}

export interface DiaryEntry {
  id?: number
  diaryDate: string
  title: string
  content: string
  mood: string
  weather: string
  mediaType: MediaType
  mediaUrl: string | null
  previewUrl: string | null
  layoutJson: string | null
  likes: number
  published: boolean
  createdAt?: string
  updatedAt?: string
}

export interface DiaryDetail {
  entry: DiaryEntry
  prev: DiaryEntry | null
  next: DiaryEntry | null
}

export interface Photo {
  id?: number
  title: string
  backNote: string
  url: string
  takenAt: string | null
  tagName: string
  rotation: number
  width: number | null
  height: number | null
  likes: number
  sortOrder: number
}

export type VideoSource = 'upload' | 'bilibili'

/** 猫咪影院里的一段视频：上传的文件，或者 B 站视频（只存 BV 号） */
export interface CatVideo {
  id?: number
  title: string
  description: string
  sourceType: VideoSource
  videoUrl: string | null
  bvid: string | null
  biliPage: number
  coverUrl: string | null
  durationSec: number | null
  width: number | null
  height: number | null
  tagName: string
  takenAt: string | null
  likes: number
  sortOrder: number
  published: boolean
}

export type MilestoneType = 'first_meeting' | 'first_home' | 'birthday' | 'growth' | 'other'

export interface MemoryItem {
  id?: number
  title: string
  memoryDate: string | null
  description: string
  photoUrl: string
  milestoneType: MilestoneType | string
  sortOrder: number
}

export interface Sticker {
  id?: number
  name: string
  mood: string
  imageUrl: string
  downloads: number
  sortOrder: number
}

export type LetterStyle = 'letter' | 'postcard' | 'note'

export interface GuestbookMessage {
  id?: number
  nickname: string
  content: string
  letterStyle: LetterStyle | string
  approved: boolean
  reply: string | null
  createdAt?: string
}

export interface HomeData {
  profile: CatProfile
  recentDiaries: DiaryEntry[]
  photos: Photo[]
  videos: CatVideo[]
  stats: Record<string, number>
}

export interface AdminStats {
  publishedDiaries: number
  draftDiaries: number
  photos: number
  memories: number
  stickers: number
  videos: number
  pendingMessages: number
  totalLikes: number
}

export interface UploadedFile {
  url: string
  filename: string
  size: number
  contentType: string
}
