<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { publicApi } from '@/api/public'
import type { DiaryEntry } from '@/api/types'
import { useAsync } from '@/composables/useAsync'
import PageHeading from '@/components/PageHeading.vue'
import DiaryCard from '@/components/diary/DiaryCard.vue'
import LoadingCat from '@/components/deco/LoadingCat.vue'
import EmptyDoodle from '@/components/deco/EmptyDoodle.vue'
import Scribble from '@/components/deco/Scribble.vue'
import { assignStickers } from '@/constants/stickers'

const route = useRoute()
const router = useRouter()

const PAGE_SIZE = 8
const entries = ref<DiaryEntry[]>([])
const total = ref(0)
const loading = ref(false)
const error = ref<string | null>(null)
const year = ref<number | null>(typeof route.query.year === 'string' ? Number(route.query.year) : null)

const { data: years } = useAsync(() => publicApi.diaryYears())

const hasMore = computed(() => entries.value.length < total.value)
// 月份分隔条：哪几篇是这个月的第一篇。列表是分页加载的，最后一个月可能还没加载完，那时先不显示篇数
const MONTHS_EN = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December']
const monthStarts = computed(() => {
  const keyOf = (e: DiaryEntry) => (e.diaryDate ?? '').slice(0, 7)
  const counts = new Map<string, number>()
  entries.value.forEach((e) => counts.set(keyOf(e), (counts.get(keyOf(e)) ?? 0) + 1))
  const lastKey = entries.value.length ? keyOf(entries.value[entries.value.length - 1]) : ''
  return entries.value.map((e, i) => {
    const key = keyOf(e)
    if (!key || (i > 0 && keyOf(entries.value[i - 1]) === key)) return null
    const [y, m] = key.split('-').map(Number)
    const complete = !hasMore.value || key !== lastKey
    return { label: `${y} 年 ${m} 月`, latin: MONTHS_EN[m - 1] ?? '', count: complete ? counts.get(key) ?? 0 : 0 }
  })
})

// 三张里贴两张，相邻的两张不撞款
const stickers = computed(() => assignStickers(entries.value.map((e, i) => ((e.id ?? i) % 3 !== 1 ? e.id ?? i : null))))

async function load(reset = false) {
  loading.value = true
  error.value = null
  try {
    const page = reset ? 1 : Math.floor(entries.value.length / PAGE_SIZE) + 1
    const res = await publicApi.diary({ page, size: PAGE_SIZE, year: year.value })
    entries.value = reset ? res.records : [...entries.value, ...res.records]
    total.value = res.total
  } catch (e) {
    error.value = (e as Error).message
  } finally {
    loading.value = false
  }
}

watch(year, (y) => {
  router.replace({ query: y ? { year: String(y) } : {} })
  load(true)
})

load(true)
</script>

<template>
  <div>
    <PageHeading
      title="猫咪日记"
      latin="Diary"
      desc="按日期记录的一篇篇小日子，每一篇都是手账里的一页。有图、有视频、有心情和天气。"
    />

    <!-- 年份标签 -->
    <div v-if="years && years.length > 1" class="mb-8 flex flex-wrap items-center gap-3">
      <span class="cute text-[14px] text-ink-soft">翻到：</span>
      <button
        type="button"
        class="cute rounded-full border-2 border-dashed px-4 py-1 text-[15px] transition-all"
        :class="year === null ? 'border-ink bg-ink text-paper -rotate-2' : 'border-line text-ink-soft hover:border-ink-soft hover:text-ink'"
        @click="year = null"
      >
        全部
      </button>
      <button
        v-for="y in years"
        :key="y"
        type="button"
        class="cute rounded-full border-2 border-dashed px-4 py-1 text-[15px] transition-all"
        :class="year === y ? 'border-ink bg-ink text-paper -rotate-2' : 'border-line text-ink-soft hover:border-ink-soft hover:text-ink'"
        @click="year = y"
      >
        {{ y }} 年
      </button>
      <span class="cute ml-auto text-[13px] text-ink-faint">共 {{ total }} 篇</span>
    </div>

    <EmptyDoodle v-if="error" message="日记本的线松了，刷新一下试试？" variant="box" />
    <LoadingCat v-else-if="loading && !entries.length" text="正在翻日记本…" />
    <EmptyDoodle v-else-if="!loading && !entries.length" message="这一年还没写日记，本喵太忙了（在睡觉）。" variant="sleep" />

    <div v-else class="relative grid gap-x-8 gap-y-12 sm:grid-cols-2">
      <Scribble variant="sparkle" class="absolute -top-6 right-2 w-8 text-sun-deep" />
      <template v-for="(entry, i) in entries" :key="entry.id">
        <!-- 每个月第一篇前面插一条手写的月份分隔条，横跨两栏 -->
        <div v-if="monthStarts[i]" class="month-divider sm:col-span-2" :class="{ '-mb-4': true, 'mt-4': i > 0 }">
          <span class="tape tape-sun !h-auto !w-auto shrink-0 -rotate-2 px-4 py-1.5 !opacity-95">
            <span class="hand relative z-[1] whitespace-nowrap text-[21px] leading-none text-[#51423B] sm:text-[24px]">{{ monthStarts[i]!.label }}</span>
          </span>
          <span class="latin hidden text-[22px] text-rose-deep sm:inline">{{ monthStarts[i]!.latin }}</span>
          <span class="dash-rule min-w-8 flex-1 opacity-70" aria-hidden="true" />
          <span v-if="monthStarts[i]!.count" class="cute shrink-0 text-[14px] text-ink-faint">本月 {{ monthStarts[i]!.count }} 篇</span>
        </div>
        <div>
          <DiaryCard :entry="entry" :index="i" :sticker="stickers[i]" />
        </div>
      </template>
    </div>

    <div v-if="hasMore" class="mt-12 text-center">
      <button type="button" class="btn-hand" :disabled="loading" @click="load()">
        {{ loading ? '翻页中…' : '再翻几页' }}
      </button>
    </div>
  </div>
</template>
