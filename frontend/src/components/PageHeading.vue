<script setup lang="ts">
/** 页面标题：手写体大标题 + 英文手写副标题 + 一段说明。 */
defineProps<{ title: string; latin?: string; desc?: string }>()
</script>

<template>
  <header class="relative mb-8 sm:mb-10">
    <Scribble variant="underline" class="absolute -top-3 right-0 w-16 rotate-12 text-rose-deep opacity-80 sm:right-4" />
    <h1 class="hand relative z-[1] text-[42px] leading-tight text-ink sm:text-[54px]">{{ title }}</h1>
    <p v-if="latin" class="latin -mt-1 text-2xl text-rose-deep">{{ latin }}</p>
    <p v-if="desc" class="cute mt-3 max-w-2xl text-[16px] leading-relaxed text-ink-soft">{{ desc }}</p>
    <div class="dash-rule mt-6 w-full max-w-xs opacity-80" aria-hidden="true" />
  </header>
</template>
