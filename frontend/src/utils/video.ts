import type { CatVideo } from '@/api/types'

/** 单个视频文件的上传上限，和后端 app.upload.max-size 保持一致 */
export const MAX_VIDEO_MB = 100

/** 95 → "1:35"，3725 → "1:02:05" */
export function formatDuration(sec: number | null | undefined): string {
  if (sec == null || !Number.isFinite(sec) || sec <= 0) return ''
  const s = Math.round(sec)
  const h = Math.floor(s / 3600)
  const m = Math.floor((s % 3600) / 60)
  const r = String(s % 60).padStart(2, '0')
  return h ? `${h}:${String(m).padStart(2, '0')}:${r}` : `${m}:${r}`
}

/** 从整条 B 站链接或者单独的 BV 号里取出 BV 号和分 P；取不到返回 null */
export function parseBilibili(input: string): { bvid: string; page: number } | null {
  const m = input.match(/BV[0-9A-Za-z]{10}/)
  if (!m) return null
  const p = input.match(/[?&]p=(\d{1,3})/)
  return { bvid: m[0], page: p ? Math.max(1, Number(p[1])) : 1 }
}

/** B 站官方外链播放器地址 */
export function bilibiliEmbedUrl(v: Pick<CatVideo, 'bvid' | 'biliPage'>, autoplay = true): string {
  const q = new URLSearchParams({
    bvid: v.bvid ?? '',
    page: String(v.biliPage || 1),
    high_quality: '1',
    danmaku: '0',
    autoplay: autoplay ? '1' : '0',
  })
  return `https://player.bilibili.com/player.html?${q.toString()}`
}

export function bilibiliPageUrl(v: Pick<CatVideo, 'bvid' | 'biliPage'>): string {
  return `https://www.bilibili.com/video/${v.bvid}/${v.biliPage > 1 ? `?p=${v.biliPage}` : ''}`
}

/**
 * 在浏览器里读出视频的时长、尺寸，并截一帧当封面（JPEG）。
 * 浏览器不支持的编码（比如部分 iPhone 拍的 HEVC .mov）会读不出画面，这时 cover 为 null。
 */
export function probeVideo(file: File): Promise<{ duration: number | null; width: number | null; height: number | null; cover: Blob | null }> {
  return new Promise((resolve) => {
    const url = URL.createObjectURL(file)
    const video = document.createElement('video')
    video.preload = 'auto'
    video.muted = true
    video.playsInline = true
    video.src = url
    let settled = false
    const done = (cover: Blob | null) => {
      if (settled) return
      settled = true
      const duration = Number.isFinite(video.duration) ? video.duration : null
      resolve({ duration, width: video.videoWidth || null, height: video.videoHeight || null, cover })
      URL.revokeObjectURL(url)
      video.removeAttribute('src')
      video.load()
    }
    const timer = window.setTimeout(() => done(null), 15000)
    video.addEventListener('error', () => { clearTimeout(timer); done(null) })
    video.addEventListener('loadedmetadata', () => {
      // 跳到 1 秒处（太短的视频取中间），避开开头的黑屏
      const d = Number.isFinite(video.duration) ? video.duration : 0
      video.currentTime = d > 2 ? 1 : d / 2
    })
    video.addEventListener('seeked', () => {
      clearTimeout(timer)
      try {
        const w = video.videoWidth
        const h = video.videoHeight
        if (!w || !h) return done(null)
        const scale = Math.min(1, 960 / Math.max(w, h))
        const canvas = document.createElement('canvas')
        canvas.width = Math.round(w * scale)
        canvas.height = Math.round(h * scale)
        canvas.getContext('2d')!.drawImage(video, 0, 0, canvas.width, canvas.height)
        canvas.toBlob((b) => done(b), 'image/jpeg', 0.85)
      } catch {
        done(null)
      }
    }, { once: true })
  })
}
