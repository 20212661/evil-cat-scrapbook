<script setup lang="ts">
/** 和纸胶带：贴在照片、便签角上的装饰。 */
withDefaults(defineProps<{
  tone?: 'rose' | 'sage' | 'kraft' | 'sun'
  width?: number
  rotate?: number
}>(), { tone: 'rose', width: 120, rotate: -6 })
</script>

<template>
  <span
    class="tape"
    :class="`tape-${tone}`"
    aria-hidden="true"
    :style="{ width: `${width}px`, transform: `rotate(${rotate}deg)` }"
  />
</template>
