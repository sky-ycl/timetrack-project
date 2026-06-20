import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User, UserStats } from '@/mock/types'
import { login as loginService, fetchUser, fetchUserStats, updateUser } from '@/services/userService'
import { storage } from '@/utils/storage'

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(storage.get<string>('token'))
  const currentUser = ref<User | null>(storage.get<User>('user'))
  const stats = ref<UserStats | null>(null)

  const isLoggedIn = computed(() => !!token.value)

  async function login(email: string, code: string) {
    const result = await loginService(email, code)
    token.value = result.token
    currentUser.value = result.user
    storage.set('token', result.token)
    storage.set('user', result.user)
  }

  async function fetchProfile() {
    const [user, userStats] = await Promise.all([fetchUser(), fetchUserStats()])
    currentUser.value = user
    stats.value = userStats
    storage.set('user', user)
  }

  async function updateProfile(data: Partial<User>) {
    const updated = await updateUser(data)
    currentUser.value = updated
    storage.set('user', updated)
  }

  function logout() {
    token.value = null
    currentUser.value = null
    stats.value = null
    storage.remove('token')
    storage.remove('user')
  }

  return { token, currentUser, stats, isLoggedIn, login, fetchProfile, updateProfile, logout }
})
