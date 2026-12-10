<script setup lang="ts">
/** 加载中：一只小猫追着毛线球跑。替代原来灰色的闪烁占位块。 */
withDefaults(defineProps<{ text?: string }>(), { text: '本喵正在翻找…' })
</script>

<template>
  <div class="flex flex-col items-center justify-center py-16" role="status" aria-live="polite">
    <div class="relative h-[110px] w-[260px] overflow-hidden">
      <!-- 地面 -->
      <div class="absolute inset-x-4 bottom-3 border-b-2 border-dashed border-[var(--color-line)]" />
      <!-- 毛线球 -->
      <div class="loading-yarn absolute bottom-3 left-0 h-9 w-9">
        <svg viewBox="0 0 40 40" class="h-full w-full" fill="none" stroke="var(--color-ink)" stroke-width="2.4" stroke-linecap="round">
          <circle cx="20" cy="20" r="17" fill="#DBA3A0" />
          <path d="M6 14 Q20 22 34 12 M5 22 Q20 30 35 20 M10 31 Q22 36 31 29 M14 5 Q10 20 16 36 M24 4 Q30 20 25 37" opacity=".7" />
        </svg>
      </div>
      <!-- 小猫 -->
      <div class="loading-cat absolute bottom-3 left-0 w-[76px]">
        <svg viewBox="0 0 100 70" class="doodle w-full" fill="var(--cat-white)" stroke="var(--cat-line)" stroke-width="3" stroke-linecap="round" stroke-linejoin="round">
          <defs><clipPath id="loading-cat-head"><path d="M60 34 Q56 16 70 14 L68 4 L78 12 Q82 11 86 12 L94 4 L92 14 Q100 20 98 32 Q94 42 78 42 Q62 42 60 34 Z" /></clipPath><clipPath id="loading-cat-body"><ellipse cx="40" cy="40" rx="24" ry="13" /></clipPath></defs>
          <g class="loading-tail"><path d="M18 38 Q4 34 6 18" fill="none" stroke-width="7" /><path d="M18 38 Q4 34 6 18" fill="none" stroke="var(--cat-orange)" stroke-width="3.2" /></g>
          <path class="loading-leg-a" d="M28 48 L24 64 M52 48 L58 64" fill="none" />
          <path class="loading-leg-b" d="M36 50 L36 64 M46 50 L48 64" fill="none" />
          <ellipse cx="40" cy="40" rx="24" ry="13" stroke="none" />
          <ellipse clip-path="url(#loading-cat-body)" cx="30" cy="32" rx="16" ry="10" fill="var(--cat-orange)" stroke="none" />
          <ellipse cx="40" cy="40" rx="24" ry="13" fill="none" />
          <path d="M60 34 Q56 16 70 14 L68 4 L78 12 Q82 11 86 12 L94 4 L92 14 Q100 20 98 32 Q94 42 78 42 Q62 42 60 34 Z" stroke="none" />
          <ellipse clip-path="url(#loading-cat-head)" cx="80" cy="13" rx="26" ry="10" fill="var(--cat-orange)" stroke="none" />
          <path d="M72 8 L74 12 L77 11 Z M92 8 L88 11 L91 12 Z" fill="var(--cat-pink)" stroke="none" />
          <path d="M60 34 Q56 16 70 14 L68 4 L78 12 Q82 11 86 12 L94 4 L92 14 Q100 20 98 32 Q94 42 78 42 Q62 42 60 34 Z" fill="none" />
          <circle cx="74" cy="26" r="2.3" fill="var(--cat-line)" stroke="none" />
          <circle cx="86" cy="26" r="2.3" fill="var(--cat-line)" stroke="none" />
          <path d="M78 32 Q80 34.5 82 32" fill="none" stroke-width="2" />
        </svg>
      </div>
    </div>
    <p class="cute mt-3 text-[15px] text-ink-soft">{{ text }}</p>
  </div>
</template>

<style scoped>
.loading-yarn { animation: yarn-roll 2.4s linear infinite; }
.loading-yarn svg { animation: yarn-spin 0.8s linear infinite; }
.loading-cat { animation: cat-run 2.4s linear infinite; }
.loading-cat svg { animation: cat-bounce 0.4s ease-in-out infinite; }
.loading-tail { transform-origin: 18px 38px; animation: tail-wag 0.4s ease-in-out infinite alternate; }
.loading-leg-a { animation: legs 0.4s steps(2) infinite; }
.loading-leg-b { animation: legs 0.4s steps(2) infinite reverse; }
@keyframes yarn-roll { from { transform: translateX(80px); } to { transform: translateX(300px); } }
@keyframes yarn-spin { to { transform: rotate(360deg); } }
@keyframes cat-run { from { transform: translateX(-90px); } to { transform: translateX(150px); } }
@keyframes cat-bounce { 50% { transform: translateY(-4px); } }
@keyframes tail-wag { from { transform: rotate(-12deg); } to { transform: rotate(14deg); } }
@keyframes legs { 50% { opacity: 0; } }
@media (prefers-reduced-motion: reduce) {
  .loading-yarn { transform: translateX(170px); }
  .loading-cat { transform: translateX(60px); }
}
</style>
