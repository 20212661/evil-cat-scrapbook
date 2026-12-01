<script setup lang="ts">
import { nextTick, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import ThemeToggle from './ThemeToggle.vue'
import PawIcon from '@/components/deco/PawIcon.vue'

const route = useRoute()

const nav = [
  { to: '/', label: '首页', tone: 'sun' },
  { to: '/about', label: '关于本喵', tone: 'rose' },
  { to: '/diary', label: '猫咪日记', tone: 'sage' },
  { to: '/gallery', label: '照片墙', tone: 'kraft' },
  { to: '/videos', label: '影院', tone: 'sun' },
  { to: '/memories', label: '成长纪念册', tone: 'rose' },
  { to: '/stickers', label: '表情包', tone: 'sage' },
  { to: '/guestbook', label: '信箱', tone: 'kraft' },
]

// 窄屏时标签可以横向滑动；切换页面后把当前标签滑到可见处
const navEl = ref<HTMLElement>()
// 右边还有没露出来的标签时，才在右缘加一道渐隐提示
const moreRight = ref(false)
function updateFade() {
  const el = navEl.value
  moreRight.value = !!el && el.scrollLeft + el.clientWidth < el.scrollWidth - 4
}
watch(() => route.path, async () => {
  await nextTick()
  const el = navEl.value?.querySelector<HTMLElement>('.is-active')
  el?.scrollIntoView({ block: 'nearest', inline: 'center', behavior: 'smooth' })
  updateFade()
}, { immediate: true })

function isActive(to: string) {
  if (to === '/') return route.path === '/'
  return route.path === to || route.path.startsWith(to + '/')
}
</script>

<template>
  <header class="relative z-[3] mx-auto w-full max-w-6xl px-3 pt-5 sm:px-6 sm:pt-7">
    <div class="flex flex-wrap items-center justify-between gap-x-4 gap-y-3 px-1 sm:px-4">
      <div class="flex flex-wrap items-center gap-x-4 gap-y-2">
        <RouterLink to="/" class="group inline-flex items-center gap-2">
          <span class="tape tape-rose relative !block h-auto w-auto py-1.5 pl-3 pr-4 !opacity-95">
            <span class="cute relative z-[1] inline-flex items-center gap-1.5 text-[15px] text-[#51423B]">
              <PawIcon class="h-4 w-4" />
              邪恶小猫咪的日记本
            </span>
          </span>
        </RouterLink>
        <span class="latin hidden text-xl text-ink-soft sm:inline">My little evil cat's diary</span>
      </div>
      <ThemeToggle />
    </div>

    <!-- 笔记本索引标签：下半截压在纸后面 -->
    <nav ref="navEl" class="relative z-0 -mb-5 mt-3 flex gap-1.5 overflow-x-auto px-2 pt-2 sm:mt-4 sm:gap-2.5 sm:px-6 sm:[mask-image:none] [scrollbar-width:none] [&::-webkit-scrollbar]:hidden" :class="{ '[mask-image:linear-gradient(to_right,#000_86%,transparent)]': moreRight }" aria-label="主导航" @scroll.passive="updateFade">
      <RouterLink
        v-for="(item, i) in nav"
        :key="item.to"
        :to="item.to"
        class="tab shrink-0"
        :class="[`tab-${item.tone}`, { 'is-active': isActive(item.to) }]"
        :style="{ '--tab-rot': `${i % 2 === 0 ? -2.5 : 2}deg`, '--tab-color': undefined }"
      >
        {{ item.label }}
      </RouterLink>
    </nav>
  </header>
</template>
