<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useGoalStore } from '@/stores/goal'
import AppNavbar from '@/components/layout/AppNavbar.vue'

const goalStore = useGoalStore()
onMounted(() => goalStore.fetchAll())

const goalId = ref('')
onLoad((query: any) => {
  goalId.value = query?.id || ''
})
const goal = computed(() => goalStore.goals.find(g => g.id === goalId.value))
</script>

<template>
  <view class="px-safe py-md pb-24" v-if="goal">
    <AppNavbar :title="goal.name" show-back />
    <view class="card p-lg flex-col gap-md">
      <view class="flex items-center gap-md">
        <view class="w-16 h-16 rounded-full flex items-center justify-center" :style="{ backgroundColor: goal.color + '20' }">
          <wd-icon :name="goal.icon" size="36px" :color="goal.color" />
        </view>
        <view>
          <text class="text-headline-md text-text-main">{{ goal.name }}</text>
          <text class="text-body-md text-text-muted">连续 {{ goal.streak }} 天 · 总计 {{ goal.totalCount }} 次</text>
        </view>
      </view>
      <wd-progress :percentage="goal.progress" :color="goal.color" stroke-width="8px" />
      <text class="text-label-sm text-text-muted">完成进度 {{ goal.progress }}%</text>
    </view>
    <!-- check-in history list here -->
  </view>
</template>
