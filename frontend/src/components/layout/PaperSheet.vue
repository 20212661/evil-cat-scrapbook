<script setup lang="ts">
/**
 * 手账本的主纸张：带颗粒纹理、左侧线圈装订。
 * #edge 插槽放在纸张上沿外侧（bottom: 100%），给"探出头"之类的装饰用。
 */
withDefaults(defineProps<{ tight?: boolean }>(), { tight: false })
</script>

<template>
  <div class="paper relative rounded-md shadow-sheet" :class="tight ? 'pb-10' : 'pb-14'">
    <div class="pointer-events-none absolute -left-5 bottom-6 top-6 z-[1] hidden w-9 flex-col justify-between sm:flex" aria-hidden="true">
      <span v-for="i in 20" :key="i" class="relative block h-3 w-9">
        <!-- 打孔 -->
        <span class="absolute left-4 top-1/2 h-3 w-3 -translate-y-1/2 rounded-full bg-[var(--color-desk)] shadow-[inset_0_1px_2px_rgba(0,0,0,0.35)]" />
        <!-- 线圈 -->
        <span class="absolute left-0 top-1/2 h-3.5 w-6 -translate-y-1/2 rounded-full border-2 border-[var(--color-ink-faint)] opacity-70" />
      </span>
    </div>
    <div class="relative z-[2]">
      <slot name="edge" />
    </div>
    <div class="relative px-6 pb-2 pt-8 sm:px-12 sm:pt-10" :class="tight ? 'sm:pt-8' : ''">
      <slot />
    </div>
  </div>
</template>
