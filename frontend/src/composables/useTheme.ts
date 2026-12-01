import { computed, watch } from 'vue'
import { useLocalStorage } from '@vueuse/core'

type Theme = 'day' | 'night'

const theme = useLocalStorage<Theme>('evilcat-theme', 'day')

/** 日夜切换：白天是手账纸白，夜里是暖色台灯下的深棕手账。后台页面始终使用白天样式。 */
export function useTheme() {
  const isNight = computed(() => theme.value === 'night')

  const apply = (adminOverride?: boolean) => {
    const isAdminRoute = adminOverride ?? window.location.pathname.startsWith('/admin')
    document.documentElement.classList.toggle('night', theme.value === 'night' && !isAdminRoute)
  }

  const toggle = () => {
    theme.value = theme.value === 'night' ? 'day' : 'night'
  }

  watch(theme, () => apply())

  return { theme, isNight, toggle, apply }
}
