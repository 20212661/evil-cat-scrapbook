import type { Photo } from '@/api/types'

/** 首页拼贴里头像下面那行字 */
export const AVATAR_CAPTION = '这就是本喵！'

/**
 * 首页拼贴除了头像，再挑哪 3 张照片。首页拼贴、「今日本喵」、「随手拍」都按这个结果去重。
 * 跳过头像本身，也跳过和头像同名的照片（照片墙里常有一张也叫「这就是本喵！」，放一起像重复了）。
 */
export function pickCollagePhotos(avatar: string | null | undefined, photos: Photo[]): Photo[] {
  return photos.filter((p) => p.url && p.url !== avatar && p.title?.trim() !== AVATAR_CAPTION).slice(0, 3)
}
