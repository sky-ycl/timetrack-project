import { computed, ref } from 'vue'
import type { CalendarDay } from '@/mock/types'

export function useCalendar(initialYear?: number, initialMonth?: number) {
  const now = new Date()
  const year = ref(initialYear ?? now.getFullYear())
  const month = ref(initialMonth ?? now.getMonth() + 1) // 1-based

  const title = computed(() => `${year.value}年${month.value}月`)

  function prevMonth() {
    if (month.value === 1) { year.value--; month.value = 12 }
    else { month.value-- }
  }

  function nextMonth() {
    if (month.value === 12) { year.value++; month.value = 1 }
    else { month.value++ }
  }

  function generateDays(checkedDates: string[]): CalendarDay[] {
    const firstDay = new Date(year.value, month.value - 1, 1).getDay()
    const daysInMonth = new Date(year.value, month.value, 0).getDate()
    const startOffset = firstDay === 0 ? 6 : firstDay - 1 // Monday start

    const days: CalendarDay[] = []
    for (let i = 0; i < startOffset; i++) days.push({ date: 0, isChecked: false, isToday: false })

    const today = new Date()
    for (let d = 1; d <= daysInMonth; d++) {
      const dateStr = `${year.value}-${String(month.value).padStart(2, '0')}-${String(d).padStart(2, '0')}`
      days.push({
        date: d,
        isChecked: checkedDates.includes(dateStr),
        isToday: year.value === today.getFullYear() && month.value === today.getMonth() + 1 && d === today.getDate(),
      })
    }
    return days
  }

  return { year, month, title, prevMonth, nextMonth, generateDays }
}
