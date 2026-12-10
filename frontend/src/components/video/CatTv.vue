<script setup lang="ts">
/**
 * 长着猫耳朵的小电视外框：猫咪影院的放映弹窗、日记详情里的视频都装在这里面，保持同一种样子。
 * 屏幕里放什么由默认插槽决定（<video> 或 B 站播放器）。
 */
withDefaults(defineProps<{ channel?: string | number; soft?: boolean }>(), { channel: '01', soft: false })
</script>

<template>
  <div class="relative pt-[42px]">
    <!-- 猫耳朵：底边压在电视机身后面 -->
    <svg viewBox="0 0 220 56" class="pointer-events-none absolute inset-x-0 top-0 mx-auto block h-[56px] w-[200px] sm:w-[260px]" preserveAspectRatio="none" aria-hidden="true">
      <path d="M6 56 L36 3 L74 56 Z M146 56 L184 3 L214 56 Z" fill="#51423B" stroke="#3B302A" stroke-width="3" stroke-linejoin="round" />
      <path d="M24 54 L37 22 L58 54 Z M162 54 L183 22 L196 54 Z" fill="#DBA3A0" />
    </svg>
    <!-- 电视机身 -->
    <div
      class="relative rounded-[26px] border-[5px] border-[#51423B] bg-[#51423B] p-2 sm:p-3"
      :class="soft ? 'shadow-[var(--shadow-lift)]' : 'shadow-[0_24px_60px_rgba(0,0,0,0.5)]'"
    >
      <div class="overflow-hidden rounded-[16px] bg-black">
        <slot />
      </div>
      <div class="flex items-center justify-between px-3 pb-0.5 pt-2 text-[#E8DCCB]">
        <span class="latin text-[16px] opacity-80">Cat TV · ch.{{ String(channel).padStart(2, '0') }}</span>
        <span class="flex gap-1.5" aria-hidden="true"><i class="block h-2.5 w-2.5 rounded-full bg-[#DBA3A0]" /><i class="block h-2.5 w-2.5 rounded-full bg-[#A8B59A]" /><i class="block h-2.5 w-2.5 rounded-full bg-[#F4DEA6]" /></span>
      </div>
    </div>
  </div>
</template>
