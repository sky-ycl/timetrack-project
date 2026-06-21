<script setup lang="ts">
import { ref } from 'vue'
import { useCheckinStore } from '@/stores/checkin'
import { useCharCounter } from '@/composables/useCharCounter'
import type { Mood } from '@/mock/types'
import AppNavbar from '@/components/layout/AppNavbar.vue'
import MoodSelector from '@/components/checkin/MoodSelector.vue'
import CheckinSettings from '@/components/checkin/CheckinSettings.vue'

const checkinStore = useCheckinStore()
const { text } = useCharCounter(500)
const mood = ref<Mood>('neutral')
const fileList = ref<any[]>([])

// Upload success callback
function onUploadSuccess(res: any) {
  fileList.value.push(res.file)
}

// Upload fail callback
function onUploadFail(_err: any) {
  uni.showToast({ title: '上传失败', icon: 'error' })
}

// Delete file callback
function onUploadDelete(res: any) {
  fileList.value.splice(res.index, 1)
}

async function handlePublish() {
  if (!text.value.trim()) { uni.showToast({ title: '请输入内容', icon: 'none' }); return }
  await checkinStore.publish({
    mood: mood.value,
    content: text.value,
    images: fileList.value.map(f => f.url || f.path),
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

      <!-- 照片上传 -->
      <view class="card p-md">
        <text class="text-label-sm text-text-muted mb-sm block">照片</text>
        <wd-upload
          :file-list="fileList"
          :limit="9"
          action=""
          accept="image"
          @success="onUploadSuccess"
          @fail="onUploadFail"
          @delete="onUploadDelete"
        />
      </view>

      <!-- 视频上传 -->
      <view class="card p-md">
        <text class="text-label-sm text-text-muted mb-sm block">视频</text>
        <wd-upload
          :file-list="fileList"
          :limit="1"
          action=""
          accept="video"
          @success="onUploadSuccess"
          @fail="onUploadFail"
          @delete="onUploadDelete"
        />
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
