import { parseDate } from '@/utils/format'

/** 只看日期、不看时分秒的"今天" */
function today(): Date {
  const n = new Date()
  return new Date(n.getFullYear(), n.getMonth(), n.getDate())
}

/** 从 birthday 到今天：几岁几个月几天。生日在未来或格式不对返回 null */
export function ageParts(birthday: string | null | undefined): { years: number; months: number; days: number } | null {
  const b = parseDate(birthday)
  const t = today()
  if (!b || b > t) return null
  // 先算满了几个整月；生日是 31 号这种、目标月没有这一天时，落到那个月最后一天
  let total = (t.getFullYear() - b.getFullYear()) * 12 + (t.getMonth() - b.getMonth())
  if (t.getDate() < b.getDate()) total -= 1
  const anchor = addMonthsClamped(b, total)
  if (anchor > t) {
    total -= 1
  }
  const from = addMonthsClamped(b, total)
  const days = Math.round((t.getTime() - from.getTime()) / 86400000)
  return { years: Math.floor(total / 12), months: total % 12, days }
}

function addMonthsClamped(d: Date, months: number): Date {
  const y = d.getFullYear() + Math.floor((d.getMonth() + months) / 12)
  const m = (d.getMonth() + months) % 12
  const last = new Date(y, m + 1, 0).getDate()
  return new Date(y, m, Math.min(d.getDate(), last))
}

/** 从某天到今天一共第几天（当天算第 1 天）。日期不对或在未来返回 null */
export function dayCountSince(date: string | null | undefined): number | null {
  const d = parseDate(date)
  if (!d) return null
  const start = new Date(d.getFullYear(), d.getMonth(), d.getDate())
  const diff = Math.round((today().getTime() - start.getTime()) / 86400000)
  return diff < 0 ? null : diff + 1
}

/** 离下一个生日还有几天，今天就是生日返回 0 */
export function daysToNextBirthday(birthday: string | null | undefined): number | null {
  const b = parseDate(birthday)
  if (!b) return null
  const t = today()
  let next = new Date(t.getFullYear(), b.getMonth(), b.getDate())
  if (next < t) next = new Date(t.getFullYear() + 1, b.getMonth(), b.getDate())
  return Math.round((next.getTime() - t.getTime()) / 86400000)
}
