import { createRouter, createWebHistory } from 'vue-router'
import { isAdmin } from '@/composables/useAdminAuth'

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior(_to, _from, savedPosition) {
    return savedPosition ?? { top: 0 }
  },
  routes: [
    {
      path: '/',
      component: () => import('@/components/layout/PublicLayout.vue'),
      children: [
        { path: '', name: 'home', component: () => import('@/views/HomeView.vue'), meta: { title: '' } },
        { path: 'about', name: 'about', component: () => import('@/views/AboutView.vue'), meta: { title: '关于本喵' } },
        { path: 'diary', name: 'diary', component: () => import('@/views/DiaryListView.vue'), meta: { title: '猫咪日记' } },
        { path: 'diary/:id(\\d+)', name: 'diary-detail', component: () => import('@/views/DiaryDetailView.vue'), meta: { title: '猫咪日记' } },
        { path: 'gallery', name: 'gallery', component: () => import('@/views/GalleryView.vue'), meta: { title: '照片墙' } },
        { path: 'videos', name: 'videos', component: () => import('@/views/VideosView.vue'), meta: { title: '猫咪影院' } },
        { path: 'memories', name: 'memories', component: () => import('@/views/MemoriesView.vue'), meta: { title: '成长纪念册' } },
        { path: 'stickers', name: 'stickers', component: () => import('@/views/StickersView.vue'), meta: { title: '猫咪表情包' } },
        { path: 'guestbook', name: 'guestbook', component: () => import('@/views/GuestbookView.vue'), meta: { title: '猫咪信箱' } },
        { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('@/views/NotFoundView.vue'), meta: { title: '页面被叼走了' } },
      ],
    },
    {
      path: '/admin/login',
      name: 'admin-login',
      component: () => import('@/admin/LoginView.vue'),
      meta: { admin: true, public: true, title: '主人请进' },
    },
    {
      path: '/admin',
      component: () => import('@/admin/AdminLayout.vue'),
      meta: { admin: true },
      children: [
        { path: '', redirect: '/admin/dashboard' },
        { path: 'dashboard', component: () => import('@/admin/DashboardView.vue'), meta: { title: '仪表盘' } },
        { path: 'diary', component: () => import('@/admin/DiaryAdminView.vue'), meta: { title: '猫咪日记' } },
        { path: 'diary/new', component: () => import('@/admin/DiaryFormView.vue'), meta: { title: '写日记' } },
        { path: 'diary/:id/edit', component: () => import('@/admin/DiaryFormView.vue'), meta: { title: '编辑日记' } },
        { path: 'diary/:id/scrapbook', component: () => import('@/admin/ScrapbookEditorView.vue'), meta: { title: '手账编辑器' } },
        { path: 'photos', component: () => import('@/admin/PhotoAdminView.vue'), meta: { title: '照片墙' } },
        { path: 'videos', component: () => import('@/admin/VideoAdminView.vue'), meta: { title: '猫咪影院' } },
        { path: 'memories', component: () => import('@/admin/MemoryAdminView.vue'), meta: { title: '成长纪念册' } },
        { path: 'stickers', component: () => import('@/admin/StickerAdminView.vue'), meta: { title: '表情包' } },
        { path: 'guestbook', component: () => import('@/admin/GuestbookAdminView.vue'), meta: { title: '猫咪信箱' } },
        { path: 'profile', component: () => import('@/admin/ProfileAdminView.vue'), meta: { title: '关于本喵' } },
      ],
    },
  ],
})

router.beforeEach((to) => {
  if (to.meta.admin && !to.meta.public && !isAdmin()) {
    return { path: '/admin/login', query: { redirect: to.fullPath } }
  }
  if (to.path === '/admin/login' && isAdmin()) {
    return { path: '/admin/dashboard' }
  }
})

router.afterEach((to) => {
  const site = '邪恶小猫咪的手账'
  document.title = to.meta.title ? `${to.meta.title} · ${site}` : `${site} · Little Evil Cat's Diary`
})

declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    admin?: boolean
    public?: boolean
  }
}

export default router
