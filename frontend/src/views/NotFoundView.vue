<script setup lang="ts">
import DoodleCat from '@/components/deco/DoodleCat.vue'
</script>

<template>
  <div class="flex flex-col items-center py-8 text-center">
    <div class="w-60 text-ink sm:w-72">
      <DoodleCat variant="carry" />
    </div>
    <h1 class="hand mt-4 text-[44px] leading-tight text-ink sm:text-[60px]">404 · 页面被叼走了</h1>
    <p class="hand mt-2 text-2xl text-ink-soft">邪恶小猫咪把这一页叼去垫窝了。</p>
    <p class="latin mt-1 text-xl text-ink-faint">the little evil cat ran off with this page…</p>
    <RouterLink to="/" class="btn-hand mt-8">回首页找它算账</RouterLink>
    <img src="/stickers/king.png" alt="" class="mt-8 w-24 rotate-12 drop-shadow-[1px_2px_0_rgba(81,66,59,0.15)]">
  </div>
</template>
