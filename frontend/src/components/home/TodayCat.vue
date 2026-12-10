<script setup lang="ts">
/**
 * 「今日本喵」：每天从照片墙里挑一张照片展示。按本地日期固定挑，同一天怎么刷新都是这一张，第二天自动换。
 */
import { computed } from 'vue'
import type { Photo } from '@/api/types'
import { localDayNumber, mix32 } from '@/utils/random'
import PolaroidCard from '@/components/photo/PolaroidCard.vue'
import WashiTape from '@/components/deco/WashiTape.vue'
import CornerSticker from '@/components/deco/CornerSticker.vue'
import type { StickerPick } from '@/constants/stickers'

/** exclude：首页拼贴里已经出现的照片地址，今日本喵尽量不和它们重复 */
const props = withDefaults(defineProps<{ photos: Photo[]; exclude?: string[]; sticker?: StickerPick | null }>(), { exclude: () => [], sticker: null })

const day = localDayNumber()
const photo = computed(() => {
  const all = props.photos.filter((p) => p.url)
  const fresh = all.filter((p) => !props.exclude.includes(p.url))
  const list = fresh.length ? fresh : all
  return list.length ? list[mix32(day, 2026) % list.length] : null
})

const now = new Date()
const WEEK = ['日', '一', '二', '三', '四', '五', '六']
const dateText = `${now.getMonth() + 1} 月 ${now.getDate()} 日 · 星期${WEEK[now.getDay()]}`
const ratio = computed(() => (photo.value?.width && photo.value?.height ? `${photo.value.width} / ${photo.value.height}` : '4 / 3'))
</script>

<template>
  <section v-if="photo" class="paper paper-lined relative rounded-md px-5 pb-8 pt-9 shadow-[var(--shadow-card)] sm:px-10" style="transform: rotate(-0.4deg)">
    <WashiTape tone="rose" class="absolute -top-3 left-10" :width="104" :rotate="-6" />
    <WashiTape tone="sage" class="absolute -top-3 right-12 hidden sm:inline-block" :width="80" :rotate="5" />
    <CornerSticker :seed="day" :salt="5" :pick="sticker" class="-right-4 -bottom-8 w-20 sm:-right-7 sm:w-28" />

    <div class="grid items-center gap-8 sm:grid-cols-[minmax(0,300px)_1fr] sm:gap-12">
      <div class="mx-auto w-full max-w-[300px]">
        <PolaroidCard :src="photo.url" :caption="photo.title" :back-note="photo.backNote" :rotation="-3" :ratio="ratio" class="!block" />
      </div>
      <div>
        <span class="stamp !text-[22px]">今日本喵</span>
        <p class="cute mt-3 text-[14px] text-ink-soft">{{ dateText }}</p>
        <h2 class="hand mt-2 text-[34px] leading-tight text-ink sm:text-[40px]">{{ photo.title }}</h2>
        <p v-if="photo.backNote" class="hand mt-2 text-[20px] leading-relaxed text-ink-soft">“{{ photo.backNote }}”</p>
        <p class="cute mt-4 text-[13px] text-ink-faint">每天换一张，明天再来看看本喵翻出了哪张。</p>
        <RouterLink to="/gallery" class="cute link-hand mt-3 inline-block text-[15px]">去照片墙看更多 →</RouterLink>
      </div>
    </div>
  </section>
</template>
