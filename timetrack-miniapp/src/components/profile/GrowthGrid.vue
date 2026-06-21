<script setup lang="ts">
import { computed } from 'vue'
import type { UserStats } from '@/mock/types'

const props = defineProps<{ stats: UserStats | null }>()

const items = computed(() => [
  { icon: 'check', label: '总打卡数', value: props.stats?.totalCheckins || 0, color: '#58cafe' },
  { icon: 'trending-up', label: '本月完成率', value: `${props.stats?.monthlyRate || 0}%`, color: '#66BB6A' },
  { icon: 'flag', label: '进行中目标', value: props.stats?.activeGoals || 0, color: '#4FC3F7' },
  { icon: 'calendar', label: '最长连续', value: props.stats?.maxStreak || 0, color: '#126d27' },
  { icon: 'star', label: '获得勋章', value: props.stats?.medals || 0, color: '#f884ae' },
  { icon: 'heart', label: '收获点赞', value: props.stats?.totalLikes || 0, color: '#ba1a1a' },
])
</script>

<template>
  <!-- Row 1 -->
  <view class="flex gap-md mb-md">
    <view class="flex-1 bg-soft-mint/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <wd-icon name="check" size="28px" color="#58cafe" />
      <text class="text-headline-md text-text-main">{{ items[0].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[0].label }}</text>
    </view>
    <view class="flex-1 bg-pale-azure/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <wd-icon name="trending-up" size="28px" color="#66BB6A" />
      <text class="text-headline-md text-text-main">{{ items[1].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[1].label }}</text>
    </view>
  </view>
  <!-- Row 2 -->
  <view class="flex gap-md mb-md">
    <view class="flex-1 bg-tertiary-fixed/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <wd-icon name="flag" size="28px" color="#4FC3F7" />
      <text class="text-headline-md text-text-main">{{ items[2].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[2].label }}</text>
    </view>
    <view class="flex-1 bg-surface-container-high/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <wd-icon name="calendar" size="28px" color="#126d27" />
      <text class="text-headline-md text-text-main">{{ items[3].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[3].label }}</text>
    </view>
  </view>
  <!-- Row 3 -->
  <view class="flex gap-md">
    <view class="flex-1 bg-tertiary-fixed/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <wd-icon name="star" size="28px" color="#f884ae" />
      <text class="text-headline-md text-text-main">{{ items[4].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[4].label }}</text>
    </view>
    <view class="flex-1 bg-error-container/50 rounded-DEFAULT p-md flex flex-col items-center justify-center text-center h-24">
      <wd-icon name="heart" size="28px" color="#ba1a1a" />
      <text class="text-headline-md text-text-main">{{ items[5].value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ items[5].label }}</text>
    </view>
  </view>
</template>
