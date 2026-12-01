<script setup lang="ts">
/** 滚得够远以后，右下角出现一只猫爪，点一下把页面叼回顶部。 */
import { computed } from 'vue'
import { useWindowScroll } from '@vueuse/core'

const { y } = useWindowScroll()
const show = computed(() => y.value > 700)

function toTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
</script>

<template>
  <Transition name="fade">
    <button
      v-if="show"
      type="button"
      class="cute fixed bottom-6 right-5 z-40 flex h-14 w-14 flex-col items-center justify-center rounded-full border-2 border-[var(--color-ink)] bg-[var(--color-sun)] text-[11px] leading-none text-[var(--color-ink)] shadow-[var(--shadow-card)] transition-transform hover:-translate-y-1 hover:rotate-6 active:scale-95 sm:bottom-8 sm:right-8"
      aria-label="回到顶部"
      title="回到顶部"
      @click="toTop"
    >
      <svg viewBox="0 0 32 32" class="mb-0.5 h-6 w-6" fill="currentColor">
        <ellipse cx="16" cy="21" rx="7.5" ry="6.5" />
        <ellipse cx="7" cy="12" rx="3" ry="3.8" />
        <ellipse cx="13" cy="7" rx="3" ry="3.8" />
        <ellipse cx="20" cy="7" rx="3" ry="3.8" />
        <ellipse cx="26" cy="12" rx="3" ry="3.8" />
      </svg>
      顶部
    </button>
  </Transition>
</template>
