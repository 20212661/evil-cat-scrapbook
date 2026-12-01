<script setup lang="ts">
/**
 * 猫咪影院的放映弹窗：一台长着猫耳朵的小电视。
 * 上传的视频用原生 <video> 播放；B 站视频嵌入官方外链播放器。支持键盘 ← → 切换、Esc 关闭。
 */
import { computed, onBeforeUnmount, onMounted, watch } from 'vue'
import type { CatVideo } from '@/api/types'
import PawStamp from '@/components/deco/PawStamp.vue'
import { formatFullDate, paragraphs } from '@/utils/format'
import { bilibiliEmbedUrl, bilibiliPageUrl, formatDuration } from '@/utils/video'

const props = defineProps<{ video: CatVideo | null; hasPrev: boolean; hasNext: boolean }>()
const emit = defineEmits<{ (e: 'close'): void; (e: 'prev'): void; (e: 'next'): void }>()

const isBili = computed(() => props.video?.sourceType === 'bilibili')
const portrait = computed(() => !!props.video?.width && !!props.video?.height && props.video.height > props.video.width)

function onKey(e: KeyboardEvent) {
  if (!props.video) return
  // 正在拖进度条或者焦点在播放器里时，方向键留给播放器
  if ((e.target as HTMLElement | null)?.tagName === 'VIDEO' && e.key !== 'Escape') return
  if (e.key === 'Escape') emit('close')
  else if (e.key === 'ArrowLeft' && props.hasPrev) emit('prev')
  else if (e.key === 'ArrowRight' && props.hasNext) emit('next')
}
function lockScroll(locked: boolean) {
  document.body.style.overflow = locked ? 'hidden' : ''
}
onMounted(() => window.addEventListener('keydown', onKey))
onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKey)
  lockScroll(false)
})
watch(() => !!props.video, lockScroll)
</script>

<template>
  <Teleport to="body">
    <Transition name="fade">
      <div
        v-if="video"
        class="fixed inset-0 z-[90] flex items-center justify-center overflow-y-auto bg-[rgba(32,24,20,0.86)] p-3 sm:p-6"
        role="dialog"
        aria-modal="true"
        :aria-label="video.title"
        @click.self="emit('close')"
      >
        <!-- 毛玻璃要单独铺一层：加在弹窗自己身上时，手机端"固定在底部"的上/下一段按钮会改成贴着内容排，
             竖屏视频比屏幕高，按钮就一直压在字幕卡上。这一层不接鼠标事件，点背景照常关闭 -->
        <div class="pointer-events-none fixed inset-0 -z-10 backdrop-blur-sm" aria-hidden="true" />
        <button
          type="button"
          class="absolute right-4 top-4 z-[2] inline-flex h-11 w-11 items-center justify-center rounded-full bg-[rgba(255,253,248,0.9)] text-[#51423B] shadow-lg transition-transform hover:rotate-90 sm:right-6 sm:top-6"
          aria-label="关闭"
          @click="emit('close')"
        >
          <svg viewBox="0 0 20 20" class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><path d="M5 5 L15 15 M15 5 L5 15" /></svg>
        </button>
        <button
          v-if="hasPrev"
          type="button"
          class="fixed bottom-4 left-4 z-[2] inline-flex h-11 w-11 items-center sm:absolute sm:bottom-auto sm:left-6 sm:top-1/2 sm:-translate-y-1/2 justify-center rounded-full bg-[rgba(255,253,248,0.85)] text-[#51423B] shadow-lg transition-transform hover:-translate-x-0.5 sm:left-6"
          aria-label="上一段"
          @click="emit('prev')"
        >
          <svg viewBox="0 0 20 20" class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M12 4 L6 10 L12 16" /></svg>
        </button>
        <button
          v-if="hasNext"
          type="button"
          class="fixed bottom-4 right-4 z-[2] inline-flex h-11 w-11 items-center sm:absolute sm:bottom-auto sm:right-6 sm:top-1/2 sm:-translate-y-1/2 justify-center rounded-full bg-[rgba(255,253,248,0.85)] text-[#51423B] shadow-lg transition-transform hover:translate-x-0.5 sm:right-6"
          aria-label="下一段"
          @click="emit('next')"
        >
          <svg viewBox="0 0 20 20" class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M8 4 L14 10 L8 16" /></svg>
        </button>

        <figure class="relative my-auto w-full max-w-[min(94vw,940px)] pb-16 pt-[42px] sm:pb-0" :class="portrait ? '!max-w-[min(94vw,480px)]' : ''" @click.stop>
          <!-- 猫耳朵：底边压在电视机身后面 -->
          <svg viewBox="0 0 220 56" class="pointer-events-none absolute inset-x-0 top-0 mx-auto block h-[56px] w-[220px] sm:w-[260px]" preserveAspectRatio="none" aria-hidden="true">
            <path d="M6 56 L36 3 L74 56 Z M146 56 L184 3 L214 56 Z" fill="#51423B" stroke="#3B302A" stroke-width="3" stroke-linejoin="round" />
            <path d="M24 54 L37 22 L58 54 Z M162 54 L183 22 L196 54 Z" fill="#DBA3A0" />
          </svg>
          <!-- 电视机身 -->
          <div class="relative rounded-[26px] border-[5px] border-[#51423B] bg-[#51423B] p-2 shadow-[0_24px_60px_rgba(0,0,0,0.5)] sm:p-3">
            <div class="overflow-hidden rounded-[16px] bg-black">
              <iframe
                v-if="isBili"
                :key="`bili-${video.id}`"
                :src="bilibiliEmbedUrl(video)"
                class="block aspect-video w-full"
                :title="video.title"
                allow="autoplay; fullscreen; picture-in-picture"
                allowfullscreen
                sandbox="allow-scripts allow-same-origin allow-popups allow-presentation"
                referrerpolicy="strict-origin-when-cross-origin"
              />
              <video
                v-else
                :key="`v-${video.id}`"
                :src="video.videoUrl ?? undefined"
                :poster="video.coverUrl ?? undefined"
                class="mx-auto block max-h-[66vh] w-full bg-black object-contain"
                controls
                autoplay
                playsinline
                preload="metadata"
              />
            </div>
            <div class="flex items-center justify-between px-3 pb-0.5 pt-2 text-[#E8DCCB]">
              <span class="latin text-[16px] opacity-80">Cat TV · ch.{{ String(video.id).padStart(2, '0') }}</span>
              <span class="flex gap-1.5" aria-hidden="true"><i class="block h-2.5 w-2.5 rounded-full bg-[#DBA3A0]" /><i class="block h-2.5 w-2.5 rounded-full bg-[#A8B59A]" /><i class="block h-2.5 w-2.5 rounded-full bg-[#F4DEA6]" /></span>
            </div>
          </div>

          <!-- 字幕卡 -->
          <figcaption class="polaroid mx-auto mt-4 max-w-[640px] rounded-md px-5 py-4" style="transform: rotate(-0.6deg)">
            <div class="flex flex-wrap items-start justify-between gap-x-4 gap-y-2">
              <div class="min-w-0">
                <p class="hand text-[24px] leading-tight">{{ video.title }}</p>
                <p class="cute mt-1 text-[12px] opacity-65">
                  {{ formatFullDate(video.takenAt) || '某一天' }}<span v-if="video.tagName"> · #{{ video.tagName }}</span><span v-if="video.durationSec"> · {{ formatDuration(video.durationSec) }}</span>
                </p>
              </div>
              <PawStamp :count="video.likes" type="video" :id="video.id!" on-light />
            </div>
            <p v-for="(para, i) in paragraphs(video.description)" :key="i" class="cute mt-2 text-[15px] leading-relaxed opacity-85">{{ para }}</p>
            <a v-if="isBili" :href="bilibiliPageUrl(video)" target="_blank" rel="noopener" class="cute link-hand mt-3 inline-block text-[13px]">放不出来？去 B 站看 ↗</a>
          </figcaption>
        </figure>
      </div>
    </Transition>
  </Teleport>
</template>
