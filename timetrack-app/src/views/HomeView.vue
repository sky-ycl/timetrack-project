<script setup lang="ts">
import { ref } from 'vue'
import MonthCalendar from '@/components/calendar/MonthCalendar.vue'
import TaskCard from '@/components/checkin/TaskCard.vue'
import { useGoalsStore } from '@/stores/goals'

const goalsStore = useGoalsStore()
type StatMode = 'day' | 'month'
const statMode = ref<StatMode>('month')

const monthStats = { label: '本月打卡 (次)', val: '18', rate: '92%', streak: '12' }
const dayStats = { label: '今日完成 (项)', val: '2', rate: '50%', streak: '12' }

function stats() {
  return statMode.value === 'month' ? monthStats : dayStats
}
</script>

<template>
  <div class="px-safe py-lg max-w-[600px] mx-auto space-y-lg">
    <MonthCalendar />

    <section>
      <div class="flex items-center justify-between mb-md">
        <h3 class="text-title-lg text-on-surface">我的数据</h3>
        <div class="flex bg-surface-container rounded-full p-1">
          <button
            @click="statMode = 'day'"
            :class="statMode === 'day' ? 'bg-primary text-white shadow-sm' : 'text-on-surface-variant hover:bg-surface-variant/30'"
            class="px-4 py-1 rounded-full text-label-sm font-medium transition-all"
          >日</button>
          <button
            @click="statMode = 'month'"
            :class="statMode === 'month' ? 'bg-primary text-white shadow-sm' : 'text-on-surface-variant hover:bg-surface-variant/30'"
            class="px-4 py-1 rounded-full text-label-sm font-medium transition-all"
          >月</button>
        </div>
      </div>
      <div class="grid grid-cols-2 gap-md">
        <div class="bg-soft-mint/50 rounded-DEFAULT p-md flex flex-col justify-between h-24 border border-white/50 shadow-[0_4px_20px_rgb(0,0,0,0.02)]">
          <span class="text-label-sm text-primary">连续打卡 (天)</span>
          <span class="text-display-lg-mobile text-primary">{{ stats().streak }}</span>
        </div>
        <div class="bg-pale-azure/50 rounded-DEFAULT p-md flex flex-col justify-between h-24 border border-white/50 shadow-[0_4px_20px_rgb(0,0,0,0.02)]">
          <span class="text-label-sm text-secondary">{{ stats().label }}</span>
          <span class="text-display-lg-mobile text-secondary">{{ stats().val }}</span>
        </div>
        <div class="bg-tertiary-fixed/50 rounded-DEFAULT p-md flex flex-col justify-between h-24 border border-white/50 shadow-[0_4px_20px_rgb(0,0,0,0.02)]">
          <span class="text-label-sm text-tertiary">目标完成率</span>
          <span class="text-display-lg-mobile text-tertiary">{{ stats().rate }}</span>
        </div>
        <div class="bg-surface-container-high/50 rounded-DEFAULT p-md flex flex-col justify-between h-24 border border-white/50 shadow-[0_4px_20px_rgb(0,0,0,0.02)]">
          <span class="text-label-sm text-on-surface-variant">最长连续 (天)</span>
          <span class="text-display-lg-mobile text-on-surface">28</span>
        </div>
      </div>
    </section>

    <section>
      <h3 class="text-title-lg text-on-surface mb-md">今日目标</h3>
      <div class="space-y-md">
        <TaskCard v-for="goal in goalsStore.activeGoals" :key="goal.id" :goal="goal" />
      </div>
    </section>
  </div>
</template>
