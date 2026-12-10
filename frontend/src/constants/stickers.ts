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
export function stickerFor(seed: number, salt = 0): { src: string; rotate: number } {
  const h = mix32(seed, salt)
  const file = STICKER_FILES[h % STICKER_FILES.length]
  const rotate = ((h >>> 8) % 25) - 12
  return { src: `/stickers/${file}.png`, rotate }
}
