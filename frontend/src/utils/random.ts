/**
 * 把整数打散成一个"看起来随机"、但对同样的输入永远一样的 32 位无符号数（murmur3 的收尾混合）。
 * 用来按 id、按日期固定地挑东西：同一篇日记的贴纸、同一天的「今日本喵」，刷新也不会变。
 */
export function mix32(seed: number, salt = 0): number {
  let h = (Math.imul(seed | 0, 0x9e3779b1) + Math.imul(salt | 0, 0x85ebca6b)) >>> 0
  h = Math.imul(h ^ (h >>> 16), 0x85ebca6b) >>> 0
  h = Math.imul(h ^ (h >>> 13), 0xc2b2ae35) >>> 0
  return (h ^ (h >>> 16)) >>> 0
}

/** 本地日期的"第几天"（从 1970-01-01 算起），同一天里不管几点都一样 */
export function localDayNumber(d = new Date()): number {
  return Math.floor(Date.UTC(d.getFullYear(), d.getMonth(), d.getDate()) / 86400000)
}
