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
  <wd-grid :column="2" :gap="12">
    <view
      v-for="item in items" :key="item.label"
      class="card rounded-[20px] p-md flex flex-col items-center justify-center text-center"
    >
      <wd-icon :name="item.icon" size="28px" :color="item.color" />
      <text class="text-headline-md text-text-main">{{ item.value }}</text>
      <text class="text-label-sm text-text-muted mt-1">{{ item.label }}</text>
    </view>
  </wd-grid>
</template>
