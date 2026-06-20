<script setup lang="ts">
import type { Mood } from '@/mock/types'

const model = defineModel<Mood>({ default: 'neutral' })

const moods: { key: Mood; label: string; icon: string; color: string }[] = [
  { key: 'happy', label: '开心', icon: 'smile', color: '#66BB6A' },
  { key: 'calm', label: '平静', icon: 'smile', color: '#4FC3F7' },
  { key: 'neutral', label: '一般', icon: 'smile', color: '#126d27' },
  { key: 'tired', label: '疲惫', icon: 'smile', color: '#707a6d' },
  { key: 'sad', label: '低落', icon: 'smile', color: '#006688' },
]
</script>

<template>
  <view class="card p-md">
    <text class="text-body-md text-text-muted mb-md block">今日心情</text>
    <view class="flex justify-between px-sm">
      <view
        v-for="m in moods" :key="m.key"
        class="flex flex-col items-center gap-xs"
        :class="model === m.key ? '' : 'opacity-40'"
        @click="model = m.key"
      >
        <wd-icon :name="m.icon" size="32px" :color="model === m.key ? m.color : '#bfcaba'" />
        <text class="text-label-sm" :class="model === m.key ? 'text-primary font-bold' : 'text-text-muted'">
          {{ m.label }}
        </text>
      </view>
    </view>
  </view>
</template>
