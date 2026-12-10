<script setup lang="ts">
import { computed, ref } from 'vue'
import gsap from 'gsap'
import { publicApi } from '@/api/public'
import type { MemoryItem } from '@/api/types'
import { useAsync } from '@/composables/useAsync'
import { formatFullDate } from '@/utils/format'
import PageHeading from '@/components/PageHeading.vue'
import PolaroidCard from '@/components/photo/PolaroidCard.vue'
import WashiTape from '@/components/deco/WashiTape.vue'
import LoadingCat from '@/components/deco/LoadingCat.vue'
import EmptyDoodle from '@/components/deco/EmptyDoodle.vue'
import CornerSticker from '@/components/deco/CornerSticker.vue'
import { assignStickers } from '@/constants/stickers'

const { data: memories, loading, error } = useAsync(() => publicApi.memories())

const MILESTONES: Record<string, string> = {
  first_meeting: '第一次见面',
  first_home: '第一次到家',
  birthday: '生日',
  growth: '成长变化',
  other: '纪念',
}
const TONE: Record<string, 'rose' | 'sage' | 'sun' | 'kraft'> = {
  first_meeting: 'rose',
  first_home: 'sun',
  birthday: 'kraft',
  growth: 'sage',
  other: 'rose',
}

// 每年第一条纪念的位置挂年份标签（纪念册按日期从早到晚排）
const yearStarts = computed(() => (memories.value ?? []).map((m, i, list) => {
  const y = (m.memoryDate ?? '').slice(0, 4)
  return y && (i === 0 || (list[i - 1].memoryDate ?? '').slice(0, 4) !== y) ? y : null
}))

// 隔一张贴一张，贴出来的相邻两张不撞款
const memoryStickers = computed(() => assignStickers((memories.value ?? []).map((m, i) => (i % 2 === 0 ? m.id ?? i : null)), 3))

const random = ref<MemoryItem | null>(null)
const randomEl = ref<HTMLElement>()
const drawing = ref(false)

/** 随机回忆：从纪念册里随机翻出一张照片，像从本子里抽出来一样甩到纸上 */
async function drawRandom() {
  if (drawing.value) return
  drawing.value = true
  try {
    const m = await publicApi.randomMemory()
    random.value = m
    requestAnimationFrame(() => {
      if (!randomEl.value) return
      gsap.fromTo(
        randomEl.value,
        { y: -60, rotation: -14, opacity: 0, scale: 1.2 },
        { y: 0, rotation: 3, opacity: 1, scale: 1, duration: 0.8, ease: 'back.out(1.5)' },
      )
    })
  } finally {
    drawing.value = false
  }
}
</script>

<template>
  <div>
    <PageHeading
      title="成长纪念册"
      latin="Memories"
      desc="第一次见面、第一次到家、生日、学会新本事……那些值得记住的时间节点，按时间排成一条线。"
    />

    <div class="mb-10 flex flex-wrap items-center justify-center gap-5">
      <button type="button" class="btn-hand" :disabled="drawing || !memories?.length" @click="drawRandom">
        <svg viewBox="0 0 24 24" class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <rect x="3" y="3" width="18" height="18" rx="4" />
          <circle cx="8.5" cy="8.5" r="1.4" fill="currentColor" /><circle cx="15.5" cy="15.5" r="1.4" fill="currentColor" /><circle cx="12" cy="12" r="1.4" fill="currentColor" />
        </svg>
        {{ drawing ? '翻找中…' : '随机翻一张回忆' }}
      </button>
      <span v-if="random" class="hand text-xl text-ink-soft">↑ 抽到了「{{ random.title }}」</span>
    </div>

    <div v-if="random" class="mb-14 flex justify-center">
      <div ref="randomEl" class="w-full max-w-[300px]">
        <PolaroidCard :src="random.photoUrl" :caption="random.title" :back-note="random.description" :rotation="3" tape tape-tone="sun" />
      </div>
    </div>

    <EmptyDoodle v-if="error" message="纪念册的绳子断了，散了一地。" variant="box" />
    <LoadingCat v-else-if="loading && !memories" text="正在翻纪念册…" />
    <EmptyDoodle v-else-if="!loading && !memories?.length" message="还没记下任何纪念 日，快来后台添加第一个吧。" variant="sit" />

    <ol v-else-if="memories" class="relative ml-3 border-l-2 border-dashed border-line pl-8 sm:ml-0 sm:border-l-0 sm:pl-0 sm:before:absolute sm:before:bottom-0 sm:before:left-1/2 sm:before:top-0 sm:before:border-l-2 sm:before:border-dashed sm:before:border-line">
      <li
        v-for="(m, i) in memories"
        :key="m.id"
        class="relative mb-12 sm:w-1/2 sm:pr-14"
        :class="[i % 2 ? 'sm:ml-auto sm:pl-14 sm:pr-0' : '', i > 0 ? 'sm:-mt-52' : '']"
      >
        <span
          class="absolute -left-[42px] top-8 h-5 w-5 rounded-full border-[3px] border-[var(--color-card)] bg-rose shadow-[0_0_0_3px_var(--color-rose-deep)] sm:top-10"
          :class="i % 2 ? 'sm:-left-2.5' : 'sm:left-auto sm:-right-2.5'"
          aria-hidden="true"
        />
        <!-- 每年的第一条：在时间线上挂一个年份标签，翻纪念册时一眼看出到了哪一年 -->
        <span
          v-if="yearStarts[i]"
          class="year-tag absolute -left-[60px] -top-1 z-[3] sm:-top-3"
          :class="i % 2 ? 'sm:-left-[46px]' : 'sm:left-auto sm:-right-[46px]'"
        >{{ yearStarts[i] }}</span>
        <div class="relative">
          <WashiTape :tone="TONE[m.milestoneType] ?? 'rose'" class="absolute -top-3 left-1/2 z-[2] -translate-x-1/2" :width="100" :rotate="i % 2 ? -5 : 5" />
          <div class="polaroid polaroid-tilt polaroid-hover relative p-3 pb-4" :style="{ '--rot': `${i % 2 ? 1.6 : -1.6}deg` }">
            <!-- 电脑上贴在左列卡片外侧的左上角，手机上时间线在左边，改贴右上角；都不压描述文字 -->
            <CornerSticker v-if="memoryStickers[i]" :pick="memoryStickers[i]" class="-right-3 -top-9 w-20 sm:-left-10 sm:right-auto sm:w-24" />
            <div v-if="m.photoUrl" class="film">
              <img
                :src="m.photoUrl"
                :alt="m.title"
                class="block aspect-[4/3] w-full bg-[var(--color-paper-deep)] object-cover"
                loading="lazy"
                decoding="async"
              >
            </div>
            <div v-else class="flex aspect-[4/3] w-full items-center justify-center bg-[var(--color-paper-deep)]">
              <img src="/stickers/shine.png" alt="" class="w-24 opacity-60">
            </div>
            <div class="px-1 pt-3">
              <div class="flex flex-wrap items-center justify-between gap-2">
                <span class="stamp !text-[15px] !rotate-[-4deg]">{{ formatFullDate(m.memoryDate) || '某一天' }}</span>
                <span class="tag !border-transparent !bg-[var(--color-paper-deep)] !text-[#7B6A5F]">{{ MILESTONES[m.milestoneType] ?? '纪念' }}</span>
              </div>
              <h3 class="hand mt-2 text-[26px] leading-tight">{{ m.title }}</h3>
              <p class="cute mt-1.5 text-[15px] leading-relaxed opacity-85">{{ m.description }}</p>
            </div>
          </div>
        </div>
      </li>
    </ol>
  </div>
</template>

<style scoped>
.year-tag {
  font-family: var(--font-hand);
  font-size: 22px;
  line-height: 1;
  padding: 6px 10px 5px;
  color: #51423B;
  background: var(--color-sun);
  border-radius: 4px;
  box-shadow: var(--shadow-sticky);
  transform: rotate(-6deg);
  white-space: nowrap;
}
html.night .year-tag { color: #1F1916; }
</style>
