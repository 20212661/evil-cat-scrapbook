import { ref } from 'vue'

const TOKEN_KEY = 'evilcat-admin-token'

const loggedIn = ref<boolean>(!!localStorage.getItem(TOKEN_KEY))

export function getAdminToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function setAdminToken(token: string) {
  localStorage.setItem(TOKEN_KEY, token)
  loggedIn.value = true
}

export function clearAdminToken() {
  localStorage.removeItem(TOKEN_KEY)
  loggedIn.value = false
}

export function isAdmin(): boolean {
  return !!getAdminToken()
}

export function useAdminAuth() {
  return { loggedIn, isAdmin, setAdminToken, clearAdminToken }
}
