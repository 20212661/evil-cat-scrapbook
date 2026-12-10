<script setup lang="ts">
/**
 * 首页顶部的照片拼贴：本喵的头像当主角，再错落叠上 3 张照片墙里的照片，像随手贴在手账上的一角。
 * 照片少于 3 张时只放头像一张大拍立得（和以前一样）。点照片和其他拍立得一样可以翻到背面。
 */
import { computed } from 'vue'
import type { Photo } from '@/api/types'
import PolaroidCard from '@/components/photo/PolaroidCard.vue'
import WashiTape from '@/components/deco/WashiTape.vue'
import { AVATAR_CAPTION, pickCollagePhotos } from '@/utils/collage'

const props = defineProps<{ avatar: string; photos: Photo[] }>()

// 头像以外挑 3 张（跳过和头像同名的照片，挑法见 utils/collage）
const picks = computed(() => pickCollagePhotos(props.avatar, props.photos))
const enough = computed(() => picks.value.length >= 3)

// 每个位置：左/上（占容器宽度的百分比）、宽度、角度、图片比例、叠放顺序、胶带
// 容器高 = 宽 × 1.15；头像占左上，其余三张沿右边和下边排开，只在边角上轻轻叠一点，不挡住字
const SLOTS = [
  { left: 57, top: 1, width: 41, rot: 5, ratio: '4 / 3', z: 1, tape: 'sun' as const },
  { left: 59, top: 38, width: 39, rot: -3.5, ratio: '1 / 1', z: 3, tape: 'rose' as const },
  { left: 16, top: 64, width: 42, rot: 4, ratio: '4 / 3', z: 4, tape: 'kraft' as const },
]
</script>

<template>
  <!-- 拍立得底部留白是固定像素，最下面那张会伸出按比例算的高度，底下多留 3rem 给它 -->
  <div v-if="enough" class="relative mx-auto mb-12 aspect-[20/26] w-full max-w-[520px] lg:aspect-[20/23]">
    <!-- 主角：头像 -->
    <div class="absolute left-[1%] top-[4%] z-[2] w-[54%]">
      <WashiTape tone="sage" class="absolute -top-3 left-6 z-[5]" :width="96" :rotate="-8" />
      <PolaroidCard :src="avatar" alt="这就是本喵" :caption="AVATAR_CAPTION" :rotation="-4" ratio="1 / 1" eager class="!block" />
    </div>
    <div
      v-for="(p, i) in picks"
      :key="p.id"
      class="absolute"
      :style="{ left: `${SLOTS[i].left}%`, top: `${SLOTS[i].top}%`, width: `${SLOTS[i].width}%`, zIndex: SLOTS[i].z }"
    >
      <WashiTape :tone="SLOTS[i].tape" class="absolute -top-3 left-1/2 z-[5] -translate-x-1/2" :width="72" :rotate="i % 2 ? 6 : -5" />
      <PolaroidCard
        :src="p.url"
        :caption="p.title"
        :back-note="p.backNote"
        :rotation="SLOTS[i].rot"
        :ratio="SLOTS[i].ratio"
        class="!block"
      />
    </div>
  </div>

  <!-- 照片不够拼的时候：一张大拍立得 -->
  <div v-else class="relative mx-auto w-full max-w-[400px]">
    <WashiTape tone="sage" class="absolute -top-4 left-8 z-[3]" :width="110" :rotate="-8" />
    <WashiTape tone="rose" class="absolute -bottom-4 -right-3 z-[3] hidden sm:inline-block" :width="86" :rotate="12" />
    <PolaroidCard :src="avatar" alt="这就是本喵" :caption="AVATAR_CAPTION" :rotation="-3" ratio="1 / 1" eager />
  </div>
</template>
