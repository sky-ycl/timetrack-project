<script setup lang="ts">
import { useStats } from '@/composables/useStats'

const { mode, statStreak, statTotal, statTotalLabel, statRate, statMaxStreak, toggleMode } = useStats()
</script>

<template>
  <view>
    <view class="flex items-center justify-between mb-md">
      <text class="text-title-lg text-text-main">我的数据</text>
      <view class="flex bg-surface-container rounded-full p-1">
        <text
          class="px-4 py-1 rounded-full text-label-sm"
          :class="mode === 'day' ? 'bg-primary text-white' : 'text-text-muted'"
          @click="toggleMode"
        >日</text>
        <text
          class="px-4 py-1 rounded-full text-label-sm"
          :class="mode === 'month' ? 'bg-primary text-white' : 'text-text-muted'"
          @click="toggleMode"
        >月</text>
      </view>
    </view>

    <view class="flex flex-wrap" style="margin: -8px;">
      <view class="bg-soft-mint/50 rounded-DEFAULT p-md flex flex-col justify-between h-24" style="width: calc(50% - 16px); margin: 8px;">
        <text class="text-label-sm text-primary">连续打卡 (天)</text>
        <text class="text-display-lg text-primary">{{ statStreak }}</text>
      </view>
      <view class="bg-pale-azure/50 rounded-DEFAULT p-md flex flex-col justify-between h-24" style="width: calc(50% - 16px); margin: 8px;">
        <text class="text-label-sm text-secondary">{{ statTotalLabel }}</text>
        <text class="text-display-lg text-secondary">{{ statTotal }}</text>
      </view>
      <view class="bg-tertiary-fixed/50 rounded-DEFAULT p-md flex flex-col justify-between h-24" style="width: calc(50% - 16px); margin: 8px;">
        <text class="text-label-sm text-tertiary">目标完成率</text>
        <text class="text-display-lg text-tertiary">{{ statRate }}</text>
      </view>
      <view class="bg-surface-container-high/50 rounded-DEFAULT p-md flex flex-col justify-between h-24" style="width: calc(50% - 16px); margin: 8px;">
        <text class="text-label-sm text-text-muted">最长连续 (天)</text>
        <text class="text-display-lg text-text-main">{{ statMaxStreak }}</text>
      </view>
    </view>
  </view>
</template>
