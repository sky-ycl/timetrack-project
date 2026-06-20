<template>
  <view class="page">
    <view class="section">
      <view class="section-header">
        <text class="section-title">我的目标</text>
        <text class="section-subtitle">{{ activeGoals.length }} 个进行中</text>
      </view>
      <view class="filter-tabs">
        <text v-for="f in filters" :key="f.key" class="filter-tab" :class="{ active: filter === f.key }" @tap="filter = f.key">{{ f.label }}</text>
      </view>
    </view>

    <view class="goal-list">
      <view class="goal-card" v-for="goal in filteredGoals" :key="goal.id" @tap="onGoalTap(goal.id)">
        <view class="goal-header">
          <view class="goal-left">
            <view class="goal-icon" :style="{ backgroundColor: goal.bgColor, color: goal.color }">
              <text class="icon-text">{{ goal.icon }}</text>
            </view>
            <view class="goal-info">
              <text class="goal-name">{{ goal.name }}</text>
              <text class="goal-meta">连续 {{ goal.streak }} 天 · 总计 {{ goal.totalCount }} 次</text>
            </view>
          </view>
          <view class="goal-right">
            <text class="goal-progress" :style="{ color: goal.color }">{{ goal.progress }}%</text>
          </view>
        </view>
        <view class="progress-bar">
          <view class="progress-fill" :style="{ width: goal.progress + '%', backgroundColor: goal.color }"></view>
        </view>
      </view>
    </view>

    <view class="add-btn" @tap="showCreate = true">
      <text class="add-icon">+</text>
      <text class="add-text">创建新目标</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useGoalsStore } from '@/stores/goals'
import type { Goal } from '@/mock/types'

const store = useGoalsStore()
const filter = ref<Goal['status']>('active')
const showCreate = ref(false)

const filters = [
  { key: 'active' as const, label: '进行中' },
  { key: 'completed' as const, label: '已完成' },
  { key: 'paused' as const, label: '已暂停' },
]

const activeGoals = computed(() => store.activeGoals)
const filteredGoals = computed(() => store.getGoalsByStatus(filter.value))

function onGoalTap(id: string) {
  uni.showToast({ title: '目标详情开发中', icon: 'none' })
}
</script>

<style scoped>
.page { padding: 24rpx; padding-bottom: 200rpx; }
.section { margin-bottom: 24rpx; }
.section-header { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 16rpx; }
.section-title { font-size: 48rpx; font-weight: 600; color: #1a1c1a; }
.section-subtitle { font-size: 28rpx; color: #7F8C8D; }

.filter-tabs { display: flex; gap: 16rpx; margin-top: 24rpx; }
.filter-tab {
  padding: 12rpx 32rpx; border-radius: 9999rpx; font-size: 24rpx;
  background: #e9e8e5; color: #40493e;
}
.filter-tab.active { background: #126d27; color: #ffffff; }

.goal-list { display: flex; flex-direction: column; gap: 24rpx; }
.goal-card {
  background: #ffffff; border-radius: 32rpx; padding: 32rpx;
  box-shadow: 0 10px 30px -5px rgba(0,0,0,0.05);
  display: flex; flex-direction: column; gap: 24rpx;
}
.goal-header { display: flex; justify-content: space-between; align-items: center; }
.goal-left { display: flex; align-items: center; gap: 24rpx; }
.goal-icon { width: 96rpx; height: 96rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; }
.icon-text { font-size: 44rpx; }
.goal-info { display: flex; flex-direction: column; }
.goal-name { font-size: 36rpx; font-weight: 600; color: #1a1c1a; }
.goal-meta { font-size: 24rpx; color: #7F8C8D; margin-top: 4rpx; }
.goal-right { display: flex; align-items: center; gap: 8rpx; }
.goal-progress { font-size: 36rpx; font-weight: 600; }

.progress-bar { width: 100%; height: 12rpx; background: #efeeeb; border-radius: 9999rpx; overflow: hidden; }
.progress-fill { height: 100%; border-radius: 9999rpx; }

.add-btn {
  margin-top: 32rpx; padding: 48rpx;
  border: 4rpx dashed #bfcaba; border-radius: 16rpx;
  display: flex; flex-direction: column; align-items: center; gap: 16rpx;
}
.add-icon { font-size: 48rpx; color: #40493e; }
.add-text { font-size: 36rpx; font-weight: 600; color: #40493e; }
</style>
