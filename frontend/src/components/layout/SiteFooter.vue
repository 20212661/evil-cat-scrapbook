<script setup lang="ts">
import PawIcon from '@/components/deco/PawIcon.vue'
</script>

<template>
  <footer class="relative z-[1] mx-auto mt-12 w-full max-w-6xl px-6 text-center">
    <div class="dash-rule mx-auto mb-5 w-48" />
    <p class="hand text-[19px] text-ink-soft [text-wrap:balance] sm:text-[22px]">世界很大，但本喵的小日子也很重要。</p>
    <p class="latin mt-1 text-lg text-ink-faint">Made with love &amp; paw prints.</p>
    <div class="cute mt-4 flex items-center justify-center gap-4 text-[13px] text-ink-faint">
      <span class="inline-flex items-center gap-1"><PawIcon class="h-3.5 w-3.5" /> 邪恶小猫咪的手账</span>
      <RouterLink to="/admin" class="link-hand">主人入口</RouterLink>
    </div>
  </footer>
</template>
