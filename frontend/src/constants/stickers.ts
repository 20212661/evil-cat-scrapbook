import { mix32 } from '@/utils/random'

/** 内置的 12 张本喵表情包（frontend/public/stickers/），装饰用。和后端 BuiltinStickers 是同一批图。 */
export const STICKER_FILES = [
  'shine', 'heart', 'king', 'huh', 'sleep', 'thumbs-up',
  'laptop', 'bowtie', 'fish', 'bread', 'sad', 'box',
] as const

/**
 * 按一个固定的数字（比如日记 id）挑一张贴纸和一个歪斜角度。
 * 同一篇日记每次打开贴的都是同一张，不会刷新一下就换；salt 用来让同一页上不同位置挑到不同的图。
 */
export interface StickerPick { src: string; rotate: number }

export function stickerFor(seed: number, salt = 0, avoid: readonly string[] = []): StickerPick {
  const h = mix32(seed, salt)
  // 挑中的图要是在 avoid 里（比如紧挨着的上一张已经用了），就往后顺延一张
  let i = h % STICKER_FILES.length
  for (let step = 0; step < STICKER_FILES.length && avoid.includes(`/stickers/${STICKER_FILES[i]}.png`); step++) {
    i = (i + 1) % STICKER_FILES.length
  }
  const rotate = ((h >>> 8) % 25) - 12
  return { src: `/stickers/${STICKER_FILES[i]}.png`, rotate }
}

/**
 * 给一列卡片按顺序分配贴纸：每一项传它的 seed（通常是 id），不贴的传 null。
 * 保证相邻贴出来的两张不是同一张；before 里的图也会避开（比如列表上方已经贴过的那张）。
 */
export function assignStickers(seeds: (number | null)[], salt = 0, before: readonly string[] = []): (StickerPick | null)[] {
  let recent = [...before]
  return seeds.map((seed) => {
    if (seed == null) return null
    const pick = stickerFor(seed, salt, recent)
    recent = [pick.src]
    return pick
  })
}
