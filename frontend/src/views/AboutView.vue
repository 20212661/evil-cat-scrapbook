<script setup lang="ts">
import { computed } from 'vue'
import { publicApi } from '@/api/public'
import { useAsync } from '@/composables/useAsync'
import { splitTags } from '@/utils/format'
import PageHeading from '@/components/PageHeading.vue'
import StickyNote from '@/components/deco/StickyNote.vue'
import WashiTape from '@/components/deco/WashiTape.vue'
import DoodleCat from '@/components/deco/DoodleCat.vue'
import LoadingCat from '@/components/deco/LoadingCat.vue'
import EmptyDoodle from '@/components/deco/EmptyDoodle.vue'
import CatAgeCard from '@/components/about/CatAgeCard.vue'
import PhotoBoothStrip from '@/components/about/PhotoBoothStrip.vue'

const { data: profile, loading } = useAsync(() => publicApi.profile())
// 本喵档案：到家的日子取纪念册里「第一次到家」那一条；大头贴从照片墙里挑
const { data: memories } = useAsync(() => publicApi.memories())
const { data: photos } = useAsync(() => publicApi.photos())
const homeDate = computed(() => memories.value?.find((m) => m.milestoneType === 'first_home')?.memoryDate ?? null)

const tones = ['rose', 'sage', 'sun', 'kraft'] as const
</script>

<template>
  <div>
    <PageHeading title="关于本喵" latin="About Me" />

    <LoadingCat v-if="loading && !profile" />
    <EmptyDoodle v-else-if="!profile?.name" message="主人还没填资料，本喵暂时是个神秘猫。" variant="sit" />
    <div v-else-if="profile" class="grid gap-10 md:grid-cols-[minmax(260px,330px)_1fr] md:gap-12">
      <!-- 身份证 -->
      <div class="relative self-start" style="transform: rotate(-2deg)">
        <WashiTape tone="sage" class="absolute -top-4 left-1/2 z-[2] -translate-x-1/2" :width="120" />
        <div class="relative overflow-hidden rounded-lg p-6 shadow-[var(--shadow-card)]" style="background: var(--color-photo-back); color: var(--color-photo-ink)">
          <div class="flex items-baseline justify-between">
            <p class="latin text-[26px] leading-none">Cat ID Card</p>
            <p class="cute text-[11px] opacity-70">NO. {{ String(profile.id ?? 1).padStart(6, '0') }}</p>
          </div>
          <p class="cute mt-1 text-[13px] font-bold tracking-[0.3em] opacity-80">猫 咪 身 份 证</p>
          <div class="mt-5 flex gap-5">
            <img
              :src="profile.avatarUrl || '/uploads/seed/avatar.svg'"
              :alt="profile.name"
              class="h-32 w-32 shrink-0 rounded-md border-4 border-[rgba(255,253,248,0.9)] object-cover shadow"
            >
            <dl class="cute min-w-0 flex-1 text-[15px] leading-6">
              <dt class="opacity-60">名字</dt><dd class="hand text-[26px] leading-tight">{{ profile.name }}</dd>
              <dt class="mt-2 opacity-60">英文</dt><dd class="latin text-[20px] leading-tight">{{ profile.englishName || '—' }}</dd>
              <dt class="mt-2 opacity-60">生日</dt><dd>{{ profile.birthday || '保密' }}</dd>
            </dl>
          </div>
          <dl class="cute mt-5 grid grid-cols-[4em_1fr] gap-x-3 gap-y-1 border-t border-dotted border-[rgba(81,66,59,0.35)] pt-4 text-[15px]">
            <dt class="opacity-60">职业</dt><dd>{{ profile.profession || '—' }}</dd>
            <dt class="opacity-60">爱好</dt><dd>{{ profile.hobbies || '—' }}</dd>
            <dt class="opacity-60">口头禅</dt><dd class="hand text-[20px] leading-tight">“{{ profile.catchphrase || '喵' }}”</dd>
            <dt class="opacity-60">目标</dt><dd>{{ profile.lifeGoal || '—' }}</dd>
          </dl>
          <div class="mt-5 flex flex-wrap gap-2">
            <span v-for="tag in splitTags(profile.personalityTags)" :key="tag" class="cute rounded-full border-2 border-[var(--color-rose-deep)] px-3 py-1 text-[13px] text-[var(--color-rose-deep)]" style="transform: rotate(-2deg)">
              {{ tag }}
            </span>
          </div>
          <div class="mt-6 flex items-end justify-between">
            <span class="hand text-[18px] opacity-70">已接种疫苗 · 已驱虫 · 未绝育（本喵拒绝）</span>
            <span class="stamp !rotate-[-12deg] text-[22px]">本喵认证</span>
          </div>
        </div>
      </div>

      <!-- 自我介绍 / 喜欢 / 害怕 -->
      <div>
        <div class="relative">
          <WashiTape tone="rose" class="absolute -top-3 right-10 z-[2]" :width="90" :rotate="8" />
          <StickyNote tone="card" :rotate="0.6" lined class="!p-6 sm:!p-7">
            <h2 class="cute mb-2 text-[24px] tracking-wide">自我介绍</h2>
            <p class="cute text-[17px] leading-[1.9rem]">
              {{ profile.bio || '主人还没写自我介绍。总之是一只好猫。' }}
            </p>
          </StickyNote>
        </div>

        <div class="mt-8 grid gap-6 sm:grid-cols-2">
          <StickyNote :tone="tones[0]" :rotate="-2" class="!text-[#3B2A26]">
            <h3 class="cute mb-2 flex items-center gap-2 text-[21px] tracking-wide">
              <span class="text-[20px]">♥</span> 喜欢
            </h3>
            <ul class="cute space-y-1 text-[16px] leading-relaxed">
              <li v-for="t in splitTags(profile.favoriteThings)" :key="t">· {{ t }}</li>
              <li v-if="!splitTags(profile.favoriteThings).length">· 待补充</li>
            </ul>
          </StickyNote>
          <StickyNote :tone="tones[1]" :rotate="1.8" class="!text-[#23301F]">
            <h3 class="cute mb-2 flex items-center gap-2 text-[21px] tracking-wide">
              <span class="text-[20px]">!</span> 害怕
            </h3>
            <ul class="cute space-y-1 text-[16px] leading-relaxed">
              <li v-for="t in splitTags(profile.fearThings)" :key="t">· {{ t }}</li>
              <li v-if="!splitTags(profile.fearThings).length">· 本喵天不怕地不怕</li>
            </ul>
          </StickyNote>
        </div>

        <div class="mt-8 flex items-end gap-4">
          <div class="w-32 shrink-0 text-ink-soft animate-bob sm:w-36">
            <DoodleCat variant="sit" />
          </div>
          <div class="relative max-w-sm flex-1 rounded-2xl rounded-bl-sm bg-[var(--color-card)] p-5 shadow-[var(--shadow-card)]" style="transform: rotate(0.6deg)">
            <p class="hand text-[24px] leading-snug text-ink">“{{ profile.catchphrase || '喵？' }}”</p>
            <p class="cute mt-1 text-[12px] text-ink-faint">—— {{ profile.name }} 的口头禅</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 本喵档案：实时年龄 + 大头贴照片条 -->
    <section v-if="profile?.name" class="mt-16 grid items-center gap-12 lg:grid-cols-[minmax(0,1fr)_minmax(0,1.3fr)]">
      <CatAgeCard :birthday="profile.birthday" :home-date="homeDate" :name="profile.name" />
      <PhotoBoothStrip v-if="photos?.length" :photos="photos" />
    </section>
  </div>
</template>
