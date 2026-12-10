<script setup lang="ts">
import { computed } from 'vue'
import { adminApi } from '@/api/admin'
import type { AdminStats, DiaryEntry, GuestbookMessage } from '@/api/types'
import { useAsync } from '@/composables/useAsync'
import { diaryCover, formatRelativeTime } from '@/utils/format'
import StickyNote from '@/components/deco/StickyNote.vue'

const { data: stats } = useAsync<AdminStats>(() => adminApi.stats())
const { data: recent } = useAsync<DiaryEntry[]>(async () => {
  const r = await adminApi.diary.page({ page: 1, size: 5 })
  return r.records
})
const { data: pending } = useAsync<GuestbookMessage[]>(async () => {
  const r = await adminApi.guestbook.page({ page: 1, size: 5, approved: false })
  return r.records
})

const cards = computed(() => [
  { label: '已发表日记', value: stats.value?.publishedDiaries ?? 0, to: '/admin/diary', tone: 'sun' as const, rot: -2 },
  { label: '草稿', value: stats.value?.draftDiaries ?? 0, to: '/admin/diary', tone: 'card' as const, rot: 1.5 },
  { label: '照片', value: stats.value?.photos ?? 0, to: '/admin/photos', tone: 'rose' as const, rot: -1 },
  { label: '视频', value: stats.value?.videos ?? 0, to: '/admin/videos', tone: 'sage' as const, rot: 2 },
  { label: '纪念', value: stats.value?.memories ?? 0, to: '/admin/memories', tone: 'card' as const, rot: -1 },
  { label: '贴纸', value: stats.value?.stickers ?? 0, to: '/admin/stickers', tone: 'sun' as const, rot: -1.5 },
  { label: '猫爪总数', value: stats.value?.totalLikes ?? 0, to: '/admin/diary', tone: 'rose' as const, rot: 1 },
])
</script>

<template>
  <div class="space-y-8">
    <div class="grid grid-cols-2 gap-5 sm:grid-cols-4 xl:grid-cols-7">
      <RouterLink v-for="c in cards" :key="c.label" :to="c.to" class="block transition-transform hover:-translate-y-1">
        <StickyNote :tone="c.tone" :rotate="c.rot" class="!p-4 text-center">
          <p class="hand text-[44px] leading-none">{{ c.value }}</p>
          <p class="cute mt-1 text-[13px] opacity-80">{{ c.label }}</p>
        </StickyNote>
      </RouterLink>
    </div>

    <div class="grid gap-6 xl:grid-cols-2">
      <section class="flex min-w-0 flex-col rounded-md bg-[var(--color-card)] p-5 shadow-[var(--shadow-card)]">
        <div class="mb-3 flex items-center justify-between">
          <h2 class="hand text-[24px] text-ink">最近的日记</h2>
          <RouterLink to="/admin/diary/new" class="btn-hand !px-3 !py-1.5 !text-[13px]">写日记</RouterLink>
        </div>
        <ul v-if="recent?.length" class="divide-y divide-dashed divide-[var(--color-line)]">
          <li v-for="e in recent" :key="e.id" class="flex items-center gap-3 py-2.5">
            <img v-if="!diaryCover(e).startsWith('/stickers/')" :src="diaryCover(e)" alt="" class="h-12 w-16 shrink-0 rounded-[3px] border-2 border-white object-cover shadow">
            <div v-else class="flex h-12 w-16 shrink-0 items-center justify-center rounded-[3px] bg-[var(--color-paper-deep)] text-2xl">{{ e.mood || '📝' }}</div>
            <div class="min-w-0 flex-1">
              <RouterLink :to="`/admin/diary/${e.id}/edit`" class="hand block truncate text-[18px] leading-tight text-ink hover:text-rose-deep">{{ e.title }}</RouterLink>
              <p class="cute mt-0.5 text-[12px] text-ink-faint">{{ e.diaryDate }} · {{ e.published ? '已发表' : '草稿' }} · {{ e.likes }} 个爪</p>
            </div>
            <RouterLink :to="`/admin/diary/${e.id}/scrapbook`" class="cute shrink-0 rounded-full border border-dashed border-[var(--color-line)] px-3 py-1 text-[12px] text-ink-soft hover:border-ink hover:text-ink">手账</RouterLink>
          </li>
        </ul>
        <p v-else class="cute text-[14px] text-ink-faint">还没有日记。</p>
      </section>

      <section class="flex min-w-0 flex-col rounded-md bg-[var(--color-card)] p-5 shadow-[var(--shadow-card)]">
        <div class="mb-3 flex items-center justify-between">
          <h2 class="hand text-[24px] text-ink">待审的来信</h2>
          <RouterLink to="/admin/guestbook" class="cute text-[13px] text-ink-soft link-hand">去审核</RouterLink>
        </div>
        <ul v-if="pending?.length" class="divide-y divide-dashed divide-[var(--color-line)]">
          <li v-for="m in pending" :key="m.id" class="py-2.5">
            <p class="hand text-[16px] leading-snug text-ink">{{ m.content }}</p>
            <p class="cute mt-0.5 text-[12px] text-ink-faint">—— {{ m.nickname }} · {{ formatRelativeTime(m.createdAt) }}</p>
          </li>
        </ul>
        <div v-else class="flex flex-col items-center justify-center py-10 text-center">
          <img src="/stickers/thumbs-up.png" alt="" class="w-28 -rotate-6 opacity-90">
          <p class="hand mt-3 text-[22px] text-ink">信箱空空，全部处理完啦</p>
          <p class="cute mt-1 text-[13px] text-ink-faint">有新来信时，这里会第一时间贴出来。</p>
        </div>
      </section>
    </div>

    <section class="rounded-md p-5 shadow-[var(--shadow-card)]" style="background: var(--color-card)">
      <h2 class="hand mb-3 text-[24px] text-ink">快捷入口</h2>
      <div class="flex flex-wrap gap-3">
        <RouterLink to="/admin/diary/new" class="btn-hand btn-hand-outline !text-[14px]">✎ 写一篇新日记</RouterLink>
        <RouterLink to="/admin/photos" class="btn-hand btn-hand-outline !text-[14px]">▣ 上传照片</RouterLink>
        <RouterLink to="/admin/videos" class="btn-hand btn-hand-outline !text-[14px]">▶ 添加视频</RouterLink>
        <RouterLink to="/admin/profile" class="btn-hand btn-hand-outline !text-[14px]">☰ 编辑本喵资料</RouterLink>
        <RouterLink to="/admin/memories" class="btn-hand btn-hand-outline !text-[14px]">⚑ 添加成长纪念</RouterLink>
      </div>
      <p class="cute mt-4 text-[13px] leading-relaxed text-ink-faint">
        提示：日记写好后，点列表里的「手账」进入可视化编辑器，拖拽照片、贴纸、胶带和手写文字排版，保存后前台就会按你的版式展示。
      </p>
    </section>
  </div>
</template>
