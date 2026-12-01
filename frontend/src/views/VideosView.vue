<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { publicApi } from '@/api/public'
import type { CatVideo } from '@/api/types'
import { useAsync } from '@/composables/useAsync'
import PageHeading from '@/components/PageHeading.vue'
import VideoCard from '@/components/video/VideoCard.vue'
import VideoPlayer from '@/components/video/VideoPlayer.vue'
import LoadingCat from '@/components/deco/LoadingCat.vue'
import EmptyDoodle from '@/components/deco/EmptyDoodle.vue'

const route = useRoute()
const router = useRouter()
const { data: videos, loading, error } = useAsync(() => publicApi.videos())

const tag = ref<string | null>(null)
const tags = computed(() => Array.from(new Set((videos.value ?? []).map((v) => v.tagName).filter((t): t is string => !!t))))
const shown = computed(() => (videos.value ?? []).filter((v) => !tag.value || v.tagName === tag.value))

// 正在放的那一段记在网址上（?v=3），刷新或者分享链接能直接打开
const current = ref<CatVideo | null>(null)
const currentIndex = computed(() => shown.value.findIndex((v) => v.id === current.value?.id))

function play(v: CatVideo) {
  current.value = v
  router.replace({ query: { ...route.query, v: String(v.id) } })
}
function close() {
  current.value = null
  const { v: _v, ...rest } = route.query
  router.replace({ query: rest })
}
function prev() { if (currentIndex.value > 0) play(shown.value[currentIndex.value - 1]) }
function next() { if (currentIndex.value < shown.value.length - 1) play(shown.value[currentIndex.value + 1]) }

watch(videos, (list) => {
  const id = Number(route.query.v)
  if (list && id) current.value = list.find((v) => v.id === id) ?? null
}, { immediate: true })
</script>

<template>
  <div>
    <PageHeading
      title="猫咪影院"
      latin="Cat Cinema"
      desc="本喵的高光时刻（和黑历史）都录下来了。点一卷胶片就开始放映，小电视上可以全屏。"
    />

    <div v-if="tags.length > 1" class="mb-8 flex flex-wrap items-center gap-2">
      <span class="cute mr-1 text-[14px] text-ink-soft">只看：</span>
      <button
        type="button"
        class="cute rounded-full border-2 border-dashed px-4 py-1 text-[15px] transition-all"
        :class="tag === null ? 'border-ink bg-ink text-paper -rotate-2' : 'border-line text-ink-soft hover:border-ink-soft hover:text-ink'"
        @click="tag = null"
      >
        全部
      </button>
      <button
        v-for="t in tags"
        :key="t"
        type="button"
        class="cute rounded-full border-2 border-dashed px-4 py-1 text-[15px] transition-all"
        :class="tag === t ? 'border-ink bg-ink text-paper -rotate-2' : 'border-line text-ink-soft hover:border-ink-soft hover:text-ink'"
        @click="tag = t"
      >
        {{ t }}
      </button>
      <span class="cute ml-auto text-[13px] text-ink-faint">{{ shown.length }} 段</span>
    </div>

    <EmptyDoodle v-if="error" message="放映机卡带了，刷新一下试试？" variant="box" />
    <LoadingCat v-else-if="loading && !videos" text="正在倒带…" />
    <EmptyDoodle v-else-if="!loading && !shown.length" message="影院还没排片，等主人把录像带拿来。" variant="sleep" />

    <div v-else class="grid gap-x-8 gap-y-12 pt-2 sm:grid-cols-2 lg:grid-cols-3">
      <VideoCard v-for="(v, i) in shown" :key="v.id" :video="v" :index="i" @play="play(v)" />
    </div>

    <VideoPlayer
      :video="current"
      :has-prev="currentIndex > 0"
      :has-next="currentIndex >= 0 && currentIndex < shown.length - 1"
      @close="close"
      @prev="prev"
      @next="next"
    />
  </div>
</template>
