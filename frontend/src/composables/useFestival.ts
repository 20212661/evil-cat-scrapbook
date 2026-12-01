import { ref } from 'vue'
import { publicApi } from '@/api/public'

/**
 * 节日小装饰：根据今天的日期自动判断要不要给手账换上节日贴纸。
 * - birthday：本喵生日（取自"关于本喵"里的生日，只比月日）
 * - newyear：元旦（1 月 1–3 日）
 * - spring：春节（农历正月初一到初七，用浏览器自带的农历日历换算）
 * - christmas：圣诞（12 月 24–25 日）
 * 预览或测试时可以在网址后面加 ?festival=birthday（或 newyear / spring / christmas）强制打开。
 */
export type Festival = 'birthday' | 'newyear' | 'spring' | 'christmas'

const ALL: Festival[] = ['birthday', 'newyear', 'spring', 'christmas']

export const FESTIVAL_TEXT: Record<Festival, string> = {
  birthday: '本喵生日快乐',
  newyear: '新年快乐 喵',
  spring: '春节快乐 喵',
  christmas: '圣诞快乐 喵',
}

function lunarMonthDay(d: Date): { month: number; day: number } | null {
  try {
    const parts = new Intl.DateTimeFormat('zh-CN-u-ca-chinese', { month: 'numeric', day: 'numeric' }).formatToParts(d)
    const month = Number(parts.find((p) => p.type === 'month')?.value)
    const day = Number(parts.find((p) => p.type === 'day')?.value)
    return Number.isFinite(month) && Number.isFinite(day) ? { month, day } : null
  } catch {
    return null
  }
}

export function detectFestival(now: Date, birthday?: string | null): Festival | null {
  const md = (now.getMonth() + 1) * 100 + now.getDate()
  if (birthday) {
    const [, m, d] = birthday.split('-').map(Number)
    if (m && d && m * 100 + d === md) return 'birthday'
  }
  if (md >= 101 && md <= 103) return 'newyear'
  const lunar = lunarMonthDay(now)
  // 闰月的月份会被格式化成非数字，这里自然排除
  if (lunar && lunar.month === 1 && lunar.day <= 7) return 'spring'
  if (md === 1224 || md === 1225) return 'christmas'
  return null
}

// 进站时只算一次：网址参数优先，其次按日期（生日要等资料接口返回）
const forced = (() => {
  try {
    const f = new URLSearchParams(window.location.search).get('festival')
    return ALL.includes(f as Festival) ? (f as Festival) : null
  } catch {
    return null
  }
})()

const festival = ref<Festival | null>(forced ?? detectFestival(new Date()))
let started = false

export function useFestival() {
  if (!started && !forced) {
    started = true
    publicApi.profile()
      .then((p) => { festival.value = detectFestival(new Date(), p.birthday) })
      .catch(() => { /* 拿不到生日也不影响其他节日 */ })
  }
  return { festival }
}
