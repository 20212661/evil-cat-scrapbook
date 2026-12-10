<script setup lang="ts">
/** 影院里的一卷胶片：封面上下有胶片齿孔，中间一个猫爪播放键，右下角是时长。 */
import type { CatVideo } from '@/api/types'
import { formatFullDate } from '@/utils/format'
import { formatDuration } from '@/utils/video'
import PawStamp from '@/components/deco/PawStamp.vue'
import WashiTape from '@/components/deco/WashiTape.vue'

const props = withDefaults(defineProps<{ video: CatVideo; index?: number; compact?: boolean }>(), { index: 0, compact: false })
const emit = defineEmits<{ (e: 'play'): void }>()

const tones = ['rose', 'sage', 'sun', 'kraft'] as const
const tilts = [-1.8, 1.4, -1.1, 2]
void props
</script>

<template>
  <article class="relative">
    <WashiTape :tone="tones[index % 4]" class="absolute -top-3 left-1/2 z-[3] -translate-x-1/2" :width="88" :rotate="index % 2 ? 5 : -5" />
    <div class="polaroid polaroid-tilt polaroid-hover p-2.5 pb-3" :style="{ '--rot': `${tilts[index % 4]}deg` }">
      <button
        type="button"
        class="group/play relative block w-full overflow-hidden rounded-[3px] bg-[#2E2622] text-left"
        :aria-label="`播放：${video.title}`"
        @click="emit('play')"
      >
        <!-- 胶片齿孔 -->
        <span class="film-holes absolute inset-x-0 top-0 z-[2] h-3.5" aria-hidden="true" />
        <span class="film-holes absolute inset-x-0 bottom-0 z-[2] h-3.5" aria-hidden="true" />
        <div class="relative mx-0 my-3.5 aspect-video overflow-hidden bg-[var(--color-paper-deep)]">
          <div v-if="video.coverUrl" class="film h-full w-full">
            <img
              :src="video.coverUrl"
              :alt="video.title"
              class="h-full w-full object-cover transition-transform duration-500 group-hover/play:scale-105"
              loading="lazy"
              decoding="async"
            >
          </div>
          <div v-else class="flex h-full w-full items-center justify-center bg-[var(--color-kraft)]">
            <img src="/stickers/huh.png" alt="" class="h-3/4 opacity-80">
          </div>
          <!-- 播放键 -->
          <span class="absolute inset-0 flex items-center justify-center bg-[rgba(46,38,34,0.12)] transition-colors group-hover/play:bg-[rgba(46,38,34,0.28)]">
            <span class="play-btn flex h-14 w-14 items-center justify-center rounded-full border-[3px] border-[#51423B] bg-[#FFFDF8] shadow-[0_4px_14px_rgba(0,0,0,0.3)] transition-transform duration-300 group-hover/play:scale-110 group-hover/play:-rotate-6" :class="compact ? '!h-11 !w-11' : ''">
              <svg viewBox="0 0 24 24" class="ml-1 h-6 w-6" :class="compact ? '!h-5 !w-5' : ''"><path d="M7 4.5 L19 12 L7 19.5 Z" fill="#C48481" stroke="#51423B" stroke-width="2" stroke-linejoin="round" /></svg>
            </span>
          </span>
          <span v-if="video.sourceType === 'bilibili'" class="cute absolute left-2 top-2 rounded-full bg-[#FB7299] px-2 py-0.5 text-[11px] leading-4 text-white shadow">B站</span>
          <span v-if="video.durationSec" class="cute absolute bottom-2 right-2 rounded-full bg-[rgba(46,38,34,0.75)] px-2 py-0.5 text-[12px] leading-4 tabular-nums text-[#FFFDF8]">{{ formatDuration(video.durationSec) }}</span>
        </div>
      </button>
      <div class="px-1 pt-2.5">
        <h3 class="hand truncate leading-tight" :class="compact ? 'text-[20px]' : 'text-[23px]'">{{ video.title }}</h3>
        <div class="mt-1 flex items-center justify-between gap-2">
          <p class="cute truncate text-[12px] opacity-70">
            {{ formatFullDate(video.takenAt) || '某一天' }}<span v-if="video.tagName"> · #{{ video.tagName }}</span>
          </p>
          <PawStamp :count="video.likes" type="video" :id="video.id!" on-light />
        </div>
      </div>
    </div>
  </article>
</template>

<style scoped>
.film-holes {
  background-color: #2E2622;
  background-image: radial-gradient(ellipse 4px 3.2px at 50% 50%, #F6F0E4 92%, transparent 100%);
  background-size: 16px 100%;
  background-position: 6px 0;
}
</style>
