import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User } from '@/mock/types'
import { mockUser } from '@/mock/user'
import { loadFromStorage, saveToStorage } from '@/mock/localStorage'

export const useUserStore = defineStore('user', () => {
  const user = ref<User>(loadFromStorage('user', mockUser))

  const streak = computed(() => user.value.streak)
  const maxStreak = computed(() => user.value.maxStreak)
  const nickname = computed(() => user.value.nickname)
  const avatar = computed(() => user.value.avatar)

  function updateUser(data: Partial<User>) {
    user.value = { ...user.value, ...data }
    saveToStorage('user', user.value)
  }

  return { user, streak, maxStreak, nickname, avatar, updateUser }
})
