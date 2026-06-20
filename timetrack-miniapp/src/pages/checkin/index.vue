<template>
  <view class="page">
    <!-- Text Area -->
    <view class="text-card">
      <textarea class="textarea" v-model="content" placeholder="记录今天的收获与心情..." maxlength="500" />
      <view class="char-count">
        <text class="count-text">{{ content.length }}/500</text>
      </view>
    </view>

    <!-- Media -->
    <view class="media-row">
      <view class="media-btn media-photo" @tap="chooseImage">
        <text class="media-icon">📷</text>
        <text class="media-label">照片</text>
      </view>
      <view class="media-btn media-video">
        <text class="media-icon">🎬</text>
        <text class="media-label">视频</text>
      </view>
    </view>

    <!-- Mood -->
    <view class="mood-card">
      <text class="mood-title">今日心情</text>
      <view class="mood-list">
        <view v-for="m in moods" :key="m.key" class="mood-item" :class="{ active: mood === m.key }" @tap="mood = m.key">
          <text class="mood-emoji">{{ m.emoji }}</text>
          <text class="mood-name">{{ m.label }}</text>
        </view>
      </view>
    </view>

    <!-- Settings -->
    <view class="settings-card">
      <view class="setting-row">
        <text class="setting-label">公开可见</text>
        <switch :checked="isPublic" @change="isPublic = $event.detail.value" color="#66BB6A" />
      </view>
      <view class="setting-row" @tap="showTagTip">
        <text class="setting-label">添加标签</text>
        <text class="setting-value">#日常</text>
      </view>
      <view class="setting-row" @tap="showReminderTip">
        <text class="setting-label">打卡提醒</text>
        <text class="setting-arrow">›</text>
      </view>
    </view>

    <!-- Submit -->
    <view class="submit-btn" @tap="handlePublish">
      <text class="submit-text">发布打卡</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const content = ref('')
const mood = ref('neutral')
const isPublic = ref(true)

const moods = [
  { key: 'happy', emoji: '😊', label: '开心' },
  { key: 'calm', emoji: '😌', label: '平静' },
  { key: 'neutral', emoji: '😐', label: '一般' },
  { key: 'tired', emoji: '😫', label: '疲惫' },
  { key: 'sad', emoji: '😢', label: '低落' },
]

function chooseImage() {
  uni.chooseImage({
    count: 9,
    success: (res) => {
      uni.showToast({ title: '已选择图片', icon: 'success' })
    }
  })
}

function showTagTip() {
  uni.showToast({ title: '标签功能开发中', icon: 'none' })
}

function showReminderTip() {
  uni.showToast({ title: '提醒功能开发中', icon: 'none' })
}

function handlePublish() {
  uni.showToast({ title: '发布成功！', icon: 'success' })
  setTimeout(() => uni.navigateBack(), 1500)
}
</script>

<style scoped>
.page { padding: 24rpx; padding-bottom: 200rpx; }

.text-card { background: #ffffff; border-radius: 32rpx; padding: 32rpx; margin-bottom: 24rpx; box-shadow: 0 10px 30px rgba(0,0,0,0.05); }
.textarea { width: 100%; min-height: 200rpx; font-size: 32rpx; color: #1a1c1a; }
.char-count { text-align: right; margin-top: 12rpx; }
.count-text { font-size: 24rpx; color: #bfcaba; }

.media-row { display: flex; gap: 24rpx; margin-bottom: 24rpx; }
.media-btn {
  flex: 1; height: 192rpx; border-radius: 16rpx;
  display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 12rpx;
  border: 2rpx dashed #bfcaba;
}
.media-photo { background: rgba(232,245,233,0.3); border-color: #83da85; }
.media-icon { font-size: 48rpx; }
.media-label { font-size: 24rpx; color: #126d27; }
.media-video text:last-child { color: #40493e; }

.mood-card { background: #ffffff; border-radius: 16rpx; padding: 24rpx; margin-bottom: 24rpx; box-shadow: 0 10px 30px rgba(0,0,0,0.05); }
.mood-title { font-size: 28rpx; color: #40493e; margin-bottom: 24rpx; }
.mood-list { display: flex; justify-content: space-between; }
.mood-item { display: flex; flex-direction: column; align-items: center; gap: 8rpx; opacity: 0.4; }
.mood-item.active { opacity: 1; }
.mood-emoji { font-size: 56rpx; }
.mood-name { font-size: 24rpx; color: #40493e; }
.mood-item.active .mood-name { color: #126d27; font-weight: 600; }

.settings-card { background: #ffffff; border-radius: 16rpx; overflow: hidden; margin-bottom: 24rpx; box-shadow: 0 10px 30px rgba(0,0,0,0.05); }
.setting-row {
  display: flex; justify-content: space-between; align-items: center;
  padding: 24rpx 32rpx; border-bottom: 1rpx solid rgba(227,226,224,0.5);
}
.setting-label { font-size: 32rpx; color: #1a1c1a; }
.setting-value { font-size: 28rpx; color: #bfcaba; }
.setting-arrow { font-size: 36rpx; color: #bfcaba; }

.submit-btn {
  position: fixed; bottom: 40rpx; left: 24rpx; right: 24rpx;
  height: 112rpx; border-radius: 9999rpx;
  background: linear-gradient(to right, #66BB6A, #66bb6a);
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 8px 20px rgba(102,187,106,0.3);
}
.submit-text { color: #ffffff; font-size: 36rpx; font-weight: 600; }
</style>
