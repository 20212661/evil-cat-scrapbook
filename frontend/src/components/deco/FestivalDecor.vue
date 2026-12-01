<script setup lang="ts">
/**
 * 节日装饰：纸张顶上挂一串三角彩旗，右上角斜贴一条节日缎带；进站时撒一阵彩纸。
 * 平时什么都不显示。日期判断见 useFestival。
 */
import { computed, onMounted, ref } from 'vue'
import { FESTIVAL_TEXT, useFestival } from '@/composables/useFestival'

const { festival } = useFestival()

const PALETTE: Record<string, string[]> = {
  birthday: ['#F2A7B3', '#F4D27A', '#A8B59A', '#A9C7DD'],
  newyear: ['#F4D27A', '#D9534F', '#F2A7B3', '#A8B59A'],
  spring: ['#D9534F', '#F4D27A', '#D9534F', '#E98B5A'],
  christmas: ['#D9534F', '#7FA06B', '#FFFDF8', '#F4D27A'],
}
const colors = computed(() => PALETTE[festival.value ?? 'birthday'])
const flags = 22

const confetti = ref<{ id: number; left: number; delay: number; dur: number; color: string; rot: number; round: boolean }[]>([])
onMounted(() => {
  if (!festival.value || window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
  confetti.value = Array.from({ length: 42 }, (_, i) => ({
    id: i,
    left: Math.random() * 100,
    delay: Math.random() * 1.2,
    dur: 2.6 + Math.random() * 1.8,
    color: colors.value[i % colors.value.length],
    rot: Math.random() * 360,
    round: i % 3 === 0,
  }))
  window.setTimeout(() => { confetti.value = [] }, 5200)
})
</script>

<template>
  <template v-if="festival">
    <!-- 三角彩旗 -->
    <div class="pointer-events-none absolute inset-x-6 top-0 z-[3] sm:inset-x-10" aria-hidden="true">
      <svg viewBox="0 0 1000 40" preserveAspectRatio="none" class="block h-9 w-full overflow-visible">
        <path d="M0 2 Q500 30 1000 2" fill="none" stroke="#7B6A5F" stroke-width="1.5" vector-effect="non-scaling-stroke" />
      </svg>
      <div class="absolute inset-x-0 top-0 flex justify-between px-[1%]">
        <span
          v-for="i in flags"
          :key="i"
          class="block h-5 w-4 sm:h-6 sm:w-5"
          :style="{
            background: colors[i % colors.length],
            clipPath: 'polygon(0 0, 100% 0, 50% 100%)',
            marginTop: `${2 + Math.sin(((i - 0.5) / flags) * Math.PI) * 13}px`,
            transform: `rotate(${(i - flags / 2) * -1.2}deg)`,
          }"
        />
      </div>
    </div>

    <!-- 右上角缎带 -->
    <div class="pointer-events-none absolute -right-0 top-0 z-[3] h-32 w-32 overflow-hidden rounded-tr-md" aria-hidden="true">
      <div class="cute absolute right-[-46px] top-[30px] w-[190px] rotate-45 py-1.5 text-center text-[14px] tracking-wider text-[#51423B] shadow-[0_3px_8px_-3px_rgba(60,45,30,.45)]" :style="{ background: colors[0] }">
        {{ FESTIVAL_TEXT[festival] }}
      </div>
    </div>

    <!-- 彩纸 -->
    <div v-if="confetti.length" class="pointer-events-none fixed inset-0 z-[90] overflow-hidden" aria-hidden="true">
      <span
        v-for="c in confetti"
        :key="c.id"
        class="confetti absolute top-[-20px] block"
        :class="c.round ? 'h-2.5 w-2.5 rounded-full' : 'h-3.5 w-2'"
        :style="{ left: `${c.left}%`, background: c.color, animationDelay: `${c.delay}s`, animationDuration: `${c.dur}s`, '--r': `${c.rot}deg` }"
      />
    </div>
  </template>
</template>

<style scoped>
.confetti { animation-name: confetti-fall; animation-timing-function: cubic-bezier(0.3, 0.6, 0.5, 1); animation-fill-mode: forwards; }
@keyframes confetti-fall {
  0% { transform: translate3d(0, 0, 0) rotate(0deg); opacity: 1; }
  100% { transform: translate3d(40px, 105vh, 0) rotate(calc(var(--r) + 540deg)); opacity: 0.8; }
}
</style>
