import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Checkin } from '@/mock/types'
import { mockCheckins } from '@/mock/checkins'
import { loadFromStorage, saveToStorage } from '@/mock/storage'

export const useCheckinsStore = defineStore('checkins', () => {
  const checkins = ref<Checkin[]>(loadFromStorage('checkins', mockCheckins))
  const todayCheckins = computed(() => {
    const today = new Date().toISOString().slice(0, 10)
    return checkins.value.filter(c => c.date === today)
  })

  function addCheckin(checkin: Checkin) {
    checkins.value.push(checkin)
    saveToStorage('checkins', checkins.value)
  }

  function hasCheckedInToday(goalId: string): boolean {
    const today = new Date().toISOString().slice(0, 10)
    return checkins.value.some(c => c.goalId === goalId && c.date === today)
  }

  return { checkins, todayCheckins, addCheckin, hasCheckedInToday }
})
