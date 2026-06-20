<script setup lang="ts">
import { ref } from 'vue'
import { useCheckinStore } from '@/stores/checkin'
import { useCharCounter } from '@/composables/useCharCounter'
import type { Mood } from '@/mock/types'
import AppNavbar from '@/components/layout/AppNavbar.vue'
import MoodSelector from '@/components/checkin/MoodSelector.vue'
import CheckinSettings from '@/components/checkin/CheckinSettings.vue'

const checkinStore = useCheckinStore()
const { text, remaining } = useCharCounter(500)
const mood = ref<Mood>('neutral')
const images = ref<string[]>([])

async function handlePublish() {
  if (!text.value.trim()) { uni.showToast({ title: '请输入内容', icon: 'none' }); return }
  await checkinStore.publish({
    mood: mood.value,
    content: text.value,
    images: images.value,
    isPublic: true,
    tags: ['#日常'],
  })
  uni.showToast({ title: '发布成功！', icon: 'success' })
  setTimeout(() => uni.navigateBack(), 1500)
}
import AppTabbar from '@/components/layout/AppTabbar.vue'
</script>

<template>
  <view class="px-safe py-md pb-24">
    <AppNavbar title="发布打卡" show-back />
    <view class="flex-col gap-lg mt-lg">
      <view class="card p-lg">
        <wd-textarea v-model="text" placeholder="记录今天的收获与心情..." :maxlength="500" :rows="5" />
        <text class="text-label-sm text-text-muted text-right block mt-sm">{{ text.length }}/500</text>
      </view>

      <view class="flex gap-md">
        <view class="flex-1 h-24 rounded-lg bg-soft-mint/30 border border-dashed border-primary-fixed-dim flex items-center justify-center gap-xs">
          <wd-icon name="image" size="24px" color="#126d27" />
          <text class="text-label-sm text-primary">照片</text>
        </view>
        <view class="flex-1 h-24 rounded-lg bg-surface-variant/30 border border-dashed border-outline-variant flex items-center justify-center gap-xs">
          <wd-icon name="video" size="24px" color="#707a6d" />
          <text class="text-label-sm text-text-muted">视频</text>
        </view>
      </view>

      <MoodSelector v-model="mood" />
      <CheckinSettings />

      <wd-button block type="primary" size="large" round @click="handlePublish">
        <wd-icon name="send" size="20px" color="#fff" />
        <text class="ml-sm">发布打卡</text>
      </wd-button>
    </view>
  </view>
  <AppTabbar />

</template>
