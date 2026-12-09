<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message-box/style/css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { Menu as MenuIcon, Message, Notebook, Odometer, Picture, Postcard, Present, Stamp, VideoCamera } from '@element-plus/icons-vue'
import { adminApi } from '@/api/admin'
import { clearAdminToken } from '@/composables/useAdminAuth'
import PawIcon from '@/components/deco/PawIcon.vue'

const route = useRoute()
const router = useRouter()

const menu = [
  { path: '/admin/dashboard', label: '仪表盘', icon: Odometer },
  { path: '/admin/diary', label: '猫咪日记', icon: Notebook },
  { path: '/admin/photos', label: '照片墙', icon: Picture },
  { path: '/admin/videos', label: '猫咪影院', icon: VideoCamera },
  { path: '/admin/memories', label: '成长纪念册', icon: Present },
  { path: '/admin/stickers', label: '表情包', icon: Stamp },
  { path: '/admin/guestbook', label: '猫咪信箱', icon: Message },
  { path: '/admin/profile', label: '关于本喵', icon: Postcard },
]
// /admin/diary/3/edit 也高亮"猫咪日记"
const active = computed(() => {
  const seg = route.path.split('/')[2] || 'dashboard'
  return `/admin/${seg}`
})
const title = computed(() => (route.meta.title as string) || '后台')

// 手机上左侧菜单收进抽屉，点标题旁的按钮打开；lg 及以上固定显示在左边
const menuOpen = ref(false)
const isDesktop = () => window.matchMedia('(min-width: 1024px)').matches
const closeMenu = () => { menuOpen.value = false }
// 抽屉开着时别让背后的页面跟着滚
watch(menuOpen, (open) => { document.body.style.overflow = open && !isDesktop() ? 'hidden' : '' })
watch(() => route.path, closeMenu)
function onResize() { if (isDesktop()) closeMenu() }
function onKey(e: KeyboardEvent) { if (e.key === 'Escape') closeMenu() }
onMounted(() => {
  window.addEventListener('resize', onResize)
  window.addEventListener('keydown', onKey)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  window.removeEventListener('keydown', onKey)
  document.body.style.overflow = ''
})

const pending = ref(0)
adminApi.guestbook.pendingCount().then((r) => { pending.value = r.pending }).catch(() => { /* ignore */ })

const loggingOut = ref(false)
async function logout() {
  try {
    await ElMessageBox.confirm('要退出后台吗？', '提示', { confirmButtonText: '退出', cancelButtonText: '留下', type: 'warning' })
  } catch {
    return
  }
  loggingOut.value = true
  try { await adminApi.auth.logout() } catch { /* ignore */ }
  clearAdminToken()
  router.replace('/admin/login')
}
</script>

<template>
  <el-config-provider :locale="zhCn">
    <div class="flex min-h-screen">
      <div v-if="menuOpen" class="fixed inset-0 z-30 bg-[rgba(32,24,20,0.45)] lg:hidden" @click="closeMenu" />

      <aside
        class="fixed inset-y-0 left-0 z-40 flex w-60 max-w-[85vw] shrink-0 flex-col border-r border-[var(--color-line)] bg-[var(--color-paper)] max-lg:overflow-y-auto max-lg:overscroll-contain max-lg:transition-transform max-lg:duration-300 lg:sticky lg:top-0 lg:z-auto lg:h-screen lg:max-w-none"
        :class="menuOpen ? 'max-lg:translate-x-0' : 'max-lg:-translate-x-full'"
        aria-label="后台菜单"
      >
        <div class="flex items-center pr-2">
          <RouterLink to="/admin/dashboard" class="flex min-w-0 flex-1 items-center gap-2 px-4 pb-3 pt-5">
            <PawIcon class="h-5 w-5 shrink-0 text-rose-deep" />
            <span class="hand whitespace-nowrap text-[19px] leading-tight text-ink max-lg:truncate">邪恶小猫咪 · 后台</span>
          </RouterLink>
          <button type="button" class="cute mb-2 inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-md text-[18px] text-ink-soft hover:bg-[var(--color-paper-deep)] hover:text-ink lg:hidden" aria-label="收起菜单" @click="closeMenu">✕</button>
        </div>
        <p class="latin px-5 text-[17px] leading-none text-ink-faint">owner's desk</p>
        <el-menu :default-active="active" router class="admin-menu mt-6 flex-1 !border-r-0 !bg-transparent">
          <el-menu-item v-for="m in menu" :key="m.path" :index="m.path" @click="closeMenu">
            <el-icon><component :is="m.icon" /></el-icon>
            <span>{{ m.label }}</span>
            <span v-if="m.path === '/admin/guestbook' && pending > 0" class="ml-1 rounded-full bg-[#C96F6F] px-1.5 text-[11px] leading-4 text-white">{{ pending }}</span>
          </el-menu-item>
        </el-menu>
        <img src="/stickers/sleep.png" alt="" class="mx-auto mb-2 w-24 -rotate-6 opacity-80" aria-hidden="true">
        <div class="space-y-2 border-t border-[var(--color-line)] p-4">
          <RouterLink to="/" class="cute block rounded-md border-2 border-dashed border-[var(--color-line)] px-3 py-2 text-center text-[14px] text-ink-soft hover:border-ink-soft hover:text-ink">查看前台</RouterLink>
          <button type="button" class="cute block w-full rounded-md px-3 py-2 text-center text-[14px] text-rose-deep hover:bg-[var(--color-paper-deep)]" :disabled="loggingOut" @click="logout">退出登录</button>
        </div>
      </aside>

      <main class="min-w-0 flex-1 bg-[var(--color-paper-deep)] bg-[image:var(--grain)] p-4 sm:p-8">
        <!-- 宽屏下保持原来的底对齐（只有标题和英文两行），平板宽度有菜单按钮时改居中 -->
        <header class="mb-6 flex items-end justify-between gap-4 md:items-center lg:items-end">
          <div class="flex min-w-0 items-center gap-3">
            <button
              type="button"
              class="cute inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-md border-2 border-dashed border-[var(--color-line)] text-ink-soft hover:border-ink-soft hover:text-ink lg:hidden"
              :aria-expanded="menuOpen"
              aria-label="打开菜单"
              @click="menuOpen = !menuOpen"
            >
              <el-icon :size="18"><MenuIcon /></el-icon>
            </button>
            <h1 class="hand whitespace-nowrap text-[28px] leading-none text-ink max-lg:truncate sm:text-[34px]">{{ title }}</h1>
          </div>
          <p class="latin hidden text-lg text-ink-faint md:block">little evil cat · admin</p>
        </header>
        <RouterView />
      </main>
    </div>
  </el-config-provider>
</template>
