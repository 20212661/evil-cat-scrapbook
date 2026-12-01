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
      <div v-for="(entry, i) in entries" :key="entry.id">
        <DiaryCard :entry="entry" :index="i" />
      </div>
    </div>

    <div v-if="hasMore" class="mt-12 text-center">
      <button type="button" class="btn-hand" :disabled="loading" @click="load()">
        {{ loading ? '翻页中…' : '再翻几页' }}
      </button>
    </div>
  </div>
</template>
