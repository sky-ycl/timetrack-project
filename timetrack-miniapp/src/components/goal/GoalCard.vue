<script setup lang="ts">
import type { Goal } from '@/mock/types'

const props = defineProps<{ goal: Goal }>()
const emit = defineEmits<{ tap: [goalId: string] }>()

// Map icon names to local SVG paths
const iconMap: Record<string, string> = {
  'menu_book': '/static/icons/menu-book.svg',
  'fitness_center': '/static/icons/fitness-center.svg',
  'bed': '/static/icons/bed.svg',
  'language': '/static/icons/language.svg',
}
</script>

<template>
  <view class="card p-lg active:scale-[0.98] transition-transform" @click="emit('tap', goal.id)">
    <view class="flex items-center justify-between">
      <view class="flex items-center gap-md">
        <view
          class="w-12 h-12 rounded-full flex items-center justify-center"
          :style="{ backgroundColor: goal.color + '20' }"
        >
          <image :src="iconMap[goal.icon] || '/static/icons/add-circle.svg'" mode="aspectFit" style="width: 24px; height: 24px;" />
        </view>
        <view>
          <text class="text-title-lg text-text-main">{{ goal.name }}</text>
          <text class="text-label-sm text-text-muted mt-1">
            连续 {{ goal.streak }} 天 · 总计 {{ goal.totalCount }} 次
          </text>
        </view>
      </view>
      <view class="flex items-center gap-1">
        <text class="text-title-lg" :style="{ color: goal.color }">{{ goal.progress }}%</text>
        <image src="/static/icons/arrow-right.svg" mode="aspectFit" style="width: 20px; height: 20px;" />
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
