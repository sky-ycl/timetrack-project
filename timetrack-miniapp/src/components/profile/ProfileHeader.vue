<script setup lang="ts">
import type { User } from '@/mock/types'

const props = defineProps<{ user: User | null }>()
const emit = defineEmits<{ edit: [] }>()
</script>

<template>
  <view class="card p-lg flex flex-col items-center text-center">
    <view class="relative" @click="emit('edit')">
      <wd-avatar :src="user?.avatar" size="96px" />
    </view>
    <view class="flex items-center gap-xs mt-sm">
      <text class="text-title-lg text-text-main">{{ user?.nickname || '未知' }}</text>
      <wd-icon name="edit" size="16px" @click="emit('edit')" />
    </view>
    <text class="text-body-md text-text-muted">ID: {{ user?.id }}</text>
    <view class="bg-soft-mint/30 rounded-full px-lg py-sm mt-md flex items-center gap-xs">
      <wd-icon name="fire" size="20px" color="#126d27" />
      <text class="text-body-md text-primary">连续打卡 {{ user?.streak || 0 }} 天</text>
    </view>
  </view>
</template>
