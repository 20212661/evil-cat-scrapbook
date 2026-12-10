<script setup lang="ts">
/**
 * 拍立得照片：悬停时轻轻抬起摆正；点击翻到背面看手写记录。
 * 外层负责倾斜与悬停，内层只负责 3D 翻转，避免两种 transform 互相覆盖。
 */
import { computed, ref } from 'vue'
import PawIcon from '@/components/deco/PawIcon.vue'
import WashiTape from '@/components/deco/WashiTape.vue'

const props = withDefaults(defineProps<{
  src: string
  alt?: string
  caption?: string
  backNote?: string | null
  rotation?: number
  ratio?: string
  zoomable?: boolean
  tape?: boolean
  tapeTone?: 'rose' | 'sage' | 'kraft' | 'sun'
  eager?: boolean
}>(), {
  alt: undefined,
  caption: '',
  backNote: '',
  rotation: -2,
  ratio: '4 / 3',
  zoomable: false,
  tape: false,
  tapeTone: 'rose',
  eager: false,
})

const emit = defineEmits<{ (e: 'zoom'): void }>()

const flipped = ref(false)
const canFlip = computed(() => !!props.backNote)

function onClick() {
  if (canFlip.value) flipped.value = !flipped.value
}
</script>

<template>
  <div
    class="flip-scene polaroid-tilt inline-block align-top"
    :class="{ 'polaroid-hover': true }"
    :style="{ '--rot': `${rotation}deg` }"
  >
    <div
      class="flip-inner polaroid p-3 pb-11 sm:p-3.5 sm:pb-12"
      :class="{ 'is-flipped': flipped, 'cursor-pointer': canFlip }"
      :role="canFlip ? 'button' : undefined"
      :tabindex="canFlip ? 0 : undefined"
      :aria-label="canFlip ? `${caption || alt || '照片'}，点击翻到背面` : alt || caption"
      @click="onClick"
      @keydown.enter.prevent="onClick"
      @keydown.space.prevent="onClick"
    >
      <WashiTape v-if="tape" class="absolute -top-4 left-1/2 z-[3] -translate-x-1/2" :tone="tapeTone" :width="96" :rotate="0" />

      <!-- 正面 -->
      <div class="flip-face relative">
        <div :class="{ film: !src.includes('/stickers/') }">
          <img
            :src="src"
            :alt="alt ?? caption ?? '猫咪照片'"
            class="block w-full bg-[var(--color-paper-deep)] object-cover"
            :style="{ aspectRatio: ratio }"
            :loading="eager ? 'eager' : 'lazy'"
            decoding="async"
          />
        </div>
        <button
          v-if="zoomable"
          type="button"
          class="cute absolute right-2 top-2 inline-flex h-8 w-8 items-center justify-center rounded-full bg-[rgba(81,66,59,0.55)] text-[#FFFDF8] opacity-0 transition-opacity hover:bg-[rgba(81,66,59,0.8)] group-hover:opacity-100 [.polaroid-hover:hover_&]:opacity-100"
          aria-label="放大看看"
          title="放大看看"
          @click.stop="emit('zoom')"
        >
          <svg viewBox="0 0 20 20" class="h-4 w-4" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M3 8 V3 H8 M12 3 H17 V8 M17 12 V17 H12 M8 17 H3 V12" />
          </svg>
        </button>
        <p v-if="caption" class="hand truncate px-1 pt-2.5 text-center text-[20px] leading-snug">{{ caption }}</p>
        <span
          v-if="canFlip"
          class="absolute left-2 top-2 inline-flex h-7 w-7 items-center justify-center rounded-full bg-[rgba(81,66,59,0.45)] text-[13px] text-[#FFFDF8] transition-colors hover:bg-[rgba(81,66,59,0.75)]"
          title="点击翻到背面"
          aria-hidden="true"
        >↻</span>
      </div>

      <!-- 背面：牛皮纸上的手写记录 -->
      <div v-if="canFlip" class="flip-back flip-face flex flex-col p-4 sm:p-5" style="background: var(--color-photo-back)">
        <span class="latin text-lg leading-none opacity-70">on the back…</span>
        <p class="hand mt-3 flex-1 overflow-hidden text-[22px] leading-relaxed" style="color: var(--color-photo-ink)">{{ backNote }}</p>
        <div class="mt-2 flex items-center justify-between opacity-60" style="color: var(--color-photo-ink)">
          <span class="cute text-[12px]">— 主人手记</span>
          <PawIcon class="h-5 w-5 -rotate-12" />
        </div>
      </div>
    </div>
  </div>
</template>
