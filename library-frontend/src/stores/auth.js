import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { getMe, login as loginApi } from '@/api/auth'
import {
  clearAuthStorage,
  getStoredUser,
  getToken,
  setStoredUser,
  setToken
} from '@/utils/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(getToken())
  const user = ref(getStoredUser())

  const isLoggedIn = computed(() => Boolean(token.value))
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  async function login(form) {
    const data = await loginApi(form)
    token.value = data.token
    user.value = data.user
    setToken(data.token)
    setStoredUser(data.user)
    return data
  }

  async function fetchUserInfo() {
    const info = await getMe()
    user.value = info
    setStoredUser(info)
    return info
  }

  function logout() {
    token.value = ''
    user.value = null
    clearAuthStorage()
  }

  return { token, user, isLoggedIn, isAdmin, login, fetchUserInfo, logout }
})
