<script setup lang="ts">
import type { Goal } from '@/mock/types'
import { ref } from 'vue'

const props = defineProps<{ goal: Goal }>()
const emit = defineEmits<{ checkin: [goalId: string] }>()

const checked = ref(false)

function handleCheckin() {
  if (checked.value) return
  checked.value = true
  emit('checkin', props.goal.id)
}
</script>

<template>
  <view class="card p-md flex items-center justify-between">
    <view class="flex items-center gap-md">
      <view
        class="w-12 h-12 rounded-full flex items-center justify-center"
        :style="{ backgroundColor: goal.color + '20' }"
      >
        <wd-icon :name="goal.icon" size="24px" :color="goal.color" />
      </view>
      <view>
        <text class="text-body-lg text-text-main">{{ goal.name }}</text>
        <text class="text-label-sm text-text-muted mt-1">已坚持 {{ goal.streak }} 天</text>
      </view>
    </view>
    <wd-button
      size="small"
      :type="checked ? 'info' : 'primary'"
      round
      @click="handleCheckin"
    >
      {{ checked ? '已打卡' : '打卡' }}
    </wd-button>
  </view>
</template>
