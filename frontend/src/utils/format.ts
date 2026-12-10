const WEEKDAYS = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']

/** 解析后端返回的 ISO 日期（yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss）为本地 Date */
export function parseDate(iso: string | null | undefined): Date | null {
  if (!iso) return null
  const d = iso.includes('T') || iso.includes(' ') ? new Date(iso.replace(' ', 'T')) : new Date(iso + 'T00:00:00')
  return isNaN(d.getTime()) ? null : d
}

const pad = (n: number) => String(n).padStart(2, '0')

/** 12.01 */
export function formatMonthDay(iso: string | null | undefined): string {
  const d = parseDate(iso)
  return d ? `${pad(d.getMonth() + 1)}.${pad(d.getDate())}` : ''
}

/** 12.01 · 星期二 */
export function formatDateWithWeekday(iso: string | null | undefined): string {
  const d = parseDate(iso)
  if (!d) return ''
  return `${pad(d.getMonth() + 1)}.${pad(d.getDate())} · ${WEEKDAYS[d.getDay()]}`
}

/** 2026.12.01 */
export function formatFullDate(iso: string | null | undefined): string {
  const d = parseDate(iso)
  return d ? `${d.getFullYear()}.${pad(d.getMonth() + 1)}.${pad(d.getDate())}` : ''
}

/** 2026.12.01 21:30 */
export function formatDateTime(iso: string | null | undefined): string {
  const d = parseDate(iso)
  return d ? `${formatFullDate(iso)} ${pad(d.getHours())}:${pad(d.getMinutes())}` : ''
}

/** 今天用 HH:mm，更早的用 YYYY.MM.DD */
export function formatRelativeTime(iso: string | null | undefined): string {
  const d = parseDate(iso)
  if (!d) return ''
  const now = new Date()
  const sameDay = d.toDateString() === now.toDateString()
  return sameDay ? `今天 ${pad(d.getHours())}:${pad(d.getMinutes())}` : formatFullDate(iso)
}

export function weekdayShort(iso: string | null | undefined): string {
  const d = parseDate(iso)
  return d ? WEEKDAYS[d.getDay()] : ''
}

/** 取文本摘要：按空白/换行切分，拼成一段并截断 */
export function excerpt(text: string | null | undefined, max = 80): string {
  const plain = (text ?? '').replace(/\s+/g, ' ').trim()
  return plain.length > max ? plain.slice(0, max) + '…' : plain
}

/** 把正文按空行拆成段落 */
export function paragraphs(text: string | null | undefined): string[] {
  return (text ?? '')
    .split(/\n\s*\n|\n/)
    .map((s) => s.trim())
    .filter(Boolean)
}

export function splitTags(text: string | null | undefined): string[] {
  return (text ?? '')
    .split(/[,，、]/)
    .map((s) => s.trim())
    .filter(Boolean)
}

/** 给 yyyy-MM-dd 格式用的"今天" */
/** 日记的封面图：手账预览图 > 附件里的图片 > 占位贴纸。附件是视频时不能当图片用（会裂图） */
export function diaryCover(e: { previewUrl?: string | null; mediaUrl?: string | null; mediaType?: string | null } | null | undefined): string {
  if (!e) return ''
  if (e.previewUrl) return e.previewUrl
  const isVideo = e.mediaType === 'video' || /\.(mp4|webm|mov)$/i.test(e.mediaUrl ?? '')
  return e.mediaUrl && !isVideo ? e.mediaUrl : '/stickers/box.png'
}

export function todayIso(): string {
  const d = new Date()
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}
