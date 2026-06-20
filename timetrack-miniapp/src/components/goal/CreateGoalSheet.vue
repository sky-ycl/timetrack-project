<script setup lang="ts">
import { ref } from 'vue'
import type { GoalFrequency } from '@/mock/types'

const emit = defineEmits<{
  create: [data: { name: string; icon: string; color: string; frequency: GoalFrequency }]
}>()

const visible = ref(false)
const name = ref('')
const selectedIcon = ref('menu_book')
const selectedColor = ref('#66BB6A')
const frequency = ref<GoalFrequency>('daily')

const iconOptions = [
  { icon: 'menu_book', color: '#66BB6A' },
  { icon: 'fitness_center', color: '#58cafe' },
  { icon: 'bed', color: '#E65100' },
  { icon: 'language', color: '#4A148C' },
  { icon: 'water_drop', color: '#4FC3F7' },
]

function open() { visible.value = true }
function close() { visible.value = false }

function handleCreate() {
  if (!name.value.trim()) return
  emit('create', { name: name.value.trim(), icon: selectedIcon.value, color: selectedColor.value, frequency: frequency.value })
  name.value = ''
  visible.value = false
}

defineExpose({ open, close })
</script>

<template>
  <wd-popup v-model="visible" position="bottom" :safe-area-inset-bottom="true">
    <view class="p-lg">
      <text class="font-headline-md text-text-main mb-lg block">创建新目标</text>

      <view class="mb-lg">
        <text class="font-label-sm text-text-muted mb-xs block">目标名称</text>
        <wd-input v-model="name" placeholder="例如：每日早起阅读" clearable />
      </view>

      <view class="mb-lg">
        <text class="font-label-sm text-text-muted mb-xs block">选择图标</text>
        <view class="flex gap-md">
          <view
            v-for="opt in iconOptions"
            :key="opt.icon"
            class="w-[52px] h-[52px] rounded-full flex items-center justify-center"
            :class="selectedIcon === opt.icon ? 'ring-2 ring-primary ring-offset-2' : ''"
            :style="{ backgroundColor: opt.color + '20' }"
            @click="selectedIcon = opt.icon; selectedColor = opt.color"
          >
            <wd-icon :name="opt.icon" size="28px" :color="opt.color" />
          </view>
        </view>
      </view>

      <view class="mb-xl">
        <text class="font-label-sm text-text-muted mb-xs block">打卡频率</text>
        <wd-radio-group v-model="frequency" shape="button">
          <wd-radio value="daily">每天</wd-radio>
          <wd-radio value="weekday">工作日</wd-radio>
          <wd-radio value="custom">自定义</wd-radio>
        </wd-radio-group>
      </view>

      <wd-button block type="primary" size="large" round @click="handleCreate">
        保存目标
      </wd-button>
    </view>
  </wd-popup>
</template>
