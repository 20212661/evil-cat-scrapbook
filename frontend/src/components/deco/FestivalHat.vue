<script setup lang="ts">
/** 节日小帽子：生日 / 元旦戴尖尖的派对帽，春节 / 圣诞戴毛线帽。放在猫咪头顶，由外层负责定位。 */
import type { Festival } from '@/composables/useFestival'

defineProps<{ festival: Festival }>()
</script>

<template>
  <svg viewBox="0 0 40 44" class="block h-full w-full overflow-visible" fill="none" stroke="#51423B" stroke-width="2.2" stroke-linejoin="round" stroke-linecap="round" aria-hidden="true">
    <!-- 派对帽 -->
    <template v-if="festival === 'birthday' || festival === 'newyear'">
      <path d="M6 40 L20 6 L34 40 Z" :fill="festival === 'birthday' ? '#F2A7B3' : '#F4D27A'" />
      <path d="M11 28 L27 34 M14 19 L24 23" :stroke="festival === 'birthday' ? '#FFFDF8' : '#D9534F'" stroke-width="3" />
      <path d="M4 40 Q20 46 36 40" stroke-width="2.6" />
      <circle cx="20" cy="5" r="4.5" :fill="festival === 'birthday' ? '#A8B59A' : '#D9534F'" />
    </template>
    <!-- 毛线帽 -->
    <template v-else>
      <path d="M5 38 Q4 16 20 12 Q34 10 38 22 Q40 28 33 26 Q30 24 32 38 Z" fill="#D9534F" />
      <rect x="3" y="34" width="32" height="8" rx="4" :fill="festival === 'christmas' ? '#FFFDF8' : '#F4D27A'" />
      <circle cx="35" cy="24" r="5" :fill="festival === 'christmas' ? '#FFFDF8' : '#F4D27A'" />
    </template>
  </svg>
</template>
