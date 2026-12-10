<script setup lang="ts">
import { computed } from 'vue'
/** 日记卡片：一张贴着胶带的拍立得，下面写日期、标题、摘要和猫爪数。 */
import type { DiaryEntry } from '@/api/types'
import { diaryCover, excerpt, formatDateWithWeekday } from '@/utils/format'
import PawStamp from '@/components/deco/PawStamp.vue'
import WashiTape from '@/components/deco/WashiTape.vue'
import CornerSticker from '@/components/deco/CornerSticker.vue'
import { stickerFor, type StickerPick } from '@/constants/stickers'

/** sticker：列表页统一分配好的贴纸（null = 这张不贴）；不传时按 id 自己决定 */
const props = withDefaults(defineProps<{ entry: DiaryEntry; index?: number; sticker?: StickerPick | null }>(), { index: 0, sticker: undefined })
const ownSticker = computed<StickerPick | null>(() => {
  if (props.sticker !== undefined) return props.sticker
  const seed = props.entry.id ?? props.index
  return seed % 3 !== 1 ? stickerFor(seed) : null
})

const tones = ['rose', 'sage', 'kraft', 'sun'] as const
const tilts = [-3, 2.5, -2, 3.5, -2.5]

const cover = (e: DiaryEntry) => diaryCover(e)
</script>

<template>
  <article>
    <RouterLink :to="`/diary/${entry.id}`" class="group block">
      <div class="relative">
        <WashiTape
          :tone="tones[index % 4]"
          class="absolute -top-3 left-1/2 z-[2] -translate-x-1/2"
          :width="96"
          :rotate="index % 2 ? 4 : -4"
        />
        <div
          class="polaroid polaroid-tilt polaroid-hover relative block p-3 pb-4"
          :style="{ '--rot': `${tilts[index % 5]}deg` }"
        >
          <CornerSticker v-if="ownSticker" :pick="ownSticker" class="-right-5 -top-7 w-20 sm:w-24" />
          <div :class="{ film: !cover(entry).includes('/stickers/') }">
            <img
              :src="cover(entry)"
              :alt="entry.title"
              class="block aspect-[4/3] w-full bg-[var(--color-paper-deep)] object-cover"
              loading="lazy"
              decoding="async"
            >
          </div>
          <div class="px-1 pt-3">
            <div class="cute flex items-center justify-between text-[13px] opacity-80">
              <span>{{ formatDateWithWeekday(entry.diaryDate) }}</span>
              <span class="text-lg leading-none">{{ entry.mood }} {{ entry.weather }}</span>
            </div>
            <h3 class="hand mt-1 text-[26px] leading-tight transition-colors group-hover:text-rose-deep">{{ entry.title }}</h3>
            <p class="cute mt-1.5 line-clamp-2 text-[15px] leading-relaxed opacity-85">{{ excerpt(entry.content, 64) }}</p>
            <div class="mt-2 flex items-center justify-between">
              <span class="tag !border-transparent !bg-[var(--color-paper-deep)] !text-[#7B6A5F]">
                {{ entry.layoutJson ? '手账页' : '日记' }}
              </span>
              <PawStamp :count="entry.likes" type="diary" :id="entry.id!" on-light />
            </div>
          </div>
        </div>
      </div>
    </RouterLink>
  </article>
</template>
