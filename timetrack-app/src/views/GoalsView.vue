<script setup lang="ts">
import { ref } from 'vue'
import { useGoalsStore } from '@/stores/goals'
import GoalCard from '@/components/goal/GoalCard.vue'
import CreateGoalSheet from '@/components/goal/CreateGoalSheet.vue'
import type { Goal } from '@/mock/types'

const store = useGoalsStore()
const filter = ref<Goal['status']>('active')
const showCreate = ref(false)

const filters: { key: Goal['status']; label: string }[] = [
  { key: 'active', label: '进行中' },
  { key: 'completed', label: '已完成' },
  { key: 'paused', label: '已暂停' },
]

function filteredGoals() {
  return store.getGoalsByStatus(filter.value)
}

function onGoalClick(id: string) {
  // Stub: navigate to goal detail later
}
</script>

<template>
  <div class="px-safe py-lg">
    <section class="flex flex-col gap-4 mb-6">
      <div class="flex justify-between items-end">
        <div>
          <h2 class="text-headline-md text-on-background">我的目标</h2>
          <p class="text-body-md text-text-muted mt-1">{{ store.activeGoals.length }} 个进行中</p>
        </div>
      </div>
      <div class="flex gap-2">
        <button v-for="f in filters" :key="f.key" @click="filter = f.key"
          :class="filter === f.key ? 'bg-primary text-on-primary shadow-sm' : 'bg-surface-container-high text-on-surface-variant hover:bg-surface-variant'"
          class="px-4 py-1.5 rounded-full text-label-sm transition-colors">{{ f.label }}</button>
      </div>
    </section>

    <section class="flex flex-col gap-md">
      <GoalCard v-for="goal in filteredGoals()" :key="goal.id" :goal="goal" @click="onGoalClick" />

      <button @click="showCreate = true"
        class="w-full bg-transparent border-2 border-dashed border-outline-variant rounded-lg p-lg flex flex-col items-center justify-center gap-2 hover:bg-surface-container-low transition-colors mt-4">
        <div class="w-10 h-10 rounded-full bg-surface-container flex items-center justify-center text-on-surface-variant">
          <span class="material-symbols-outlined">add</span>
        </div>
        <span class="text-title-lg text-on-surface-variant">创建新目标</span>
      </button>
    </section>

    <CreateGoalSheet v-if="showCreate" @close="showCreate = false" />
  </div>
</template>
