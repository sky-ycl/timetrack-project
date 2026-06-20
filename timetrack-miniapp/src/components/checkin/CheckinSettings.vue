<script setup lang="ts">
import { ref } from 'vue'

const isPublic = ref(true)
const selectedTag = ref('#日常')
const reminderTime = ref('')

const tags = ['#日常', '#打卡', '#进步', '#极简生活', '#每日晨读']
</script>

<template>
  <view class="card overflow-hidden">
    <view class="flex items-center justify-between p-md border-b border-outline-variant/20">
      <view class="flex items-center gap-sm">
        <wd-icon name="public" size="20px" />
        <text class="font-body-lg">公开可见</text>
      </view>
      <wd-switch v-model="isPublic" active-color="#66BB6A" />
    </view>
    <view class="flex items-center justify-between p-md border-b border-outline-variant/20" @click="/* open tag sheet */">
      <view class="flex items-center gap-sm">
        <wd-icon name="tag" size="20px" />
        <text class="font-body-lg">添加标签</text>
      </view>
      <view class="flex items-center gap-xs">
        <text class="font-body-md text-text-muted">{{ selectedTag }}</text>
        <wd-icon name="arrow-right" size="16px" color="#bfcaba" />
      </view>
    </view>
    <view class="flex items-center justify-between p-md" @click="/* open time picker */">
      <view class="flex items-center gap-sm">
        <wd-icon name="alarm" size="20px" />
        <text class="font-body-lg">打卡提醒</text>
      </view>
      <wd-icon name="arrow-right" size="16px" color="#bfcaba" />
    </view>
  </view>
</template>
