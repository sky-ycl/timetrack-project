import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { CheckinRecord, Mood } from '@/mock/types'
import { fetchMonthlyCheckins, publishCheckin } from '@/services/checkinService'

export const useCheckinStore = defineStore('checkin', () => {
  const currentMonthRecords = ref<CheckinRecord[]>([])

  async function fetchMonth(year: number, month: number) {
    currentMonthRecords.value = await fetchMonthlyCheckins(year, month)
  }

  async function publish(data: {
    goalId?: string
    mood: Mood
    content: string
    images: string[]
    isPublic: boolean
    tags: string[]
    reminder?: string
  }) {
    const record = await publishCheckin(data)
    currentMonthRecords.value.unshift(record)
    return record
  }

  return { currentMonthRecords, fetchMonth, publish }
})
