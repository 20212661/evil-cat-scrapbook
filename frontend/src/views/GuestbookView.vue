<script setup lang="ts">
import { computed, ref } from 'vue'
import gsap from 'gsap'
import { publicApi } from '@/api/public'
import type { GuestbookMessage } from '@/api/types'
import { useAsync } from '@/composables/useAsync'
import PageHeading from '@/components/PageHeading.vue'
import WashiTape from '@/components/deco/WashiTape.vue'
import LetterCard from '@/components/guestbook/LetterCard.vue'
import LoadingCat from '@/components/deco/LoadingCat.vue'
import EmptyDoodle from '@/components/deco/EmptyDoodle.vue'
import { assignStickers } from '@/constants/stickers'

const PAGE_SIZE = 8
const messages = ref<GuestbookMessage[]>([])
const total = ref(0)
const loading = ref(false)
// 偶数编号的信贴一张表情包，贴出来的相邻两封不撞款
const letterStickers = computed(() => assignStickers(messages.value.map((m) => (m.id && m.id % 2 === 0 ? m.id : null)), 11))
const error = ref<string | null>(null)
const hasMore = computed(() => messages.value.length < total.value)

async function load(reset = false) {
  loading.value = true
  error.value = null
  try {
    const page = reset ? 1 : Math.floor(messages.value.length / PAGE_SIZE) + 1
    const res = await publicApi.guestbook({ page, size: PAGE_SIZE })
    messages.value = reset ? res.records : [...messages.value, ...res.records]
    total.value = res.total
  } catch (e) {
    error.value = (e as Error).message
  } finally {
    loading.value = false
  }
}
load(true)

const { data: profile } = useAsync(() => publicApi.profile())

// ---------- 投信 ----------
const form = ref({ nickname: '', content: '', letterStyle: 'letter' })
const STYLES = [
  { value: 'letter', label: '信纸', hint: '慢慢写' },
  { value: 'postcard', label: '明信片', hint: '简短一点' },
  { value: 'note', label: '便签', hint: '一句话' },
] as const

const sending = ref(false)
const flagUp = ref(false)
const sent = ref<null | 'approved' | 'pending'>(null)
const failMsg = ref('')
const letterEl = ref<HTMLElement>()
const slotEl = ref<SVGGElement>()

const canSend = computed(() => form.value.content.trim().length > 0 && !sending.value)

async function submit() {
  if (!canSend.value) return
  sending.value = true
  sent.value = null
  failMsg.value = ''
  const letter = letterEl.value
  const slot = slotEl.value
  const animated = letter && slot && !window.matchMedia('(prefers-reduced-motion: reduce)').matches
  if (letter && slot && animated) {
    const lr = letter.getBoundingClientRect()
    const sr = slot.getBoundingClientRect()
    const dx = sr.left + sr.width / 2 - (lr.left + lr.width / 2)
    const dy = sr.top + sr.height / 2 - (lr.top + 40)
    gsap.to(letter, { x: dx, y: dy, scale: 0.1, rotation: -10, opacity: 0.05, duration: 0.95, ease: 'power2.in' })
    await new Promise((r) => setTimeout(r, 600))
    flagUp.value = true
    await new Promise((r) => setTimeout(r, 400))
  } else {
    flagUp.value = true
  }
  try {
    const res = await publicApi.submitGuestbook({ ...form.value, nickname: form.value.nickname.trim() || '匿名猫友' })
    sent.value = res.approved ? 'approved' : 'pending'
    form.value.content = ''
    if (res.approved) await load(true)
  } catch (e) {
    failMsg.value = (e as Error).message || '信没投进去，再试一次？'
  } finally {
    if (letter) gsap.set(letter, { clearProps: 'all' })
    sending.value = false
    window.setTimeout(() => { flagUp.value = false }, 1600)
  }
}
</script>

<template>
  <div>
    <PageHeading
      title="猫咪信箱"
      latin="Guestbook"
      desc="给本喵写封信吧。信投进信箱后，主人审一遍就会贴到这面墙上。"
    />

    <div class="grid gap-12 lg:grid-cols-[minmax(0,400px)_1fr]">
      <!-- 左：信箱 + 写信 -->
      <div>
        <div class="flex justify-center">
          <svg viewBox="0 0 220 250" class="doodle w-44 text-ink sm:w-52" fill="none" stroke="currentColor" stroke-width="5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <!-- 柱子 -->
            <rect x="100" y="150" width="20" height="86" rx="4" style="fill: var(--color-kraft-deep)" />
            <!-- 旗子 -->
            <g class="mailbox-flag" :class="{ 'is-up': flagUp }">
              <path d="M176,62 L176,18" />
              <path d="M176,18 L206,27 L176,36 Z" style="fill: var(--color-sage)" stroke-width="4" />
            </g>
            <!-- 箱体 -->
            <path d="M36,150 L36,92 Q36,40 96,40 L160,40 Q184,40 184,72 L184,150 Z" style="fill: var(--color-rose)" />
            <path d="M36,150 L184,150" />
            <!-- 投信口 -->
            <g ref="slotEl">
              <rect x="58" y="108" width="72" height="12" rx="6" style="fill: var(--color-ink)" stroke="none" opacity="0.85" />
              <rect x="54" y="104" width="80" height="20" rx="8" stroke-width="3" style="stroke: var(--color-ink)" />
            </g>
            <!-- 门 -->
            <rect x="148" y="70" width="22" height="64" rx="5" style="fill: var(--color-paper)" stroke-width="4" />
            <circle cx="159" cy="104" r="3" fill="currentColor" stroke="none" />
            <!-- 爪印 -->
            <g transform="translate(96 78) scale(1.1)" fill="var(--color-photo-ink)" stroke="none" opacity="0.8">
              <ellipse cx="0" cy="4" rx="7" ry="5.5" />
              <ellipse cx="-8" cy="-4" rx="2.6" ry="3.4" /><ellipse cx="-2.5" cy="-8" rx="2.6" ry="3.5" /><ellipse cx="3" cy="-8" rx="2.6" ry="3.5" /><ellipse cx="8.5" cy="-4" rx="2.6" ry="3.4" />
            </g>
          </svg>
        </div>
        <p class="hand -mt-1 text-center text-xl text-ink-soft">{{ flagUp ? '收到一封信！' : '本喵的信箱' }}</p>

        <div class="relative mt-8">
          <WashiTape tone="sun" class="absolute -top-3 left-10 z-[2]" :width="90" :rotate="-5" />
          <form ref="letterEl" class="paper paper-lined relative block rounded-[2px] p-6 shadow-[var(--shadow-card)] sm:p-7" @submit.prevent="submit">
            <p class="latin text-xl text-rose-deep">Dear 小猫咪，</p>

            <label class="mt-3 block">
              <span class="cute text-[13px] text-ink-soft">署名</span>
              <input
                v-model="form.nickname"
                type="text"
                maxlength="64"
                placeholder="留空的话就叫「匿名猫友」"
                class="hand mt-1 w-full border-b-2 border-dashed border-line bg-transparent pb-1 text-[20px] text-ink outline-none placeholder:text-ink-faint focus:border-rose"
              >
            </label>

            <label class="mt-4 block">
              <span class="cute text-[13px] text-ink-soft">想说的话</span>
              <textarea
                v-model="form.content"
                rows="5"
                maxlength="2000"
                placeholder="今天也辛苦了，喵。"
                class="cute paper-lined mt-1 block w-full resize-none bg-transparent pt-1 text-[16px] leading-[1.9rem] text-ink outline-none placeholder:text-ink-faint"
              />
            </label>

            <fieldset class="mt-4">
              <legend class="cute text-[13px] text-ink-soft">信纸样式</legend>
              <div class="mt-1 flex flex-wrap gap-2">
                <label
                  v-for="s in STYLES"
                  :key="s.value"
                  class="cute cursor-pointer rounded-full border-2 border-dashed px-3 py-1 text-[14px] transition-all"
                  :class="form.letterStyle === s.value ? '-rotate-2 border-ink bg-ink text-paper' : 'border-line text-ink-soft hover:border-ink-soft'"
                >
                  <input v-model="form.letterStyle" type="radio" :value="s.value" class="sr-only">
                  {{ s.label }} <span class="opacity-70">· {{ s.hint }}</span>
                </label>
              </div>
            </fieldset>

            <div class="mt-5 flex flex-wrap items-center gap-3">
              <button type="submit" class="btn-hand" :disabled="!canSend">
                {{ sending ? '投递中…' : '投进信箱' }}
                <svg viewBox="0 0 20 20" class="h-4 w-4" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 6 L10 11 L18 6 M3 4 H17 V16 H3 Z" /></svg>
              </button>
              <span class="cute text-[12px] text-ink-faint">默认需要主人审核后才会显示</span>
            </div>

            <Transition name="page">
              <div v-if="sent" class="note note-sage mt-5 !p-4" style="color: #23301F; transform: rotate(-1.5deg)">
                <p class="hand text-[20px]">
                  {{ sent === 'approved' ? '信已经贴到墙上啦，谢谢你的来信！' : '信已经投进信箱啦，等主人审一遍就会贴出来。' }}
                </p>
              </div>
              <p v-else-if="failMsg" class="cute mt-4 text-[14px] text-rose-deep">{{ failMsg }}</p>
            </Transition>
          </form>
        </div>
      </div>

      <!-- 右：信墙 -->
      <div>
        <h2 class="cute mb-5 text-[26px] tracking-wide text-ink">贴出来的信 <span class="cute text-[14px] text-ink-faint">{{ total }} 封</span></h2>
        <EmptyDoodle v-if="error" message="信箱卡住了，刷新一下试试？" variant="box" />
        <LoadingCat v-else-if="loading && !messages.length" text="正在拆信…" />
        <EmptyDoodle v-else-if="!loading && !messages.length" message="信箱还是空的，来做第一个给本喵写信的人吧。" variant="sit" />
        <div v-else class="space-y-7">
          <LetterCard v-for="(m, i) in messages" :key="m.id" :message="m" :avatar-url="profile?.avatarUrl" :sticker="letterStickers[i]" />
        </div>
        <div v-if="hasMore" class="mt-6 text-center">
          <button type="button" class="btn-hand btn-hand-outline" :disabled="loading" @click="load()">{{ loading ? '拆信中…' : '再拆几封' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.mailbox-flag {
  transform: rotate(75deg);
  transform-origin: 176px 62px;
  transform-box: view-box;
  transition: transform 0.5s cubic-bezier(0.2, 0.9, 0.3, 1.4);
}
.mailbox-flag.is-up {
  transform: rotate(0deg);
}
</style>
