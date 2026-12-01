<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { adminApi } from '@/api/admin'
import { setAdminToken } from '@/composables/useAdminAuth'
import DoodleCat from '@/components/deco/DoodleCat.vue'
import WashiTape from '@/components/deco/WashiTape.vue'
import DeskDecor from '@/components/layout/DeskDecor.vue'

const route = useRoute()
const router = useRouter()

const password = ref('')
const loading = ref(false)
const error = ref('')

async function login() {
  if (!password.value || loading.value) return
  loading.value = true
  error.value = ''
  try {
    const res = await adminApi.auth.login(password.value)
    setAdminToken(res.token)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/admin/dashboard'
    router.replace(redirect.startsWith('/admin') ? redirect : '/admin/dashboard')
  } catch (e) {
    error.value = (e as Error).message || '进不去，再试试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="flex min-h-screen items-center justify-center p-6">
    <DeskDecor />
    <div class="paper relative z-[1] w-full max-w-md rounded-md p-8 shadow-[var(--shadow-sheet)]" style="transform: rotate(-0.6deg)">
      <WashiTape tone="rose" class="absolute -top-3 left-1/2 -translate-x-1/2" :width="130" />
      <div class="mx-auto w-28 text-ink animate-bob">
        <DoodleCat variant="box" />
      </div>
      <h1 class="hand mt-2 text-center text-[34px] leading-tight text-ink">主人请进</h1>
      <p class="latin -mt-1 text-center text-xl text-rose-deep">only the owner may enter</p>

      <form class="mt-6 space-y-5" @submit.prevent="login">
        <label class="block">
          <span class="cute text-[13px] text-ink-soft">主人密码</span>
          <input
            v-model="password"
            type="password"
            autocomplete="current-password"
            placeholder="••••••"
            class="hand mt-1 w-full border-b-2 border-dashed border-line bg-transparent pb-1 text-[24px] tracking-widest text-ink outline-none placeholder:tracking-normal placeholder:text-ink-faint focus:border-rose"
          >
        </label>
        <button type="submit" class="btn-hand w-full justify-center" :disabled="loading || !password">
          {{ loading ? '开门中…' : '开门' }}
        </button>
        <p v-if="error" class="cute text-center text-[14px] text-rose-deep">{{ error }}</p>
      </form>

      <RouterLink to="/" class="cute mt-5 block text-center text-[13px] text-ink-faint">← 回手账看看</RouterLink>
    </div>
  </div>
</template>
