<script setup lang="ts">
/**
 * 桌面上的小摆设：只在宽屏的纸张两侧出现（咖啡渍、铅笔、一串猫爪印、散落的贴纸），
 * 让大面积的牛皮纸桌面不那么空。纯装饰，不响应鼠标。
 */
</script>

<template>
  <div class="pointer-events-none fixed inset-0 z-0 hidden overflow-hidden xl:block" aria-hidden="true">
    <!-- 咖啡杯印 -->
    <svg viewBox="0 0 120 120" class="absolute bottom-[32%] left-[3%] w-32 opacity-25" fill="none" stroke="var(--color-kraft-deep)">
      <circle cx="60" cy="60" r="44" stroke-width="7" stroke-dasharray="210 18 40 9" />
      <circle cx="60" cy="60" r="38" stroke-width="1.5" opacity=".6" />
    </svg>

    <!-- 一支铅笔 -->
    <svg viewBox="0 0 220 30" class="absolute right-[2.5%] top-[30%] w-48 rotate-[62deg] drop-shadow-[2px_4px_3px_rgba(60,45,30,0.25)]">
      <rect x="20" y="6" width="160" height="18" rx="2" fill="#E6C978" />
      <rect x="20" y="6" width="160" height="6" fill="#F4DEA6" />
      <rect x="170" y="5" width="22" height="20" rx="2" fill="#B8B1A6" />
      <rect x="192" y="5" width="22" height="20" rx="5" fill="#DBA3A0" />
      <path d="M20 6 L0 15 L20 24 Z" fill="#E9D3B0" />
      <path d="M6 12.4 L0 15 L6 17.6 Z" fill="#51423B" />
    </svg>

    <!-- 猫爪印走过桌面 -->
    <div class="absolute left-[4%] top-[18%] flex flex-col gap-7 opacity-[0.18]">
      <svg v-for="i in 5" :key="i" viewBox="0 0 32 32" class="h-7 w-7 text-ink" :style="{ transform: `translateX(${i % 2 ? 0 : 26}px) rotate(${i % 2 ? -18 : 14}deg)` }" fill="currentColor">
        <ellipse cx="16" cy="21" rx="7.5" ry="6.5" />
        <ellipse cx="7" cy="12" rx="3" ry="3.8" />
        <ellipse cx="13" cy="7" rx="3" ry="3.8" />
        <ellipse cx="20" cy="7" rx="3" ry="3.8" />
        <ellipse cx="26" cy="12" rx="3" ry="3.8" />
      </svg>
    </div>

    <!-- 散落的贴纸 -->
    <img src="/stickers/fish.png" alt="" class="absolute bottom-[18%] right-[4%] w-24 rotate-[-14deg] opacity-80 drop-shadow-[1px_3px_2px_rgba(60,45,30,0.25)]">
    <img src="/stickers/shine.png" alt="" class="absolute left-[6%] top-[62%] w-20 rotate-12 opacity-80">
  </div>
</template>
