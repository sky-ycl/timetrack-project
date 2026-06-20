import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Goal, GoalStatus } from '@/mock/types'
import { fetchGoals, createGoal as createGoalService, checkinGoal } from '@/services/goalService'

export const useGoalStore = defineStore('goal', () => {
  const goals = ref<Goal[]>([])
  const activeTab = ref<GoalStatus>('active')

  async function fetchAll() {
    goals.value = await fetchGoals()
  }

  const activeGoals = computed(() => goals.value.filter(g => g.status === 'active'))

  async function createGoal(data: Omit<Goal, 'id' | 'streak' | 'totalCount' | 'progress' | 'createdAt'>) {
    const newGoal = await createGoalService(data)
    goals.value.unshift(newGoal)
  }

  async function checkin(goalId: string) {
    const updated = await checkinGoal(goalId)
    const idx = goals.value.findIndex(g => g.id === goalId)
    if (idx !== -1) goals.value[idx] = updated
  }

  return { goals, activeTab, fetchAll, activeGoals, createGoal, checkin }
})
