<script setup lang="ts">
/**
 * 大头贴照片条：从照片墙里挑 4 张拼成一条，像商场里拍的那种连拍贴。
 * 每天按日期换一组，同一天刷新不变。点照片去照片墙。
 */
import { computed } from 'vue'
import type { Photo } from '@/api/types'
import { localDayNumber, mix32 } from '@/utils/random'

const props = defineProps<{ photos: Photo[] }>()

const day = localDayNumber()
const picks = computed(() =>
  [...props.photos.filter((p) => p.url)]
    .sort((a, b) => mix32(day, a.id ?? 0) - mix32(day, b.id ?? 0))
    .slice(0, 4),
)
const now = new Date()
const dateText = `${now.getFullYear()}.${String(now.getMonth() + 1).padStart(2, '0')}.${String(now.getDate()).padStart(2, '0')}`
</script>

<template>
  <RouterLink v-if="picks.length >= 4" to="/gallery" class="group block" aria-label="去照片墙看更多照片">
    <div class="booth relative mx-auto bg-[var(--color-photo-frame)] p-3 shadow-[var(--shadow-card)] transition-transform duration-300 group-hover:-translate-y-1 group-hover:rotate-0" style="transform: rotate(1.6deg)">
      <div class="grid grid-cols-2 gap-2 sm:grid-cols-4">
        <div v-for="p in picks" :key="p.id" class="film aspect-square overflow-hidden rounded-[2px] bg-[var(--color-paper-deep)]">
          <img :src="p.url" :alt="p.title" class="h-full w-full object-cover" loading="lazy" decoding="async">
        </div>
      </div>
      <div class="mt-2.5 flex items-center justify-between px-1" style="color: var(--color-photo-ink)">
        <span class="latin text-[18px] leading-none">photo booth · meow ×4</span>
        <span class="cute text-[12px] opacity-60">{{ dateText }}</span>
      </div>
    </div>
    <p class="cute mt-3 text-center text-[13px] text-ink-faint">每天换一组 · 点一下去照片墙</p>
  </RouterLink>
</template>
