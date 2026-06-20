import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Goal } from '@/mock/types'
import { mockGoals } from '@/mock/goals'
import { loadFromStorage, saveToStorage } from '@/mock/localStorage'

export const useGoalsStore = defineStore('goals', () => {
  const goals = ref<Goal[]>(loadFromStorage('goals', mockGoals))

  const activeGoals = computed(() => goals.value.filter(g => g.status === 'active'))
  const completedGoals = computed(() => goals.value.filter(g => g.status === 'completed'))
  const pausedGoals = computed(() => goals.value.filter(g => g.status === 'paused'))

  function addGoal(goal: Goal) {
    goals.value.push(goal)
    saveToStorage('goals', goals.value)
  }

  function updateGoal(id: string, data: Partial<Goal>) {
    const idx = goals.value.findIndex(g => g.id === id)
    if (idx !== -1) {
      goals.value[idx] = { ...goals.value[idx], ...data }
      saveToStorage('goals', goals.value)
    }
  }

  function getGoalsByStatus(status: Goal['status']) {
    return goals.value.filter(g => g.status === status)
  }

  return { goals, activeGoals, completedGoals, pausedGoals, addGoal, updateGoal, getGoalsByStatus }
})
