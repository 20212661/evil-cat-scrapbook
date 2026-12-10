<script setup lang="ts">
/** 页面加载时从纸张上沿探出脑袋的涂鸦猫，之后隔一会儿换个位置再探一次。 */
import { onBeforeUnmount, onMounted, reactive, ref, useId } from 'vue'
import gsap from 'gsap'
import FestivalHat from './FestivalHat.vue'
import { useFestival } from '@/composables/useFestival'

const { festival } = useFestival()
const headClip = `peek-head-${useId()}`

// 鼠标停在拍立得上时，眼睛和脑袋转过去看
const look = reactive({ x: 0, y: 0, tilt: 0 })
function onOver(e: MouseEvent) {
  const target = (e.target as Element | null)?.closest?.('.polaroid, .polaroid-tilt')
  if (!target || !cat.value) {
    look.x = 0; look.y = 0; look.tilt = 0
    return
  }
  const r = target.getBoundingClientRect()
  const c = cat.value.getBoundingClientRect()
  const dx = Math.max(-1, Math.min(1, (r.left + r.width / 2 - (c.left + c.width / 2)) / 420))
  look.x = dx * 6
  look.y = 4
  look.tilt = dx * 9
}

const cat = ref<HTMLElement>()
let timer: number | undefined

function peek(loop = true) {
  if (!cat.value) return
  const tl = gsap.timeline()
  tl.fromTo(cat.value, { yPercent: 140 }, { yPercent: 0, duration: 1.0, ease: 'back.out(1.6)' })
    .to(cat.value, { rotation: 3, duration: 0.28, yoyo: true, repeat: 3, ease: 'sine.inOut' }, '+=0.2')
    .set(cat.value, { rotation: 0 })
  if (loop) {
    timer = window.setTimeout(() => {
      if (!cat.value) return
      const tl2 = gsap.timeline({ onComplete: () => peek(true) })
      tl2.to(cat.value, { yPercent: 140, duration: 0.55, ease: 'power2.in' })
        .set(cat.value, { left: `${73 + Math.random() * 10}%` })
        .to(cat.value, { yPercent: 0, duration: 0.8, ease: 'back.out(1.6)' })
    }, 12000 + Math.random() * 8000)
  }
}

onMounted(() => {
  if (!cat.value) return
  // 初始状态只能用 GSAP 设置：如果用 Tailwind 的 translate-y-full，GSAP 会把它折算成固定像素位移并一直保留
  const reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  gsap.set(cat.value, { yPercent: reduce ? 0 : 140 })
  if (reduce) return
  timer = window.setTimeout(() => peek(true), 700)
  document.addEventListener('mouseover', onOver, { passive: true })
})
onBeforeUnmount(() => {
  document.removeEventListener('mouseover', onOver)
  clearTimeout(timer)
  if (cat.value) gsap.killTweensOf(cat.value)
})
</script>

<template>
  <div class="pointer-events-none absolute bottom-full left-0 right-0 z-0 hidden h-[124px] overflow-hidden sm:block" aria-hidden="true">
    <div ref="cat" class="absolute bottom-0 left-[77%] w-[132px] text-[var(--cat-line)] will-change-transform">
      <div class="peek-head" :style="{ transform: `rotate(${look.tilt}deg)` }">
      <div v-if="festival" class="absolute left-[60px] top-[-26px] h-[40px] w-[36px] -rotate-6">
        <FestivalHat :festival="festival" />
      </div>
      <svg viewBox="0 0 160 96" class="doodle block w-full" fill="none" stroke="currentColor" stroke-width="5" stroke-linecap="round" stroke-linejoin="round">
        <defs><clipPath :id="headClip"><path d="M32,96 Q28,40 64,32 L54,4 L86,28 Q106,24 116,28 L148,4 L138,32 Q172,42 168,96 Z" /></clipPath></defs>
        <!-- 头：白底，头顶和右脸颊是本喵的橘色，粉耳朵 -->
        <path d="M32,96 Q28,40 64,32 L54,4 L86,28 Q106,24 116,28 L148,4 L138,32 Q172,42 168,96 Z" fill="var(--cat-white)" stroke="none" />
        <g :clip-path="`url(#${headClip})`" stroke="none">
          <ellipse cx="100" cy="28" rx="84" ry="22" fill="var(--cat-orange)" />
          <ellipse cx="160" cy="72" rx="18" ry="20" fill="var(--cat-orange)" />
        </g>
        <path d="M60,14 L66,30 L78,27 Z M142,14 L124,28 L136,30 Z" fill="var(--cat-pink)" stroke="none" />
        <path d="M32,96 Q28,40 64,32 L54,4 L86,28 Q106,24 116,28 L148,4 L138,32 Q172,42 168,96 Z" />
        <!-- 爪子搭在纸边 -->
        <rect x="24" y="72" width="32" height="24" rx="12" fill="var(--cat-white)" />
        <rect x="104" y="72" width="32" height="24" rx="12" fill="var(--cat-white)" />
        <path d="M34,76 L34,92 M44,76 L44,92 M114,76 L114,92 M124,76 L124,92" stroke-width="3" />
        <!-- 脸 -->
        <g class="peek-eyes" :style="{ transform: `translate(${look.x}px, ${look.y}px)` }">
          <g class="blink">
            <circle cx="76" cy="58" r="4.5" fill="currentColor" stroke="none" />
            <circle cx="122" cy="58" r="4.5" fill="currentColor" stroke="none" />
          </g>
        </g>
        <path d="M94,70 L106,70 L100,78 Z" fill="var(--cat-pink)" stroke-width="2.5" />
        <path d="M100,78 Q93,88 86,82 M100,78 Q107,88 114,82" stroke-width="3.5" />
        <path d="M68,66 L44,60 M68,74 L46,76 M130,66 L154,60 M130,74 L152,76" stroke-width="2.5" />
        <path d="M82,34 L86,48 M96,32 L96,46 M110,34 L106,48" stroke="var(--cat-orange-deep)" stroke-width="4" />
      </svg>
      </div>
    </div>
  </div>
</template>

<style scoped>
.peek-head { position: relative; transform-origin: 50% 100%; transition: transform 0.45s cubic-bezier(0.2, 0.8, 0.2, 1); }
.peek-eyes { transition: transform 0.3s ease; }
.blink { transform-box: fill-box; transform-origin: center; animation: blink 4.6s infinite; }
@keyframes blink {
  0%, 92%, 100% { transform: scaleY(1); }
  95% { transform: scaleY(0.1); }
}
@media (prefers-reduced-motion: reduce) { .blink { animation: none; } }
</style>
