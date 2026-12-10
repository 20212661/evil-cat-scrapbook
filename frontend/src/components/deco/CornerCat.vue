<script setup lang="ts">
/**
 * 桌角的小猫：坐在宽屏左下角，偶尔眨眼、摆尾巴；点它会"喵~"一声。
 * 节日时戴上对应的小帽子。窄屏没有桌面空位，不显示。
 */
import { onBeforeUnmount, ref, useId } from 'vue'
import FestivalHat from './FestivalHat.vue'
import { useFestival } from '@/composables/useFestival'

const { festival } = useFestival()
const uid = useId()

const LINES = ['喵~', '摸摸头？', '饿了', '罐头呢？', '本喵在巡视', '呼噜呼噜…']
const bubble = ref<string | null>(null)
let timer: number | undefined

function meow() {
  bubble.value = LINES[Math.floor(Math.random() * LINES.length)]
  clearTimeout(timer)
  timer = window.setTimeout(() => { bubble.value = null }, 1800)
}
onBeforeUnmount(() => clearTimeout(timer))
</script>

<template>
  <div class="fixed bottom-0 left-[2%] z-[2] hidden w-[96px] min-[1400px]:block">
    <Transition name="fade">
      <p v-if="bubble" class="cute absolute -top-9 left-14 whitespace-nowrap rounded-2xl rounded-bl-sm border-2 border-[var(--color-ink)] bg-[var(--color-card)] px-3 py-1 text-[14px] text-ink shadow-[var(--shadow-card)]">
        {{ bubble }}
      </p>
    </Transition>
    <div v-if="festival" class="pointer-events-none absolute left-[30px] top-[-12px] z-[1] h-[34px] w-[30px] -rotate-12">
      <FestivalHat :festival="festival" />
    </div>
    <button type="button" class="corner-cat block w-full cursor-pointer" aria-label="戳一下小猫" title="戳一下小猫" @click="meow">
      <svg viewBox="0 0 120 110" class="doodle block w-full" fill="var(--cat-white)" stroke="var(--cat-line)" stroke-width="3.4" stroke-linecap="round" stroke-linejoin="round">
        <defs>
          <clipPath :id="`cc-head-${uid}`"><path d="M22 50 Q20 22 40 16 L36 0 L54 12 Q60 11 66 12 L84 0 L80 16 Q100 22 98 50 Q96 70 60 70 Q24 70 22 50 Z" /></clipPath>
          <clipPath :id="`cc-body-${uid}`"><path d="M30 110 Q24 66 46 56 L76 56 Q96 66 90 110 Z" /></clipPath>
        </defs>
        <!-- 尾巴 -->
        <g class="cc-tail">
          <path d="M84 100 Q112 98 110 74 Q108 58 98 60" fill="none" stroke-width="9" />
          <path d="M84 100 Q112 98 110 74 Q108 58 98 60" fill="none" stroke="var(--cat-orange)" stroke-width="4.5" />
        </g>
        <!-- 身体 -->
        <path d="M30 110 Q24 66 46 56 L76 56 Q96 66 90 110 Z" stroke="none" />
        <ellipse :clip-path="`url(#cc-body-${uid})`" cx="86" cy="84" rx="16" ry="20" fill="var(--cat-orange)" stroke="none" />
        <path d="M30 110 Q24 66 46 56 L76 56 Q96 66 90 110 Z" fill="none" />
        <path d="M48 110 L48 94 M70 110 L70 94" fill="none" stroke-width="2.6" />
        <!-- 头 -->
        <path d="M22 50 Q20 22 40 16 L36 0 L54 12 Q60 11 66 12 L84 0 L80 16 Q100 22 98 50 Q96 70 60 70 Q24 70 22 50 Z" stroke="none" />
        <g :clip-path="`url(#cc-head-${uid})`" stroke="none">
          <ellipse cx="60" cy="14" rx="48" ry="19" fill="var(--cat-orange)" />
          <ellipse cx="94" cy="50" rx="10" ry="12" fill="var(--cat-orange)" />
        </g>
        <path d="M54 18 L56 29 M60 16 L60 29 M66 18 L64 29" stroke="var(--cat-orange-deep)" stroke-width="2.4" fill="none" />
        <path d="M40 6 L42 14 L50 12 Z M80 6 L70 12 L78 14 Z" fill="var(--cat-pink)" stroke="none" />
        <path d="M22 50 Q20 22 40 16 L36 0 L54 12 Q60 11 66 12 L84 0 L80 16 Q100 22 98 50 Q96 70 60 70 Q24 70 22 50 Z" fill="none" />
        <g class="cc-blink">
          <circle cx="46" cy="40" r="3.4" fill="var(--cat-line)" stroke="none" />
          <circle cx="74" cy="40" r="3.4" fill="var(--cat-line)" stroke="none" />
        </g>
        <path d="M56 48 L64 48 L60 53 Z" fill="var(--cat-pink)" stroke-width="1.6" />
        <path d="M60 53 Q56 59 52 56 M60 53 Q64 59 68 56" fill="none" stroke-width="2.4" />
        <path d="M38 50 L20 46 M38 56 L22 58 M82 50 L100 46 M82 56 L98 58" fill="none" stroke-width="2" />
        <ellipse cx="38" cy="52" rx="5" ry="3" fill="#F08A8A" stroke="none" opacity=".45" />
        <ellipse cx="82" cy="52" rx="5" ry="3" fill="#F08A8A" stroke="none" opacity=".45" />
      </svg>
    </button>
  </div>
</template>

<style scoped>
.corner-cat { transform-origin: 50% 100%; transition: transform 0.25s cubic-bezier(0.2, 0.8, 0.2, 1); }
.corner-cat:hover { transform: rotate(-4deg) scale(1.04); }
.corner-cat:active { transform: scale(0.95); }
.cc-tail { transform-box: fill-box; transform-origin: 0% 100%; animation: cc-wag 5s ease-in-out infinite; }
.cc-blink { transform-box: fill-box; transform-origin: center; animation: cc-blink 5.3s infinite; }
@keyframes cc-wag {
  0%, 60%, 100% { transform: rotate(0deg); }
  66% { transform: rotate(-16deg); }
  72% { transform: rotate(8deg); }
  78% { transform: rotate(-12deg); }
  84% { transform: rotate(4deg); }
}
@keyframes cc-blink {
  0%, 90%, 100% { transform: scaleY(1); }
  93% { transform: scaleY(0.1); }
}
@media (prefers-reduced-motion: reduce) { .cc-tail, .cc-blink { animation: none; } }
</style>
