<script setup lang="ts">
import type { Goal } from '@/mock/types'

const props = defineProps<{ goal: Goal }>()
const emit = defineEmits<{ tap: [goalId: string] }>()
</script>

<template>
  <view class="card p-lg active:scale-[0.98] transition-transform" @click="emit('tap', goal.id)">
    <view class="flex items-center justify-between">
      <view class="flex items-center gap-md">
        <view
          class="w-12 h-12 rounded-full flex items-center justify-center"
          :style="{ backgroundColor: goal.color + '20' }"
        >
          <wd-icon :name="goal.icon" size="24px" :color="goal.color" />
        </view>
        <view>
          <text class="font-title-lg text-text-main">{{ goal.name }}</text>
          <text class="font-label-sm text-text-muted mt-1">
            连续 {{ goal.streak }} 天 · 总计 {{ goal.totalCount }} 次
          </text>
        </view>
      </view>
      <view class="flex items-center gap-1">
        <text class="font-title-lg" :style="{ color: goal.color }">{{ goal.progress }}%</text>
        <wd-icon name="arrow-right" size="20px" color="#bfcaba" />
      </view>
    </view>
    <wd-progress
      :percentage="goal.progress"
      :color="goal.color"
      :show-text="false"
      stroke-width="6px"
      class="mt-md"
    />
  </view>
</template>
