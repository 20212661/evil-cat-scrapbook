<script setup lang="ts">
/**
 * 手绘小涂鸦：心 / 星 / 闪光 / 箭头 / 下划线，用来给标题和卡片加点"手账感"。
 */
withDefaults(defineProps<{ variant?: 'heart' | 'star' | 'sparkle' | 'arrow' | 'underline' | 'spiral' }>(), { variant: 'heart' })
</script>

<template>
  <svg viewBox="0 0 64 64" class="doodle block h-auto" fill="none" stroke="currentColor" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
    <template v-if="variant === 'heart'">
      <path d="M32,54 C10,40 4,24 14,16 C22,10 30,16 32,24 C34,16 42,10 50,16 C60,24 54,40 32,54 Z" fill="var(--color-rose)" fill-opacity="0.55" />
    </template>
    <template v-else-if="variant === 'star'">
      <path d="M32,6 L38,24 L58,24 L42,36 L48,56 L32,44 L16,56 L22,36 L6,24 L26,24 Z" fill="var(--color-sun)" fill-opacity="0.8" />
    </template>
    <template v-else-if="variant === 'sparkle'">
      <path d="M32,6 L34,26 L54,32 L34,38 L32,58 L30,38 L10,32 L30,26 Z" fill="var(--color-sun)" />
    </template>
    <template v-else-if="variant === 'arrow'">
      <path d="M6,44 Q30,6 58,30" stroke-dasharray="5 7" />
      <path d="M46,22 L59,31 L48,42" />
    </template>
    <template v-else-if="variant === 'underline'">
      <path d="M4,32 Q18,26 32,32 T60,32" stroke="var(--color-rose-deep)" />
      <path d="M10,40 Q24,36 38,40" stroke="var(--color-rose-deep)" opacity="0.6" />
    </template>
    <template v-else>
      <path d="M32,32 m0,-2 a2,2 0 1 1 -2,2 a4,4 0 1 1 4,-4 a7,7 0 1 1 -7,7 a11,11 0 1 1 11,-11 a16,16 0 1 1 -16,16" />
    </template>
  </svg>
</template>
