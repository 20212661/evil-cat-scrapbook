<script setup lang="ts">
import { useTheme } from '@/composables/useTheme'

const { isNight, toggle } = useTheme()
</script>

<template>
  <button
    type="button"
    class="doodle relative inline-flex h-10 w-10 items-center justify-center rounded-full border-2 border-[var(--color-ink)] bg-[var(--color-card)] text-[var(--color-ink)] shadow-[var(--shadow-card)] transition-transform hover:-rotate-12 hover:scale-110 active:scale-95"
    :aria-label="isNight ? '切换到白天手账' : '切换到夜间手账'"
    :title="isNight ? '天亮了' : '关灯睡觉'"
    @click="toggle"
  >
    <!-- 太阳 -->
    <svg v-if="!isNight" viewBox="0 0 32 32" class="h-6 w-6" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round">
      <circle cx="16" cy="16" r="6" fill="#F4DEA6" />
      <path d="M16 3 L16 7 M16 25 L16 29 M3 16 L7 16 M25 16 L29 16 M7 7 L9.5 9.5 M22.5 22.5 L25 25 M7 25 L9.5 22.5 M22.5 9.5 L25 7" />
    </svg>
    <!-- 月亮 -->
    <svg v-else viewBox="0 0 32 32" class="h-6 w-6" fill="#F4DEA6" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round">
      <path d="M22 4 A12 12 0 1 0 28 20 A9 9 0 0 1 22 4 Z" />
      <circle cx="9" cy="9" r="1" fill="currentColor" stroke="none" />
      <circle cx="6" cy="15" r="1" fill="currentColor" stroke="none" />
    </svg>
  </button>
</template>
