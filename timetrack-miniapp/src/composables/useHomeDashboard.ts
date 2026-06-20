import { useUserStore } from '@/stores/user'
import { useGoalStore } from '@/stores/goal'
import { useCheckinStore } from '@/stores/checkin'

export function useHomeDashboard() {
  const userStore = useUserStore()
  const goalStore = useGoalStore()
  const checkinStore = useCheckinStore()

  return {
    user: userStore.currentUser,
    todayTasks: goalStore.activeGoals,
    calendarRecords: checkinStore.currentMonthRecords,
    fetchAll: async () => {
      const now = new Date()
      await Promise.all([
        userStore.fetchProfile(),
        goalStore.fetchAll(),
        checkinStore.fetchMonth(now.getFullYear(), now.getMonth() + 1),
      ])
    },
  }
}
