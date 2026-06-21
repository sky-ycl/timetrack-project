<script setup lang="ts">
import { onMounted } from 'vue'
import { useHomeDashboard } from '@/composables/useHomeDashboard'
import { useGoalStore } from '@/stores/goal'
import WelcomeHeader from '@/components/home/WelcomeHeader.vue'
import CalendarView from '@/components/home/CalendarView.vue'
import StatsGrid from '@/components/home/StatsGrid.vue'
import TodoTaskItem from '@/components/home/TodoTaskItem.vue'

const { user, todayTasks, calendarRecords, fetchAll } = useHomeDashboard()
const goalStore = useGoalStore()

onMounted(() => fetchAll())

function onCheckin(goalId: string) {
  goalStore.checkin(goalId)
  uni.showToast({ title: '打卡成功！', icon: 'success' })
}
import AppTabbar from '@/components/layout/AppTabbar.vue'
</script>

<template>
  <view class="px-safe pt-lg pb-24 max-w-[600px] mx-auto flex-col gap-xl">
    <WelcomeHeader :user="user" />
    <CalendarView :records="calendarRecords" />
    <StatsGrid />

    <view>
      <text class="text-title-lg text-text-main mb-md block">今日目标</text>
      <view class="flex-col gap-md">
        <TodoTaskItem
          v-for="goal in todayTasks"
          :key="goal.id"
          :goal="goal"
          @checkin="onCheckin"
        />
        <wd-status-tip
          v-if="todayTasks.length === 0"
          image="content"
          tip="暂无进行中的目标"
        />
      </view>
    </view>
  </view>
  <AppTabbar />

</template>
