<script setup lang="ts">
import { computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { publicApi } from '@/api/public'
import type { DiaryDetail } from '@/api/types'
import { useAsync } from '@/composables/useAsync'
import { diaryCover, paragraphs } from '@/utils/format'
import ScrapbookViewer from '@/components/scrapbook/ScrapbookViewer.vue'
import PawStamp from '@/components/deco/PawStamp.vue'
import WashiTape from '@/components/deco/WashiTape.vue'
import LoadingCat from '@/components/deco/LoadingCat.vue'
import EmptyDoodle from '@/components/deco/EmptyDoodle.vue'
import CornerSticker from '@/components/deco/CornerSticker.vue'
import CatTv from '@/components/video/CatTv.vue'

const route = useRoute()

const { data: detail, loading, error, reload } = useAsync<DiaryDetail>(() => publicApi.diaryDetail(String(route.params.id)))

// 从上一篇/下一篇切换过来时重新加载
watch(() => route.params.id, () => reload())

const coverOf = diaryCover

const entry = computed(() => detail.value?.entry ?? null)
const hasLayout = computed(() => !!entry.value?.layoutJson)

/** 手账页里如果已经排进了较长的正文，下面就不重复显示日记正文 */
const layoutHasBody = computed(() => {
  const e = entry.value
  if (!e?.layoutJson) return false
  try {
    const objs = (JSON.parse(e.layoutJson).objects ?? []) as { type?: string; text?: string }[]
    const title = e.title.replace(/\s/g, '')
    return objs.some((o) => {
      const flat = (o.text ?? '').replace(/\s/g, '')
      return ['textbox', 'i-text', 'text'].includes(o.type ?? '') && flat.length > 30 && flat !== title
    })
  } catch {
    return false
  }
})
function flatLength(t?: string) {
  return (t ?? '').replace(/\s/g, '').length
}

const showImage = computed(() => !!entry.value && !hasLayout.value && entry.value.mediaType === 'image' && !!entry.value.mediaUrl)
const showVideo = computed(() => !!entry.value && entry.value.mediaType === 'video' && !!entry.value.mediaUrl)
</script>

<template>
  <div>
    <div class="mb-6 flex flex-wrap items-center justify-between gap-3">
      <RouterLink to="/diary" class="cute link-hand text-[14px] text-ink-soft">← 回日记本</RouterLink>
      <span v-if="entry" class="cute text-[13px] text-ink-faint">第 {{ entry.id }} 页</span>
    </div>

    <LoadingCat v-if="loading && !detail" text="正在翻到这一页…" />
    <EmptyDoodle v-else-if="error" message="这一页被本喵叼去垫窝了。" variant="carry">
      <RouterLink to="/diary" class="btn-hand">回日记本</RouterLink>
    </EmptyDoodle>

    <div v-else-if="detail" class="mx-auto max-w-[760px]">
      <div class="mb-5 flex flex-wrap items-center gap-3">
        <span class="stamp !text-[20px]">{{ entry?.diaryDate }}</span>
        <span class="text-2xl leading-none">{{ entry?.mood }} {{ entry?.weather }}</span>
        <PawStamp :count="entry?.likes ?? 0" type="diary" :id="entry!.id!" />
        <span class="relative ml-auto h-14 w-20 sm:w-24" aria-hidden="true">
          <CornerSticker :seed="entry!.id!" :salt="7" class="-top-6 right-0 w-20 sm:w-24" />
        </span>
      </div>

      <!-- 后台手账编辑器排过的页面：原样渲染 -->
      <ScrapbookViewer v-if="hasLayout" :key="entry!.id" :layout-json="entry!.layoutJson!" />

      <!-- 正文：没排手账时是完整版式；排了手账则只补上手账页里没有的部分 -->
      <article
        v-if="!hasLayout || showVideo || (flatLength(entry!.content) > 0 && !layoutHasBody)"
        class="paper paper-lined relative mt-8 rounded-md p-6 shadow-[var(--shadow-card)] sm:p-10"
        :class="{ '!mt-0': !hasLayout }"
        style="transform: rotate(0.3deg)"
      >
        <WashiTape tone="rose" class="absolute -top-3 left-16" :width="100" :rotate="-5" />
        <WashiTape tone="sage" class="absolute -top-3 right-12 hidden sm:inline-block" :width="80" :rotate="7" />

        <template v-if="!hasLayout">
          <h1 class="hand relative text-[40px] leading-tight text-ink sm:text-[54px]">{{ entry!.title }}</h1>
          <p class="latin relative -mt-1 text-xl text-rose-deep">{{ entry!.diaryDate }}</p>
        </template>
        <template v-else>
          <p class="cute relative text-[12px] text-ink-faint">日记正文</p>
          <h2 class="hand relative text-[30px] leading-tight text-ink">{{ entry!.title }}</h2>
        </template>

        <figure v-if="showImage && entry!.mediaUrl" class="relative my-7">
          <WashiTape tone="kraft" class="absolute -top-3 left-1/2 z-[2] -translate-x-1/2" :width="110" />
          <img
            :src="entry!.mediaUrl"
            :alt="entry!.title"
            class="block w-full rounded-[2px] bg-[var(--color-paper-deep)] shadow-[var(--shadow-card)]"
            style="transform: rotate(-0.6deg)"
          >
        </figure>
        <!-- 视频装进和猫咪影院同一台猫耳小电视 -->
        <CatTv v-if="showVideo && entry!.mediaUrl" :channel="entry!.id ?? 1" soft class="my-7">
          <video
            :src="entry!.mediaUrl"
            :poster="entry!.previewUrl || undefined"
            controls
            playsinline
            preload="metadata"
            class="mx-auto block max-h-[70vh] w-full bg-black object-contain"
          />
        </CatTv>

        <div v-if="flatLength(entry!.content) > 0 && !layoutHasBody" class="mt-6">
          <p v-for="(p, i) in paragraphs(entry!.content)" :key="i" class="cute relative text-[17px] leading-[2rem] text-ink">
            {{ p }}
          </p>
        </div>
        <p v-else-if="!hasLayout" class="cute relative text-[15px] text-ink-faint">（这天懒得写字，只有照片。）</p>
        <img src="/stickers/paw.svg" alt="" class="mt-6 ml-auto w-12 -rotate-12 opacity-50">
      </article>

      <!-- 相邻的几页 -->
      <nav v-if="detail.prev || detail.next" class="mt-12 grid gap-6" :class="detail.prev && detail.next ? 'sm:grid-cols-2' : 'mx-auto max-w-sm'" aria-label="相邻日记">
        <RouterLink
          v-if="detail.prev"
          :to="`/diary/${detail.prev.id}`"
          class="polaroid polaroid-tilt polaroid-hover relative block p-3 pt-6"
          :style="{ '--rot': '-1deg' }"
        >
          <WashiTape tone="sage" class="absolute -top-2 left-8" :width="80" :rotate="-8" />
          <span class="cute text-[13px] opacity-75">← 之前的一页</span>
          <img :src="coverOf(detail.prev)" alt="" class="mt-1 block aspect-[16/9] w-full rounded-[2px] object-cover">
          <p class="hand truncate px-1 pt-2 text-center text-[18px] leading-snug">{{ detail.prev.title }}</p>
        </RouterLink>
        <RouterLink
          v-if="detail.next"
          :to="`/diary/${detail.next.id}`"
          class="polaroid polaroid-tilt polaroid-hover relative block p-3 pt-6"
          :style="{ '--rot': '1deg' }"
        >
          <WashiTape tone="sun" class="absolute -top-2 right-8" :width="80" :rotate="8" />
          <span class="cute text-[13px] opacity-75">之后的一页 →</span>
          <img :src="coverOf(detail.next)" alt="" class="mt-1 block aspect-[16/9] w-full rounded-[2px] object-cover">
          <p class="hand truncate px-1 pt-2 text-center text-[18px] leading-snug">{{ detail.next.title }}</p>
        </RouterLink>
      </nav>
    </div>
  </div>
</template>
