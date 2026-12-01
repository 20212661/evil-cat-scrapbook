<script setup lang="ts">
/** 照片灯箱：全屏看大图，可左右翻，支持键盘 ← → Esc。 */
import { onBeforeUnmount, onMounted, watch } from 'vue'
import type { Photo } from '@/api/types'
import PawStamp from '@/components/deco/PawStamp.vue'
import { formatFullDate } from '@/utils/format'

const props = defineProps<{ photo: Photo | null; hasPrev: boolean; hasNext: boolean }>()
const emit = defineEmits<{ (e: 'close'): void; (e: 'prev'): void; (e: 'next'): void }>()

function onKey(e: KeyboardEvent) {
  if (!props.photo) return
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
watch(() => !!props.photo, lockScroll)
</script>

<template>
  <Teleport to="body">
    <Transition name="fade">
      <div
        v-if="photo"
        class="fixed inset-0 z-[90] flex items-center justify-center bg-[rgba(40,30,22,0.82)] p-3 backdrop-blur-sm sm:p-6"
        role="dialog"
        aria-modal="true"
        :aria-label="photo.title"
        @click.self="emit('close')"
      >
        <button
          type="button"
          class="absolute right-4 top-4 inline-flex h-11 w-11 items-center justify-center rounded-full bg-[rgba(255,253,248,0.9)] text-[#51423B] shadow-lg transition-transform hover:rotate-90 sm:right-6 sm:top-6"
          aria-label="关闭"
          @click="emit('close')"
        >
          <svg viewBox="0 0 20 20" class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><path d="M5 5 L15 15 M15 5 L5 15" /></svg>
        </button>
        <button
          v-if="hasPrev"
          type="button"
          class="absolute left-2 top-1/2 inline-flex h-11 w-11 -translate-y-1/2 items-center justify-center rounded-full bg-[rgba(255,253,248,0.85)] text-[#51423B] shadow-lg transition-transform hover:-translate-x-0.5 sm:left-6"
          aria-label="上一张"
          @click="emit('prev')"
        >
          <svg viewBox="0 0 20 20" class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M12 4 L6 10 L12 16" /></svg>
        </button>
        <button
          v-if="hasNext"
          type="button"
          class="absolute right-2 top-1/2 inline-flex h-11 w-11 -translate-y-1/2 items-center justify-center rounded-full bg-[rgba(255,253,248,0.85)] text-[#51423B] shadow-lg transition-transform hover:translate-x-0.5 sm:right-6"
          aria-label="下一张"
          @click="emit('next')"
        >
          <svg viewBox="0 0 20 20" class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M8 4 L14 10 L8 16" /></svg>
        </button>

        <figure class="polaroid max-h-[92vh] w-auto max-w-[min(94vw,920px)] overflow-auto p-3 pb-4 sm:p-4 sm:pb-5" @click.stop>
          <img :src="photo.url" :alt="photo.title" class="mx-auto max-h-[70vh] w-auto rounded-[2px] object-contain">
          <figcaption class="flex flex-wrap items-center justify-between gap-x-4 gap-y-2 px-1 pt-3">
            <div class="min-w-0">
              <p class="hand truncate text-[22px] leading-tight">{{ photo.title }}</p>
              <p class="cute mt-0.5 text-[12px] opacity-60">
                {{ formatFullDate(photo.takenAt) || '某一天' }}<span v-if="photo.tagName"> · #{{ photo.tagName }}</span>
              </p>
            </div>
            <PawStamp :count="photo.likes" type="photo" :id="photo.id!" />
          </figcaption>
          <p v-if="photo.backNote" class="hand mt-2 px-1 text-lg italic opacity-80">“{{ photo.backNote }}”</p>
        </figure>
      </div>
    </Transition>
  </Teleport>
</template>
