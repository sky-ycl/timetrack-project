import { request } from '@/api/index'
import type { Goal, GoalStatus, GoalFrequency } from '@/mock/types'

/**
 * 获取目标列表
 */
export function fetchGoals(params?: { status?: GoalStatus }): Promise<Goal[]> {
  const queryParams = params?.status !== undefined ? `?status=${statusToNumber(params.status)}` : ''
  return request<Goal[]>({
    url: `/api/goals${queryParams}`,
    method: 'GET',
  })
}

/**
 * 创建目标
 */
export function createGoal(data: {
  name: string
  icon: string
  color: string
  frequency: GoalFrequency
  customDays?: number[]
}): Promise<Goal> {
  return request<Goal>({
    url: '/api/goals',
    method: 'POST',
    data: {
      name: data.name,
      icon: data.icon,
      color: data.color,
      frequency: frequencyToNumber(data.frequency),
      customDays: data.customDays,
    },
    showLoading: true,
  })
}

/**
 * 更新目标
 */
export function updateGoal(goalId: string, data: Partial<Goal>): Promise<void> {
  return request<void>({
    url: `/api/goals/${goalId}`,
    method: 'PUT',
    data,
  })
}

/**
 * 删除目标
 */
export function deleteGoal(goalId: string): Promise<void> {
  return request<void>({
    url: `/api/goals/${goalId}`,
    method: 'DELETE',
  })
}

/**
 * 对目标执行打卡
 */
export function checkinGoal(goalId: string): Promise<{ streak: number; totalCount: number; progress: number }> {
  return request<{ streak: number; totalCount: number; progress: number }>({
    url: `/api/goals/${goalId}/checkin`,
    method: 'POST',
    showLoading: true,
  })
}

// 枚举转换: GoalStatus → number
function statusToNumber(status: GoalStatus): number {
  const map: Record<GoalStatus, number> = { active: 0, completed: 1, paused: 2 }
  return map[status]
}

// 枚举转换: GoalFrequency → number
function frequencyToNumber(freq: GoalFrequency): number {
  const map: Record<GoalFrequency, number> = { daily: 0, weekday: 1, custom: 2 }
  return map[freq]
}
