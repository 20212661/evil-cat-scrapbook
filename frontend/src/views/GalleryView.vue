<script setup lang="ts">
import { computed, ref } from 'vue'
import { publicApi } from '@/api/public'
import type { Photo } from '@/api/types'
import { useAsync } from '@/composables/useAsync'
import PageHeading from '@/components/PageHeading.vue'
import PolaroidCard from '@/components/photo/PolaroidCard.vue'
import PhotoLightbox from '@/components/photo/PhotoLightbox.vue'
import LoadingCat from '@/components/deco/LoadingCat.vue'
import EmptyDoodle from '@/components/deco/EmptyDoodle.vue'

const { data: photos, loading, error } = useAsync(() => publicApi.photos())

const tag = ref<string | null>(null)
const tags = computed(() => Array.from(new Set((photos.value ?? []).map((p) => p.tagName).filter((t): t is string => !!t))))
const shown = computed(() => (photos.value ?? []).filter((p) => !tag.value || p.tagName === tag.value))

const current = ref<Photo | null>(null)
const currentIndex = computed(() => shown.value.findIndex((p) => p.id === current.value?.id))

function open(p: Photo) { current.value = p }
function prev() {
  if (currentIndex.value > 0) current.value = shown.value[currentIndex.value - 1]
}
function next() {
  if (currentIndex.value < shown.value.length - 1) current.value = shown.value[currentIndex.value + 1]
}

const tones = ['rose', 'sage', 'kraft', 'sun'] as const
const tilt = (p: Photo, i: number) => (p.rotation || 0) + (i % 2 ? 1 : -1) * 1.2
const ratio = (p: Photo) => (p.width && p.height ? `${p.width} / ${p.height}` : '4 / 3')
</script>

<template>
  <div>
    <PageHeading
      title="照片墙"
      latin="Gallery"
      desc="不规则贴着的拍立得。点一下翻到背面，能看主人当时写的话；点角上的按钮可以放大。"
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
      <span class="cute ml-auto text-[13px] text-ink-faint">{{ shown.length }} 张</span>
    </div>

    <EmptyDoodle v-if="error" message="胶水没粘住，照片全掉了。刷新试试？" variant="box" />
    <LoadingCat v-else-if="loading && !photos" text="正在把照片贴上墙…" />
    <EmptyDoodle v-else-if="!loading && !shown.length" message="墙上还没贴照片，等主人洗出来。" variant="sleep" />

    <div v-else class="columns-2 gap-7 md:columns-3 lg:columns-4 [&>*]:mb-9 [&>*]:break-inside-avoid">
      <div v-for="(p, i) in shown" :key="p.id" class="relative mx-auto max-w-[300px]">
        <PolaroidCard
          :src="p.url"
          :caption="p.title"
          :back-note="p.backNote"
          :rotation="tilt(p, i)"
          :ratio="ratio(p)"
          :tape="i % 3 !== 1"
          :tape-tone="tones[i % 4]"
          zoomable
          @zoom="open(p)"
        />
      </div>
    </div>

    <PhotoLightbox
      :photo="current"
      :has-prev="currentIndex > 0"
      :has-next="currentIndex >= 0 && currentIndex < shown.length - 1"
      @close="current = null"
      @prev="prev"
      @next="next"
    />
  </div>
</template>
