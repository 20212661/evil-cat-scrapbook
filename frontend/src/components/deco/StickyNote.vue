<script setup lang="ts">
/** 便签：默认淡黄色，可换成豆沙粉 / 鼠尾草绿 / 纸白，可带横线。 */
withDefaults(defineProps<{
  tone?: 'sun' | 'rose' | 'sage' | 'card'
  rotate?: number
  lined?: boolean
}>(), { tone: 'sun', rotate: -1.5, lined: false })
</script>

<template>
  <div
    class="note p-5"
    :class="[`note-${tone}`, { 'note-lined': lined }]"
    :style="{ transform: `rotate(${rotate}deg)` }"
  >
    <slot />
  </div>
</template>
