<script setup lang="ts">
import { computed } from 'vue'
import type { UserStats } from '@/mock/types'

const props = defineProps<{ stats: UserStats | null }>()

const items = computed(() => [
  { icon: '/static/icons/task-alt.svg', label: '总打卡数', value: props.stats?.totalCheckins || 0 },
  { icon: '/static/icons/trending-up.svg', label: '本月完成率', value: `${props.stats?.monthlyRate || 0}%` },
  { icon: '/static/icons/flag.svg', label: '进行中目标', value: props.stats?.activeGoals || 0 },
  { icon: '/static/icons/calendar.svg', label: '最长连续', value: props.stats?.maxStreak || 0 },
  { icon: '/static/icons/star.svg', label: '获得勋章', value: props.stats?.medals || 0 },
  { icon: '/static/icons/heart.svg', label: '收获点赞', value: props.stats?.totalLikes || 0 },
])
</script>

<template>
  <!-- Row 1 -->
  <view class="flex gap-md mb-md">
    <view class="flex-1 bg-soft-mint/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <image src="/static/icons/task-alt.svg" mode="aspectFit" style="width: 28px; height: 28px; margin-bottom: 8px;" />
      <text class="text-headline-md text-text-main">{{ items[0].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[0].label }}</text>
    </view>
    <view class="flex-1 bg-pale-azure/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <image src="/static/icons/trending-up.svg" mode="aspectFit" style="width: 28px; height: 28px; margin-bottom: 8px;" />
      <text class="text-headline-md text-text-main">{{ items[1].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[1].label }}</text>
    </view>
  </view>
  <!-- Row 2 -->
  <view class="flex gap-md mb-md">
    <view class="flex-1 bg-tertiary-fixed/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <image src="/static/icons/flag.svg" mode="aspectFit" style="width: 28px; height: 28px; margin-bottom: 8px;" />
      <text class="text-headline-md text-text-main">{{ items[2].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[2].label }}</text>
    </view>
    <view class="flex-1 bg-surface-container-high/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <image src="/static/icons/calendar.svg" mode="aspectFit" style="width: 28px; height: 28px; margin-bottom: 8px;" />
      <text class="text-headline-md text-text-main">{{ items[3].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[3].label }}</text>
    </view>
  </view>
  <!-- Row 3 -->
  <view class="flex gap-md">
    <view class="flex-1 bg-tertiary-fixed/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <image src="/static/icons/star.svg" mode="aspectFit" style="width: 28px; height: 28px; margin-bottom: 8px;" />
      <text class="text-headline-md text-text-main">{{ items[4].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[4].label }}</text>
    </view>
    <view class="flex-1 bg-error-container/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <image src="/static/icons/heart.svg" mode="aspectFit" style="width: 28px; height: 28px; margin-bottom: 8px;" />
      <text class="text-headline-md text-text-main">{{ items[5].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[5].label }}</text>
    </view>
  </view>
</template>
