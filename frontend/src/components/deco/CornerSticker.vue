<script setup lang="ts">
/**
 * 贴在卡片角上的一张本喵表情包。纯装饰，不挡点击。位置和大小由外面传 class。
 * 一般按 seed 固定挑图和角度；列表页由外面用 assignStickers 统一分配好再传 pick 进来，保证相邻两张不撞款。
 */
import { computed } from 'vue'
import { stickerFor, type StickerPick } from '@/constants/stickers'

const props = withDefaults(defineProps<{ seed?: number; salt?: number; pick?: StickerPick | null }>(), { seed: 0, salt: 0, pick: null })
const pick = computed(() => props.pick ?? stickerFor(props.seed, props.salt))
</script>

<template>
  <img
    :src="pick.src"
    alt=""
    aria-hidden="true"
    loading="lazy"
    decoding="async"
    class="corner-sticker pointer-events-none absolute z-[4] h-auto select-none"
    :style="{ '--r': `${pick.rotate}deg` }"
  >
</template>

<style scoped>
.corner-sticker {
  transform: rotate(var(--r));
  filter: drop-shadow(1px 3px 2px rgba(60, 45, 30, 0.22));
  transition: transform 0.35s cubic-bezier(0.2, 0.8, 0.2, 1);
}
/* 鼠标停在卡片上时，贴纸跟着轻轻歪一下 */
:global(.polaroid-hover:hover) .corner-sticker,
:global(.group:hover) .corner-sticker {
  transform: rotate(calc(var(--r) * -1)) scale(1.06);
}
</style>
