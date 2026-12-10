<script setup lang="ts">
/** 一封信：按 letterStyle 用不同纸张呈现 —— 信纸 / 明信片 / 便签。 */
import { computed } from 'vue'
import type { GuestbookMessage } from '@/api/types'
import { formatDateTime } from '@/utils/format'
import WashiTape from '@/components/deco/WashiTape.vue'
import PawIcon from '@/components/deco/PawIcon.vue'
import CornerSticker from '@/components/deco/CornerSticker.vue'
import { stickerFor, type StickerPick } from '@/constants/stickers'

/** sticker：信箱页统一分配好的贴纸（null = 这封不贴）；不传时偶数编号的信贴一张 */
const props = withDefaults(defineProps<{ message: GuestbookMessage; avatarUrl?: string; sticker?: StickerPick | null }>(), { avatarUrl: undefined, sticker: undefined })
// 隔一封贴一张表情包，太多会挡字
const pick = computed<StickerPick | null>(() => {
  if (props.sticker !== undefined) return props.sticker
  return props.message.id && props.message.id % 2 === 0 ? stickerFor(props.message.id, 11) : null
})
const showSticker = computed(() => !!pick.value)

const style = computed(() =>
  ['letter', 'postcard', 'note'].includes(props.message.letterStyle) ? props.message.letterStyle : 'letter',
)
</script>

<template>
  <!-- 信纸 -->
  <article v-if="style === 'letter'" class="relative rotate-[-0.6deg] bg-[var(--color-card)] p-5 shadow-[var(--shadow-card)] sm:p-6" style="color: #51423B">
    <CornerSticker v-if="pick" :pick="pick" class="-bottom-6 -left-5 w-16 sm:w-20" />
    <WashiTape tone="sun" class="absolute -top-3 left-8" :width="80" :rotate="-6" />
    <span class="latin absolute right-4 top-3 text-[17px] opacity-60">{{ formatDateTime(message.createdAt) }}</span>
    <p class="cute paper-lined whitespace-pre-wrap pr-2 pt-1 text-[15px] leading-[1.9rem]">{{ message.content }}</p>
    <p class="hand mt-3 text-right text-[20px]">—— {{ message.nickname }}</p>
    <!-- 贴纸占着左下角，有回复时把回复往右让一让，别盖住头像和气泡 -->
    <div v-if="message.reply" class="mt-3 flex items-end gap-2 border-t border-dotted border-[rgba(81,66,59,0.3)] pt-3" :class="{ 'pl-14': showSticker }">
      <img v-if="avatarUrl" :src="avatarUrl" alt="" class="h-9 w-9 shrink-0 rounded-full border-2 border-white object-cover">
      <PawIcon v-else class="h-5 w-5 shrink-0 -rotate-12 text-[#C48481]" />
      <p class="hand rounded-2xl rounded-bl-sm bg-[var(--color-paper-deep)] px-4 py-2 text-[17px] leading-snug" style="background: #EFE7DC">
        {{ message.reply }}
      </p>
    </div>
  </article>

  <!-- 明信片 -->
  <article v-else-if="style === 'postcard'" class="relative rotate-[0.8deg] p-5 shadow-[var(--shadow-card)]" style="background: var(--color-photo-back); color: #51423B">
    <CornerSticker v-if="pick" :pick="pick" class="-bottom-6 -left-5 w-16 sm:w-20" />
    <WashiTape tone="sage" class="absolute -top-3 right-10" :width="80" :rotate="7" />
    <div class="flex gap-4">
      <div class="min-w-0 flex-1 border-r border-dashed border-[rgba(81,66,59,0.4)] pr-4">
        <p class="cute text-[14px] leading-relaxed break-words">{{ message.content }}</p>
        <p class="hand mt-2 text-[18px]">—— {{ message.nickname }}</p>
      </div>
      <div class="w-24 shrink-0">
        <span class="stamp !rotate-[6deg] !px-2 !text-[12px] leading-tight">80 分<br>喵币</span>
        <p class="latin mt-3 text-[17px] leading-tight">To: 小猫咪</p>
        <p class="mt-1 space-y-1.5">
          <span class="block border-b border-[rgba(81,66,59,0.35)]" /><span class="block border-b border-[rgba(81,66,59,0.35)]" /><span class="block w-2/3 border-b border-[rgba(81,66,59,0.35)]" />
        </p>
      </div>
    </div>
    <p class="cute mt-3 text-right text-[11px] opacity-60">{{ formatDateTime(message.createdAt) }}</p>
    <div v-if="message.reply" class="mt-2 flex items-end gap-2 border-t border-dotted border-[rgba(81,66,59,0.3)] pt-3" :class="{ 'pl-14': showSticker }">
      <PawIcon class="h-5 w-5 shrink-0 -rotate-12 text-[#C48481]" />
      <p class="hand rounded-2xl rounded-bl-sm px-4 py-2 text-[17px] leading-snug" style="background: rgba(255, 253, 248, 0.6)">{{ message.reply }}</p>
    </div>
  </article>

  <!-- 便签 -->
  <article v-else class="note note-rose relative rotate-[1.2deg] !p-5" style="color: #3B2A26">
    <CornerSticker v-if="pick" :pick="pick" class="-bottom-6 -left-5 w-16 sm:w-20" />
    <p class="hand whitespace-pre-wrap text-[20px] leading-relaxed">{{ message.content }}</p>
    <p class="hand mt-2 text-right text-[17px]">—— {{ message.nickname }}</p>
    <p class="cute mt-1 text-right text-[11px] opacity-70">{{ formatDateTime(message.createdAt) }}</p>
    <p v-if="message.reply" class="hand mt-2 rounded-xl bg-[rgba(255,253,248,0.55)] px-3 py-2 text-[16px] leading-snug" :class="{ 'ml-14': showSticker }">
      <PawIcon class="mr-1 inline-block h-4 w-4 -rotate-12 align-[-2px] text-[#C48481]" />{{ message.reply }}
    </p>
  </article>
</template>
