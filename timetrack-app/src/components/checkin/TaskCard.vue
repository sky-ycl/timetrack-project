<script setup lang="ts">
import { ref } from 'vue'
import type { Goal } from '@/mock/types'
import { useCheckinsStore } from '@/stores/checkins'

const props = defineProps<{ goal: Goal }>()
const store = useCheckinsStore()
const checked = ref(false)

function doCheckin() {
  store.addCheckin({
    id: 'c' + Date.now(),
    goalId: props.goal.id,
    date: new Date().toISOString().slice(0, 10),
    content: '',
    mood: 'neutral',
    images: [],
    isPublic: true,
    tags: [],
    createdAt: new Date().toISOString(),
  })
  checked.value = true
}
</script>

<template>
  <div class="bg-surface-container-lowest rounded-lg p-md flex items-center justify-between shadow-[0_4px_20px_rgb(0,0,0,0.03)] border border-surface-variant/20">
    <div class="flex items-center gap-md">
      <div class="w-12 h-12 rounded-full flex items-center justify-center" :style="{ backgroundColor: goal.bgColor, color: goal.color }">
        <span class="material-symbols-outlined">{{ goal.icon }}</span>
      </div>
      <div>
        <h4 class="text-body-lg font-medium text-on-surface">{{ goal.name }}</h4>
        <p class="text-label-sm text-text-muted mt-1">已坚持 {{ goal.streak }} 天</p>
      </div>
    </div>
    <button
      @click="doCheckin"
      :class="checked ? 'bg-surface-variant text-text-muted shadow-none' : 'bg-gradient-to-r from-active-green to-primary-container text-white shadow-[0_4px_10px_rgb(102,187,106,0.3)]'"
      class="px-5 py-2 rounded-full text-label-sm active:scale-95 transition-all"
      :disabled="checked"
    >
      {{ checked ? '已打卡 ✓' : '打卡' }}
    </button>
  </div>
</template>
