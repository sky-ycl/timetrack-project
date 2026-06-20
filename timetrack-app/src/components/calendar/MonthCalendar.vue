<script setup lang="ts">
import { ref, computed } from 'vue'
import { useCheckinsStore } from '@/stores/checkins'

const store = useCheckinsStore()
const currentDate = ref(new Date())
const today = new Date()

const year = computed(() => currentDate.value.getFullYear())
const month = computed(() => currentDate.value.getMonth())

function daysInMonth(y: number, m: number) {
  return new Date(y, m + 1, 0).getDate()
}

function firstDayOffset(y: number, m: number) {
  const day = new Date(y, m, 1).getDay()
  return day === 0 ? 6 : day - 1
}

function prevMonth() {
  currentDate.value = new Date(year.value, month.value - 1, 1)
}

function nextMonth() {
  currentDate.value = new Date(year.value, month.value + 1, 1)
}

function isToday(day: number) {
  return year.value === today.getFullYear() && month.value === today.getMonth() && day === today.getDate()
}

function hasChecked(day: number) {
  if (isToday(day)) return false
  const dateStr = `${year.value}-${String(month.value + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`
  const checked = store.getMonthCheckins(year.value, month.value)
  const days = new Set(checked.map(c => c.date))
  return days.has(dateStr)
}

const days = computed(() => {
  const result: { day: number; blank: boolean }[] = []
  const offset = firstDayOffset(year.value, month.value)
  const total = daysInMonth(year.value, month.value)
  for (let i = 0; i < offset; i++) result.push({ day: 0, blank: true })
  for (let d = 1; d <= total; d++) result.push({ day: d, blank: false })
  return result
})
</script>

<template>
  <div class="bg-surface-container-lowest rounded-lg p-md shadow-[0_8px_30px_rgb(0,0,0,0.04)] border border-surface-variant/30">
    <div class="flex items-center justify-between mb-md">
      <div class="flex items-center gap-2">
        <button @click="prevMonth" class="p-1 rounded-full hover:bg-surface-variant/30 transition-colors cursor-pointer text-on-surface-variant">
          <span class="material-symbols-outlined">chevron_left</span>
        </button>
        <h3 class="text-title-lg text-on-surface">{{ year }}年{{ month + 1 }}月</h3>
        <button @click="nextMonth" class="p-1 rounded-full hover:bg-surface-variant/30 transition-colors cursor-pointer text-on-surface-variant">
          <span class="material-symbols-outlined">chevron_right</span>
        </button>
      </div>
      <div class="flex bg-surface-container rounded-full p-1">
        <button class="px-4 py-1 rounded-full text-label-sm font-medium bg-primary text-white shadow-sm">月</button>
      </div>
    </div>
    <div class="grid grid-cols-7 gap-xs text-center mb-2">
      <span class="text-label-sm text-text-muted" v-for="d in ['一','二','三','四','五','六','日']" :key="d">{{ d }}</span>
    </div>
    <div class="grid grid-cols-7 gap-xs text-center">
      <template v-for="item in days" :key="item.day + (item.blank ? 'b' : '')">
        <div v-if="item.blank" class="py-1"></div>
        <div v-else class="flex flex-col items-center gap-xs py-1">
          <div
            class="w-8 h-8 rounded-full flex items-center justify-center text-body-md mx-auto relative"
            :class="{
              'bg-primary text-white font-medium shadow-md ring-2 ring-primary ring-offset-2': isToday(item.day),
              'bg-soft-mint text-primary font-medium': !isToday(item.day) && hasChecked(item.day),
              'text-on-surface-variant': !isToday(item.day) && !hasChecked(item.day),
            }"
          >
            {{ item.day }}
            <div v-if="hasChecked(item.day) && !isToday(item.day)" class="absolute -bottom-1 w-1.5 h-1.5 rounded-full bg-active-green"></div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>
