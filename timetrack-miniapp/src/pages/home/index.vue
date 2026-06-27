<script setup lang="ts">
import { onMounted } from 'vue'
import { useHomeDashboard } from '@/composables/useHomeDashboard'
import { useGoalStore } from '@/stores/goal'
import { useUserStore } from '@/stores/user'
import WelcomeHeader from '@/components/home/WelcomeHeader.vue'
import CalendarView from '@/components/home/CalendarView.vue'
import StatsGrid from '@/components/home/StatsGrid.vue'
import TodoTaskItem from '@/components/home/TodoTaskItem.vue'
import AppTabbar from '@/components/layout/AppTabbar.vue'

const { user, todayTasks, calendarRecords, fetchAll } = useHomeDashboard()
const goalStore = useGoalStore()
const userStore = useUserStore()

onMounted(() => {
  // 未登录时不请求数据，由 api/index.ts 的 401 处理跳转登录页
  if (userStore.isLoggedIn) {
    fetchAll()
  }
})

function onCheckin(goalId: string) {
  goalStore.checkin(goalId)
  uni.showToast({ title: '打卡成功！', icon: 'success' })
}
</script>

<template>
  <view class="px-safe pb-24 max-w-[600px] mx-auto" style="padding-top: calc(var(--status-bar-height) + 40px);">
    <view class="mb-xl">
      <WelcomeHeader :user="user" />
    </view>
    <view class="mb-xl">
      <CalendarView :records="calendarRecords" />
    </view>
    <view class="mb-xl">
      <StatsGrid />
    </view>

    <view>
      <text class="text-title-lg text-text-main mb-md block">今日目标</text>
      <view>
        <view v-for="goal in todayTasks" :key="goal.id" class="mb-md">
          <TodoTaskItem
            :goal="goal"
            @checkin="onCheckin"
          />
        </view>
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
