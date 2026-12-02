<script setup lang="ts">
import { publicApi } from '@/api/public'
import type { Sticker } from '@/api/types'
import { useAsync } from '@/composables/useAsync'
import PageHeading from '@/components/PageHeading.vue'
import LoadingCat from '@/components/deco/LoadingCat.vue'
import EmptyDoodle from '@/components/deco/EmptyDoodle.vue'

const { data: stickers, loading, error } = useAsync(() => publicApi.stickers())

/** 下载时的文件名跟着图片真实的后缀走（贴纸可能是 PNG，也可能是 SVG） */
function downloadName(s: Sticker) {
  const ext = s.imageUrl.split('.').pop()?.toLowerCase() || 'png'
  return `${s.name}.${ext}`
}

function download(s: Sticker) {
  // 下载走浏览器的 <a download>，这里只记一次次数
  publicApi.downloadSticker(s.id!).catch(() => { /* ignore */ })
}
</script>

<template>
  <div>
    <PageHeading
      title="猫咪表情包"
      latin="Stickers"
      desc="主人在电脑上粗糙涂鸦出来的本喵。点「下载」就能存下来用；它们也是全站到处乱贴的装饰。"
    />

    <EmptyDoodle v-if="error" message="贴纸被本喵玩丢了。" variant="box" />
    <LoadingCat v-else-if="loading && !stickers" text="正在找贴纸…" />
    <EmptyDoodle v-else-if="!loading && !stickers?.length" message="还没有贴纸。去后台上传第一张吧。" variant="sit" />

    <div v-else-if="stickers" class="paper-grid paper relative -rotate-[0.4deg] rounded-md p-5 shadow-[var(--shadow-card)] sm:p-8">
      <WashiTape tone="rose" class="absolute -top-3 left-12" :width="110" :rotate="-6" />
      <WashiTape tone="sage" class="absolute -top-3 right-10" :width="90" :rotate="5" />
      <p class="latin absolute right-6 top-4 text-lg text-ink-faint">sticker sheet · {{ stickers.length }} pcs</p>

      <div class="grid grid-cols-2 gap-x-5 gap-y-8 sm:grid-cols-3 lg:grid-cols-5">
        <div v-for="s in stickers" :key="s.id" class="group relative flex flex-col items-center pt-2">
          <img
            :src="s.imageUrl"
            :alt="s.name"
            class="aspect-square w-full max-w-[150px] object-contain drop-shadow-[1px_2px_0_rgba(81,66,59,0.12)] transition-transform duration-300 group-hover:-rotate-6 group-hover:scale-110"
            loading="lazy"
          >
          <p class="hand mt-2 text-[20px] leading-tight text-ink">{{ s.name }}</p>
          <p class="cute mt-0.5 text-[12px] text-ink-faint">#{{ s.mood || '日常' }} · 被拿走 {{ s.downloads }} 次</p>
          <a
            class="btn-hand mt-3 !px-4 !py-1.5 !text-[13px]"
            :href="s.imageUrl"
            :download="downloadName(s)"
            @click="download(s)"
          >
            <svg viewBox="0 0 20 20" class="h-4 w-4" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M10 3 V12 M6 9 L10 13 L14 9 M3 16 H17" />
            </svg>
            下载
          </a>
        </div>
      </div>
    </div>
  </div>
</template>
