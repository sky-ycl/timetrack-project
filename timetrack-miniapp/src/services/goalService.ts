import { mockGoals } from '@/mock/goals'
import type { Goal, GoalStatus } from '@/mock/types'

export function fetchGoals(params?: { status?: GoalStatus }): Promise<Goal[]> {
  const result = params?.status
    ? mockGoals.filter(g => g.status === params.status)
    : [...mockGoals]
  return Promise.resolve(result)
}

export function createGoal(data: Omit<Goal, 'id' | 'streak' | 'totalCount' | 'progress' | 'createdAt'>): Promise<Goal> {
  const newGoal: Goal = {
    ...data,
    id: `g${Date.now()}`,
    streak: 0,
    totalCount: 0,
    progress: 0,
    createdAt: new Date().toISOString(),
  }
  mockGoals.unshift(newGoal)
  return Promise.resolve(newGoal)
}

export function checkinGoal(goalId: string): Promise<Goal> {
  const goal = mockGoals.find(g => g.id === goalId)
  if (!goal) return Promise.reject(new Error('Goal not found'))
  goal.streak += 1
  goal.totalCount += 1
  goal.progress = Math.min(100, Math.round((goal.totalCount / 30) * 100))
  return Promise.resolve({ ...goal })
}
