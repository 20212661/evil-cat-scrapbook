<script setup lang="ts">
import { watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppPawTrail from '@/components/deco/AppPawTrail.vue'
import { useTheme } from '@/composables/useTheme'

const router = useRouter()
const route = useRoute()
const { apply } = useTheme()

// 后台固定使用白天手账样式，前台才跟随日夜切换
watch(() => route.fullPath, () => apply(), { immediate: true })

// 切换页面后回到顶部
router.afterEach(() => {
  window.scrollTo({ top: 0, behavior: 'instant' as ScrollBehavior })
})
</script>

<template>
  <AppPawTrail v-if="!route.path.startsWith('/admin')" />
  <RouterView />
</template>
