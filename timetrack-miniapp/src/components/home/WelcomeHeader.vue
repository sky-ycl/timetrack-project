<script setup lang="ts">
import type { User } from '@/mock/types'

const props = defineProps<{ user: User | null }>()
</script>

<template>
  <view class="flex items-center gap-sm">
    <wd-avatar :src="user?.avatar" size="40px" />
    <text class="font-display-lg text-primary">{{ user?.nickname || '加油' }}</text>
    <view class="ml-auto">
      <wd-badge :value="3">
        <wd-icon name="notification" size="24px" />
      </wd-badge>
    </view>
  </view>
</template>
