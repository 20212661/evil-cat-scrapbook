<script setup lang="ts">
import { nextTick, onMounted, watch } from 'vue'
import gsap from 'gsap'
import { publicApi } from '@/api/public'
import { useAsync } from '@/composables/useAsync'
import PolaroidCard from '@/components/photo/PolaroidCard.vue'
import DiaryCard from '@/components/diary/DiaryCard.vue'
import StickyNote from '@/components/deco/StickyNote.vue'
import WashiTape from '@/components/deco/WashiTape.vue'
import Scribble from '@/components/deco/Scribble.vue'
import EmptyDoodle from '@/components/deco/EmptyDoodle.vue'

const { data: home, loading, error } = useAsync(() => publicApi.home())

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
    <div v-if="loading && !home" class="space-y-8">
      <div class="shimmer mx-auto h-12 w-64 rounded" />
      <div class="shimmer mx-auto h-72 max-w-xl rounded" />
    </div>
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
        <p v-if="home.stats" class="cute mt-2 text-[13px] text-ink-faint">
          已经记下 {{ home.stats.diaryCount }} 篇日记、{{ home.stats.photoCount }} 张照片、{{ home.stats.memoryCount }} 个值得纪念的日子
        </p>
      </section>

      <!-- 主角与便签 -->
      <section class="mt-12 grid items-center gap-10 md:grid-cols-[1.05fr_1fr] md:gap-16">
        <div class="mx-auto w-full max-w-[400px]" data-drop>
          <div class="relative">
            <WashiTape tone="sage" class="absolute -top-4 left-8 z-[3]" :width="110" :rotate="-8" />
            <WashiTape tone="rose" class="absolute -bottom-4 -right-3 z-[3] hidden sm:inline-block" :width="86" :rotate="12" />
            <PolaroidCard
              :src="home.profile.avatarUrl || '/uploads/seed/avatar.svg'"
              alt="这就是本喵"
              caption="这就是本喵！"
              :rotation="-3"
              ratio="1 / 1"
              eager
            />
          </div>
          <p class="cute mt-5 text-center text-[13px] text-ink-faint">— 主人偷拍的照片 —</p>
        </div>

        <div class="relative md:pl-10" data-drop>
          <Scribble variant="arrow" class="absolute -top-14 left-0 hidden w-24 rotate-[35deg] text-ink-soft md:block lg:-top-10" />
          <Scribble variant="heart" class="absolute -top-9 left-6 hidden w-10 animate-bob md:block lg:-top-5" />
          <StickyNote :rotate="1.5" class="mx-auto max-w-md !p-6 sm:!p-7">
            <h2 class="hand mb-3 text-[28px] leading-none">关于本喵</h2>
            <dl class="cute grid grid-cols-[auto_1fr] gap-x-4 gap-y-1.5 text-[16px] leading-relaxed">
              <dt class="whitespace-nowrap text-ink-soft">名字：</dt><dd>{{ home.profile.name || '还没起名字' }}</dd>
              <dt class="whitespace-nowrap text-ink-soft">职业：</dt><dd>{{ home.profile.profession || '待业猫咪' }}</dd>
              <dt class="whitespace-nowrap text-ink-soft">爱好：</dt><dd>{{ home.profile.hobbies || '睡觉' }}</dd>
              <dt class="whitespace-nowrap text-ink-soft">人生目标：</dt><dd>{{ home.profile.lifeGoal || '健康长大' }}</dd>
            </dl>
            <RouterLink to="/about" class="cute mt-4 inline-block text-[14px] text-ink-soft link-hand">了解更多关于本喵 →</RouterLink>
          </StickyNote>
        </div>
      </section>

      <!-- 最近的小日子 -->
      <section class="mt-16">
        <div class="mb-6 flex items-end justify-between gap-4">
          <h2 class="hand text-[32px] leading-none text-ink">最近的小日子</h2>
          <RouterLink to="/diary" class="cute link-hand shrink-0 text-[15px]">翻看全部日记 →</RouterLink>
        </div>
        <EmptyDoodle v-if="!home.recentDiaries.length" message="日记本还是空白的，等主人写第一篇。" />
        <div v-else class="grid gap-9 sm:grid-cols-2 sm:gap-8">
          <div v-for="(entry, i) in home.recentDiaries" :key="entry.id" data-drop>
            <DiaryCard :entry="entry" :index="i" />
          </div>
        </div>
      </section>

      <!-- 随手拍 -->
      <section v-if="home.photos.length" class="mt-16">
        <div class="mb-6 flex items-end justify-between gap-4">
          <h2 class="hand text-[32px] leading-none text-ink">随手拍</h2>
          <RouterLink to="/gallery" class="cute link-hand shrink-0 text-[15px]">去照片墙 →</RouterLink>
        </div>
        <div class="flex flex-wrap items-start justify-center gap-5 sm:gap-6">
          <div v-for="(photo, i) in home.photos.slice(0, 5)" :key="photo.id" class="w-[44%] sm:w-[30%] lg:w-[17.2%]" data-drop>
            <PolaroidCard :src="photo.url" :caption="photo.title" :rotation="tilts[(i + 2) % 5]" :ratio="(photo.width && photo.height) ? `${photo.width} / ${photo.height}` : '4 / 3'" />
          </div>
        </div>
      </section>

      <section class="mt-16 text-center" data-drop>
        <Scribble variant="spiral" class="mx-auto mb-2 w-10 text-ink-faint" />
        <p class="hand text-2xl italic text-ink-soft">世界很大，但本喵的小日子也很重要。</p>
        <p class="latin mt-1 text-lg text-ink-faint">Made with love &amp; paw prints.</p>
      </section>
    </template>
  </div>
</template>
