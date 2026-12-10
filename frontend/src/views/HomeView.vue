<script setup lang="ts">
import { computed, nextTick, onMounted, watch } from 'vue'
import gsap from 'gsap'
import { publicApi } from '@/api/public'
import { useAsync } from '@/composables/useAsync'
import PolaroidCard from '@/components/photo/PolaroidCard.vue'
import DiaryCard from '@/components/diary/DiaryCard.vue'
import VideoCard from '@/components/video/VideoCard.vue'
import StickyNote from '@/components/deco/StickyNote.vue'
import Scribble from '@/components/deco/Scribble.vue'
import LoadingCat from '@/components/deco/LoadingCat.vue'
import EmptyDoodle from '@/components/deco/EmptyDoodle.vue'
import HeroCollage from '@/components/home/HeroCollage.vue'
import TodayCat from '@/components/home/TodayCat.vue'
import { assignStickers, stickerFor } from '@/constants/stickers'
import { localDayNumber } from '@/utils/random'
import { AVATAR_CAPTION, pickCollagePhotos } from '@/utils/collage'
import type { Photo } from '@/api/types'

const { data: home, loading, error } = useAsync(() => publicApi.home())
// 「今日本喵」从整面照片墙里挑；照片墙接口失败时退回首页自带的那几张
const { data: allPhotos, loading: photosLoading } = useAsync(() => publicApi.photos())
// 「今日本喵」的贴纸；下面「最近的小日子」的贴纸要避开它，免得上下两张一样
const todaySticker = stickerFor(localDayNumber(), 5)
const diaryStickers = computed(() => assignStickers((home.value?.recentDiaries ?? []).map((e, i) => ((e.id ?? i) % 3 !== 1 ? e.id ?? i : null)), 0, [todaySticker.src]))
// 拼贴里用到的照片：头像 + 首页照片里头像以外的前 3 张（和 HeroCollage 的挑法一致）
const collageUrls = computed(() => {
  if (!home.value) return []
  const avatar = home.value.profile.avatarUrl
  return [avatar, ...pickCollagePhotos(avatar, home.value.photos).map((p) => p.url)].filter(Boolean) as string[]
})
// 「随手拍」先放拼贴里没出现过的照片，不够 5 张再用拼贴里的补；和头像同名的那张放在最后补，免得页面上又出现两处「这就是本喵！」
const snapshots = computed(() => {
  const all = home.value?.photos ?? []
  // 拼贴里用过的、和头像同名的，都算"已经出现过"
  const inCollage = (p: Photo) => collageUrls.value.includes(p.url)
  const sameName = (p: Photo) => p.title?.trim() === AVATAR_CAPTION
  const seen = all.filter((p) => inCollage(p) || sameName(p))
  // 排序是稳定的：拼贴里的保持原顺序在前，同名的那张排到最后
  return [...all.filter((p) => !inCollage(p) && !sameName(p)), ...seen.sort((a, b) => Number(sameName(a)) - Number(sameName(b)))].slice(0, 5)
})

const tilts = [-3, 2.5, -2, 3.5, -2.5]

// 数据到了以后，让照片和便签一张张"落到"纸上
async function dropIn() {
  await nextTick()
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
  gsap.from('[data-drop]', {
    y: -26,
    opacity: 0,
    duration: 0.75,
    ease: 'back.out(1.4)',
    stagger: 0.09,
    clearProps: 'opacity,transform',
  })
}
watch(() => home.value, (v) => { if (v) dropIn() })
onMounted(() => { if (home.value) dropIn() })
</script>

<template>
  <div class="min-h-[600px]">
    <LoadingCat v-if="loading && !home" text="本喵正在翻开手账…" />
    <EmptyDoodle v-else-if="error" message="纸页被风吹乱了，刷新一下试试？" variant="box" />

    <template v-else-if="home">
      <!-- 标题 -->
      <section class="text-center" data-drop>
        <p class="latin text-2xl text-ink-soft sm:text-[28px]">{{ home.profile.englishName ? `${home.profile.englishName}'s diary` : "My little evil cat's diary" }}</p>
        <h1 class="hand relative mt-0.5 text-[44px] leading-tight text-ink sm:text-[66px]">
          记录一只小猫咪的普通日子
          <Scribble variant="underline" class="absolute -bottom-2 left-1/2 w-44 -translate-x-1/2 text-rose-deep sm:w-64" />
        </h1>
        <p class="cute mt-4 text-[16px] tracking-wide text-ink-soft sm:text-[18px]">吃饭 · 睡觉 · 捣蛋 · 被爱着</p>
        <div v-if="home.stats" class="mt-7 flex flex-wrap items-center justify-center gap-4 sm:gap-6">
          <RouterLink to="/diary" class="stat-stamp" style="--rot: -4deg">
            <b>{{ home.stats.diaryCount }}</b><span>篇日记</span>
          </RouterLink>
          <RouterLink to="/gallery" class="stat-stamp" style="--rot: 3deg; --stamp-color: var(--color-sage-deep)">
            <b>{{ home.stats.photoCount }}</b><span>张照片</span>
          </RouterLink>
          <RouterLink to="/memories" class="stat-stamp" style="--rot: -2deg; --stamp-color: var(--color-sun-deep)">
            <b>{{ home.stats.memoryCount }}</b><span>个纪念日</span>
          </RouterLink>
          <RouterLink v-if="home.stats.videoCount" to="/videos" class="stat-stamp" style="--rot: 4deg; --stamp-color: var(--color-kraft-deep)">
            <b>{{ home.stats.videoCount }}</b><span>段视频</span>
          </RouterLink>
        </div>
      </section>

      <!-- 主角与便签 -->
      <section class="mt-14 grid items-center gap-10 md:grid-cols-[1.05fr_1fr] md:gap-16">
        <div data-drop>
          <HeroCollage :avatar="home.profile.avatarUrl || '/uploads/seed/avatar.svg'" :photos="home.photos" />
          <p class="cute mt-4 text-center text-[13px] text-ink-faint">— 主人手机里翻出来的 —</p>
        </div>

        <div class="relative md:pl-10" data-drop>
          <Scribble variant="arrow" class="absolute -top-14 left-0 hidden w-24 rotate-[35deg] text-ink-soft md:block lg:-top-10" />
          <Scribble variant="heart" class="absolute -top-9 left-6 hidden w-10 animate-bob md:block lg:-top-5" />
          <StickyNote :rotate="1.5" class="mx-auto max-w-md !p-7 sm:!p-9">
            <h2 class="cute mb-4 text-[27px] leading-none tracking-wide">关于本喵</h2>
            <dl class="cute grid grid-cols-[auto_1fr] gap-x-4 gap-y-2 text-[17px] leading-relaxed">
              <dt class="whitespace-nowrap text-ink-soft">名字：</dt><dd>{{ home.profile.name || '还没起名字' }}</dd>
              <dt class="whitespace-nowrap text-ink-soft">职业：</dt><dd>{{ home.profile.profession || '待业猫咪' }}</dd>
              <dt class="whitespace-nowrap text-ink-soft">爱好：</dt><dd>{{ home.profile.hobbies || '睡觉' }}</dd>
              <dt class="whitespace-nowrap text-ink-soft">人生目标：</dt><dd>{{ home.profile.lifeGoal || '健康长大' }}</dd>
            </dl>
            <RouterLink to="/about" class="cute mt-4 inline-block text-[14px] text-ink-soft link-hand">了解更多关于本喵 →</RouterLink>
          </StickyNote>
        </div>
      </section>

      <!-- 今日本喵：等照片墙接口回来再放进来。否则会先按首页自带的那几张挑一张，接口回来后又跳成另一张 -->
      <Transition name="fade">
        <div v-if="!photosLoading" class="mt-20" data-drop>
          <TodayCat :photos="allPhotos?.length ? allPhotos : home.photos" :exclude="collageUrls" :sticker="todaySticker" />
        </div>
      </Transition>

      <!-- 最近的小日子 -->
      <section class="mt-20">
        <!-- 标题不换行；窄屏放不下时让链接掉到下一行靠右，而不是挤出纸外 -->
        <div class="mb-6 flex flex-wrap items-end justify-between gap-x-4 gap-y-2">
          <h2 class="section-title"><img src="/stickers/sleep.png" alt="">最近的小日子</h2>
          <RouterLink to="/diary" class="cute link-hand ml-auto shrink-0 text-[15px]">翻看全部日记 →</RouterLink>
        </div>
        <EmptyDoodle v-if="!home.recentDiaries.length" message="日记本还是空白的，等主人写第一篇。" />
        <div v-else class="grid gap-9 sm:grid-cols-2 sm:gap-8">
          <div v-for="(entry, i) in home.recentDiaries" :key="entry.id" data-drop>
            <DiaryCard :entry="entry" :index="i" :sticker="diaryStickers[i]" />
          </div>
        </div>
      </section>

      <!-- 最近的视频：点了直接跳去影院放映 -->
      <section v-if="home.videos?.length" class="mt-20">
        <div class="mb-6 flex flex-wrap items-end justify-between gap-x-4 gap-y-2">
          <h2 class="section-title" style="--marker: var(--color-sage)"><img src="/stickers/laptop.png" alt="">最近的视频</h2>
          <RouterLink to="/videos" class="cute link-hand ml-auto shrink-0 text-[15px]">去猫咪影院 →</RouterLink>
        </div>
        <div class="grid gap-x-7 gap-y-10 sm:grid-cols-2 lg:grid-cols-3">
          <div v-for="(v, i) in home.videos" :key="v.id" :class="{ 'hidden lg:block': i === 2 }" data-drop>
            <VideoCard :video="v" :index="i + 1" compact @play="$router.push({ path: '/videos', query: { v: String(v.id) } })" />
          </div>
        </div>
      </section>

      <!-- 随手拍 -->
      <section v-if="home.photos.length" class="mt-20">
        <div class="mb-6 flex flex-wrap items-end justify-between gap-x-4 gap-y-2">
          <h2 class="section-title" style="--marker: var(--color-rose)"><img src="/stickers/bowtie.png" alt="">随手拍</h2>
          <RouterLink to="/gallery" class="cute link-hand ml-auto shrink-0 text-[15px]">去照片墙 →</RouterLink>
        </div>
        <div class="flex flex-wrap items-start justify-center gap-5 sm:gap-6">
          <!-- 窄屏一行 2 张、中屏一行 4 张，只放 4 张；宽屏一行 5 张 -->
          <div v-for="(photo, i) in snapshots" :key="photo.id" class="w-[44%] sm:w-[22%] lg:w-[17.2%]" :class="{ 'hidden lg:block': i === 4 }" data-drop>
            <PolaroidCard :src="photo.url" :caption="photo.title" :rotation="tilts[(i + 2) % 5]" :ratio="(photo.width && photo.height) ? `${photo.width} / ${photo.height}` : '4 / 3'" />
          </div>
        </div>
      </section>

    </template>
  </div>
</template>
