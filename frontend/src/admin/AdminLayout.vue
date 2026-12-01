<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message-box/style/css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { Message, Notebook, Odometer, Picture, Postcard, Present, Stamp, VideoCamera } from '@element-plus/icons-vue'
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
      <aside class="sticky top-0 flex h-screen w-60 shrink-0 flex-col border-r border-[var(--color-line)] bg-[var(--color-paper)]">
        <RouterLink to="/admin/dashboard" class="flex items-center gap-2 px-4 pb-3 pt-5">
          <PawIcon class="h-5 w-5 shrink-0 text-rose-deep" />
          <span class="hand whitespace-nowrap text-[19px] leading-tight text-ink">邪恶小猫咪 · 后台</span>
        </RouterLink>
        <p class="latin px-5 text-[17px] leading-none text-ink-faint">owner's desk</p>
        <el-menu :default-active="active" router class="admin-menu mt-6 flex-1 !border-r-0 !bg-transparent">
          <el-menu-item v-for="m in menu" :key="m.path" :index="m.path">
            <el-icon><component :is="m.icon" /></el-icon>
            <span>{{ m.label }}</span>
            <span v-if="m.path === '/admin/guestbook' && pending > 0" class="ml-1 rounded-full bg-[#C96F6F] px-1.5 text-[11px] leading-4 text-white">{{ pending }}</span>
          </el-menu-item>
        </el-menu>
        <img src="/stickers/sleep.svg" alt="" class="mx-auto mb-2 w-24 -rotate-6 opacity-80" aria-hidden="true">
        <div class="space-y-2 border-t border-[var(--color-line)] p-4">
          <RouterLink to="/" class="cute block rounded-md border-2 border-dashed border-[var(--color-line)] px-3 py-2 text-center text-[14px] text-ink-soft hover:border-ink-soft hover:text-ink">查看前台</RouterLink>
          <button type="button" class="cute block w-full rounded-md px-3 py-2 text-center text-[14px] text-rose-deep hover:bg-[var(--color-paper-deep)]" :disabled="loggingOut" @click="logout">退出登录</button>
        </div>
      </aside>

      <main class="min-w-0 flex-1 bg-[var(--color-paper-deep)] bg-[image:var(--grain)] p-5 sm:p-8">
        <header class="mb-6 flex items-end justify-between gap-4">
          <h1 class="hand text-[34px] leading-none text-ink">{{ title }}</h1>
          <p class="latin hidden text-lg text-ink-faint sm:block">little evil cat · admin</p>
        </header>
        <RouterView />
      </main>
    </div>
  </el-config-provider>
</template>
