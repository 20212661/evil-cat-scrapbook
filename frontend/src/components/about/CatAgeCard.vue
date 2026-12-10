<script setup lang="ts">
/** 本喵档案：按生日实时算出几岁几个月几天，再算到家第几天、离下个生日还有几天。 */
import { computed } from 'vue'
import { ageParts, dayCountSince, daysToNextBirthday } from '@/utils/age'
import WashiTape from '@/components/deco/WashiTape.vue'
import CornerSticker from '@/components/deco/CornerSticker.vue'

const props = defineProps<{ birthday?: string | null; homeDate?: string | null; name?: string }>()

const age = computed(() => ageParts(props.birthday))
const homeDays = computed(() => dayCountSince(props.homeDate))
const toBirthday = computed(() => daysToNextBirthday(props.birthday))
</script>

<template>
  <div class="relative h-full">
    <WashiTape tone="sun" class="absolute -top-3 left-10 z-[2]" :width="110" :rotate="-6" />
    <CornerSticker :seed="20240315" :salt="9" class="-right-5 -top-8 w-20 sm:w-24" />
    <div class="paper paper-grid relative h-full rounded-md p-6 shadow-[var(--shadow-card)] sm:p-8" style="transform: rotate(-0.8deg)">
      <p class="latin text-[22px] leading-none text-rose-deep">Cat Profile</p>
      <h2 class="cute mt-1 text-[24px] tracking-wide text-ink">本喵档案</h2>

      <template v-if="age">
        <p class="cute mt-5 text-[15px] text-ink-soft">{{ name || '本喵' }}已经在这个世界上待了</p>
        <!-- 数字和单位绑成一组：窄屏放不下时整组换行，不会把「25」和「天」拆到两行 -->
        <p class="hand mt-1 flex flex-wrap items-baseline gap-x-2 text-ink">
          <span v-if="age.years" class="inline-flex items-baseline gap-x-2"><b class="age-num">{{ age.years }}</b><span class="text-[24px]">岁</span></span>
          <span class="inline-flex items-baseline gap-x-2"><b class="age-num">{{ age.months }}</b><span class="text-[24px]">个月</span></span>
          <span class="inline-flex items-baseline gap-x-2"><b class="age-num">{{ age.days }}</b><span class="text-[24px]">天</span></span>
        </p>
      </template>
      <p v-else class="cute mt-5 text-[15px] text-ink-soft">主人还没填本喵的生日，年龄是个谜。</p>

      <div class="mt-6 flex flex-wrap gap-4">
        <div v-if="homeDays" class="stat-stamp" style="--rot: -3deg">
          <b>{{ homeDays }}</b><span>到家天数</span>
        </div>
        <div v-if="toBirthday !== null" class="stat-stamp" style="--rot: 2.5deg; --stamp-color: var(--color-sage-deep)">
          <template v-if="toBirthday === 0"><b>🎂</b><span>今天是本喵生日！</span></template>
          <template v-else><b>{{ toBirthday }}</b><span>天后过生日</span></template>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.age-num {
  font-weight: normal;
  font-size: 64px;
  line-height: 1;
  color: var(--color-rose-deep);
}
@media (max-width: 639px) {
  .age-num { font-size: 52px; }
}
</style>
