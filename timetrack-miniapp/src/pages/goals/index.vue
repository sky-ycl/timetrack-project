<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useGoalStore } from '@/stores/goal'
import type { GoalStatus, GoalFrequency } from '@/mock/types'
import GoalCard from '@/components/goal/GoalCard.vue'
import CreateGoalSheet from '@/components/goal/CreateGoalSheet.vue'

const goalStore = useGoalStore()
const createSheet = ref<InstanceType<typeof CreateGoalSheet>>()

const tabs = [
  { value: 'active' as GoalStatus, label: '进行中' },
  { value: 'completed' as GoalStatus, label: '已完成' },
  { value: 'paused' as GoalStatus, label: '已暂停' },
]

onMounted(() => goalStore.fetchAll())

const filteredGoals = computed(() =>
  goalStore.goals.filter(g => g.status === goalStore.activeTab)
)

function goDetail(goalId: string) {
  uni.navigateTo({ url: `/pages/goal-detail/index?id=${goalId}` })
}

async function onCreateGoal(data: { name: string; icon: string; color: string; frequency: GoalFrequency }) {
  await goalStore.createGoal({ ...data, status: 'active' })
  uni.showToast({ title: '目标创建成功', icon: 'success' })
}
import AppTabbar from '@/components/layout/AppTabbar.vue'
</script>

<template>
  <view class="px-safe pb-24 flex-col gap-lg" style="padding-top: calc(var(--status-bar-height) + 40px);">
    <view class="flex items-center justify-between mb-md">
      <view>
        <text class="text-headline-md text-text-main">我的目标</text>
        <text class="text-body-md text-text-muted mt-1 block">{{ goalStore.activeGoals.length }} 个进行中</text>
      </view>
    </view>

    <view class="flex gap-2 mb-md">
      <view
        v-for="t in tabs" :key="t.value"
        class="px-4 py-1.5 rounded-full text-label-sm"
        :class="goalStore.activeTab === t.value ? 'bg-primary text-white' : 'bg-surface-container-high text-text-muted'"
        @click="goalStore.activeTab = t.value"
      >
        <text>{{ t.label }}</text>
      </view>
    </view>

    <view>
      <view v-for="goal in filteredGoals" :key="goal.id" class="mb-md">
        <GoalCard
          :goal="goal"
          @tap="goDetail"
        />
      </view>
      <wd-status-tip
        v-if="filteredGoals.length === 0"
        image="content"
        :tip="`暂无${tabs.find(t => t.value === goalStore.activeTab)?.label}的目标`"
      />
    </view>

    <view class="mb-md">
      <view
        class="border-2 border-dashed border-outline-variant rounded-lg p-lg flex flex-col items-center justify-center gap-2"
        @click="createSheet?.open()"
      >
        <image src="/static/icons/add-circle.svg" mode="aspectFit" style="width: 24px; height: 24px;" />
        <text class="text-body-lg text-outline-variant text-center">创建新目标</text>
      </view>
    </view>

    <CreateGoalSheet ref="createSheet" @create="onCreateGoal" />
  </view>
  <AppTabbar />

</template>
