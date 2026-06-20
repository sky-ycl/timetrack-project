import { computed, ref } from 'vue'
import type { CheckinRecord } from '@/mock/types'

export function useStats() {
  const mode = ref<'day' | 'month'>('month')

  const statStreak = computed(() => 12)
  const statTotal = computed(() => mode.value === 'month' ? 18 : 2)
  const statTotalLabel = computed(() => mode.value === 'month' ? '本月打卡 (次)' : '今日完成 (项)')
  const statRate = computed(() => mode.value === 'month' ? '92%' : '50%')
  const statMaxStreak = computed(() => 28)

  function toggleMode() {
    mode.value = mode.value === 'month' ? 'day' : 'month'
  }

  return { mode, statStreak, statTotal, statTotalLabel, statRate, statMaxStreak, toggleMode }
}
