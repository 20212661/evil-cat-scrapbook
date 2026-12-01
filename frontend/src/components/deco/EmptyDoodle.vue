<script setup lang="ts">
/** 列表为空时：一只涂鸦猫配一句趣味提示。 */
withDefaults(defineProps<{ message?: string; variant?: 'sleep' | 'box' | 'sit' | 'carry' }>(), {
  message: '这里还空空的，本喵还没来得及捣蛋。',
  variant: 'sleep',
})
</script>

<template>
  <div class="flex flex-col items-center px-6 py-12 text-center">
    <div class="w-40 text-ink-soft opacity-90 animate-bob">
      <DoodleCat :variant="variant" />
    </div>
    <p class="hand mt-4 text-2xl text-ink-soft">{{ message }}</p>
    <p class="latin text-lg text-ink-faint">nothing here… meow?</p>
    <div v-if="$slots.default" class="mt-6">
      <slot />
    </div>
  </div>
</template>
