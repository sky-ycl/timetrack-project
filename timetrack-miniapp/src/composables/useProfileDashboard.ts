import { useUserStore } from '@/stores/user'
import { useGoalStore } from '@/stores/goal'

export function useProfileDashboard() {
  const userStore = useUserStore()
  const goalStore = useGoalStore()

  return {
    profile: userStore.currentUser,
    stats: userStore.stats,
    fetchAll: async () => {
      await Promise.all([
        userStore.fetchProfile(),
        goalStore.fetchAll(),
      ])
    },
  }
}
