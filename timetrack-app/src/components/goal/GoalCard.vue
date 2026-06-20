<script setup lang="ts">
import type { Goal } from '@/mock/types'

defineProps<{ goal: Goal }>()
const emit = defineEmits<{ click: [id: string] }>()
</script>

<template>
  <div
    class="bg-surface-container-lowest rounded-lg p-lg shadow-[0_10px_30px_-5px_rgba(0,0,0,0.05)] flex flex-col gap-md relative overflow-hidden transition-transform active:scale-[0.98] cursor-pointer group"
    style="box-shadow: 0 10px 30px -5px rgba(0,0,0,0.05), inset 0 1px 0 0 rgba(255,255,255,0.8);"
    @click="emit('click', goal.id)"
  >
    <div class="flex items-center justify-between">
      <div class="flex items-center gap-md">
        <div class="w-12 h-12 rounded-full flex items-center justify-center" :style="{ backgroundColor: goal.bgColor, color: goal.color }">
          <span class="material-symbols-outlined">{{ goal.icon }}</span>
        </div>
        <div>
          <h3 class="text-title-lg text-on-background group-hover:text-primary transition-colors">{{ goal.name }}</h3>
          <p class="text-label-sm text-text-muted mt-1">连续 {{ goal.streak }} 天 · 总计 {{ goal.totalCount }} 次</p>
        </div>
      </div>
      <div class="flex items-center gap-1">
        <span class="text-title-lg" :style="{ color: goal.color }">{{ goal.progress }}%</span>
        <span class="material-symbols-outlined text-outline-variant text-[20px]">chevron_right</span>
      </div>
    </div>
    <div class="w-full h-3 bg-surface-container rounded-full overflow-hidden">
      <div class="h-full rounded-full" :style="{ width: goal.progress + '%', backgroundColor: goal.color }"></div>
    </div>
  </div>
</template>
