import { useUserStore } from '@/stores/user'
import { useGoalStore } from '@/stores/goal'
import { useCheckinStore } from '@/stores/checkin'
import { usePostStore } from '@/stores/post'

export function useProfileDashboard() {
  const userStore = useUserStore()
  const goalStore = useGoalStore()
  const checkinStore = useCheckinStore()
  const postStore = usePostStore()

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
