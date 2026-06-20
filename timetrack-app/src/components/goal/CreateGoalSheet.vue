<script setup lang="ts">
import { ref } from 'vue'
import { useGoalsStore } from '@/stores/goals'

const emit = defineEmits<{ close: [] }>()
const store = useGoalsStore()

const name = ref('')
const selectedIcon = ref('menu_book')
const frequency = ref<'daily' | 'weekday' | 'custom'>('daily')

const icons = [
  { name: 'menu_book', bg: 'bg-soft-mint', color: 'text-primary' },
  { name: 'fitness_center', bg: 'bg-pale-azure', color: 'text-secondary' },
  { name: 'bed', bg: 'bg-[#FFF3E0]', color: 'text-[#E65100]' },
  { name: 'language', bg: 'bg-[#F3E5F5]', color: 'text-[#4A148C]' },
  { name: 'water_drop', bg: 'bg-surface-container', color: 'text-on-surface-variant' },
]

function save() {
  if (!name.value.trim()) return
  store.addGoal({
    id: 'g' + Date.now(),
    name: name.value.trim(),
    icon: selectedIcon.value,
    color: '#126d27',
    bgColor: '#E8F5E9',
    frequency: frequency.value,
    status: 'active',
    streak: 0,
    totalCount: 0,
    progress: 0,
    createdAt: new Date().toISOString(),
  })
  emit('close')
}
</script>

<template>
  <div class="fixed inset-0 z-[60] flex items-end">
    <div class="absolute inset-0 bg-black/40" @click="emit('close')"></div>
    <div class="relative w-full bg-surface-container-lowest rounded-t-[32px] p-6 pb-safe max-h-[85vh] overflow-y-auto">
      <div class="flex justify-center mb-6">
        <div class="w-12 h-1.5 bg-outline-variant/50 rounded-full"></div>
      </div>
      <div class="flex items-center justify-between mb-6">
        <h3 class="text-headline-md text-on-background">创建新目标</h3>
        <button @click="emit('close')" class="w-8 h-8 flex items-center justify-center text-on-surface-variant hover:bg-surface-container rounded-full">
          <span class="material-symbols-outlined">close</span>
        </button>
      </div>
      <div class="flex flex-col gap-6">
        <div class="flex flex-col gap-3">
          <label class="text-[16px] font-semibold text-on-surface">目标名称</label>
          <input v-model="name" class="w-full bg-surface-container-low border border-outline-variant/30 rounded-xl px-4 py-4 text-body-lg focus:ring-2 focus:ring-primary focus:border-primary outline-none" placeholder="例如：每日早起阅读" />
        </div>
        <div class="flex flex-col gap-3">
          <label class="text-[16px] font-semibold text-on-surface">选择图标</label>
          <div class="flex gap-4 overflow-x-auto pb-2 scrollbar-hide">
            <button v-for="icon in icons" :key="icon.name" @click="selectedIcon = icon.name" type="button"
              class="w-[52px] h-[52px] shrink-0 rounded-full flex items-center justify-center transition-all"
              :class="[icon.bg, icon.color, selectedIcon === icon.name ? 'ring-2 ring-primary ring-offset-2' : '']">
              <span class="material-symbols-outlined text-[28px]">{{ icon.name }}</span>
            </button>
          </div>
        </div>
        <div class="flex flex-col gap-3">
          <label class="text-[16px] font-semibold text-on-surface">打卡频率</label>
          <div class="grid grid-cols-3 gap-3">
            <button @click="frequency = 'daily'" :class="frequency === 'daily' ? 'bg-primary text-on-primary' : 'bg-surface-container-low text-on-surface-variant border border-outline-variant/30'" class="py-3 rounded-xl text-[15px] font-semibold" type="button">每天</button>
            <button @click="frequency = 'weekday'" :class="frequency === 'weekday' ? 'bg-primary text-on-primary' : 'bg-surface-container-low text-on-surface-variant border border-outline-variant/30'" class="py-3 rounded-xl text-[15px] font-semibold" type="button">工作日</button>
            <button @click="frequency = 'custom'" :class="frequency === 'custom' ? 'bg-primary text-on-primary' : 'bg-surface-container-low text-on-surface-variant border border-outline-variant/30'" class="py-3 rounded-xl text-[15px] font-semibold" type="button">自定义</button>
          </div>
        </div>
        <button @click="save" class="w-full bg-active-green text-white py-4 rounded-xl text-title-lg shadow-[0_4px_14px_0_rgba(102,187,106,0.39)] active:scale-[0.98] transition-all">保存目标</button>
      </div>
    </div>
  </div>
</template>
