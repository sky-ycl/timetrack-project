<template>
  <view class="page">
    <!-- Search -->
    <view class="search-bar">
      <input class="search-input" placeholder="探索习惯与生活方式..." @confirm="handleSearch" />
    </view>

    <!-- Topics -->
    <scroll-view scroll-x class="topics-scroll">
      <view class="topics-row">
        <view v-for="topic in topics" :key="topic.name" class="topic-chip" :class="topic.color" @tap="filterTopic(topic.name)">
          <text class="topic-text">{{ topic.name }}</text>
        </view>
      </view>
    </scroll-view>

    <!-- Posts -->
    <view class="post-list">
      <view class="post-card" v-for="post in posts" :key="post.id">
        <view class="post-header">
          <view class="post-user">
            <image class="avatar" :src="post.avatar" mode="aspectFill" />
            <view class="user-info">
              <text class="username">{{ post.userName }}</text>
              <text class="time">{{ post.createdAt }}</text>
            </view>
          </view>
        </view>
        <view class="post-content">
          <text class="topic-tag">{{ post.topic }}</text>
          <text class="content-text">{{ post.content }}</text>
        </view>
        <image v-if="post.images.length" class="post-image" :src="post.images[0]" mode="aspectFill" />
        <view class="post-actions">
          <view class="action-btn" @tap="toggleLike(post.id)">
            <text class="action-icon" :class="{ liked: post.isLiked }">♥</text>
            <text class="action-count">{{ post.likes }}</text>
          </view>
          <view class="action-btn">
            <text class="action-icon">💬</text>
            <text class="action-count">{{ post.comments }}</text>
          </view>
          <view class="action-btn">
            <text class="action-icon">↗</text>
            <text class="action-label">分享</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { usePostsStore } from '@/stores/posts'

const store = usePostsStore()
const posts = computed(() => store.posts)

const topics = [
  { name: '# 每日晨读', color: 'topic-green' },
  { name: '# 运动健身', color: 'topic-blue' },
  { name: '# 极简生活', color: 'topic-gray' },
  { name: '# 健康饮食', color: 'topic-pink' },
  { name: '# 冥想时刻', color: 'topic-gray' },
]

function handleSearch(e: any) {
  uni.showToast({ title: '搜索: ' + e.detail.value, icon: 'none' })
}

function filterTopic(topic: string) {
  uni.showToast({ title: '筛选: ' + topic, icon: 'none' })
}

function toggleLike(postId: string) {
  store.toggleLike(postId)
}
</script>

<style scoped>
.page { padding: 24rpx; padding-bottom: 200rpx; }

.search-bar { margin-bottom: 24rpx; }
.search-input {
  width: 100%; padding: 20rpx 32rpx; border-radius: 9999rpx;
  background: #ffffff; font-size: 28rpx; color: #2C3E50;
  box-shadow: 0 2px 15px -3px rgba(0,0,0,0.03);
}

.topics-scroll { margin-bottom: 24rpx; white-space: nowrap; }
.topics-row { display: flex; gap: 16rpx; }
.topic-chip {
  padding: 16rpx 32rpx; border-radius: 9999rpx; font-size: 24rpx;
  flex-shrink: 0;
}
.topic-green { background: rgba(131,218,133,0.2); color: #126d27; }
.topic-blue { background: #c2e8ff; color: #006688; }
.topic-gray { background: rgba(227,226,224,0.5); color: #40493e; }
.topic-pink { background: #ffd9e3; color: #9d3b63; }
.topic-text { font-size: 24rpx; }

.post-list { display: flex; flex-direction: column; gap: 24rpx; }
.post-card {
  background: rgba(255,255,255,0.85); border-radius: 16rpx; padding: 24rpx;
  border: 1rpx solid rgba(255,255,255,1);
  box-shadow: 0 4px 30px rgba(0,0,0,0.04);
}
.post-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.post-user { display: flex; align-items: center; gap: 16rpx; }
.avatar { width: 80rpx; height: 80rpx; border-radius: 50%; background: #E8F5E9; }
.user-info { display: flex; flex-direction: column; }
.username { font-size: 32rpx; font-weight: 600; color: #2C3E50; }
.time { font-size: 24rpx; color: #7F8C8D; margin-top: 4rpx; }

.post-content { margin-bottom: 16rpx; }
.topic-tag { font-size: 24rpx; color: #126d27; margin-right: 8rpx; }
.content-text { font-size: 28rpx; color: #1a1c1a; line-height: 1.6; }

.post-image { width: 100%; height: 384rpx; border-radius: 16rpx; margin-bottom: 16rpx; }

.post-actions { display: flex; justify-content: space-between; padding-top: 16rpx; border-top: 1rpx solid rgba(227,226,224,0.3); }
.action-btn { display: flex; align-items: center; gap: 8rpx; }
.action-icon { font-size: 32rpx; color: #7F8C8D; }
.action-icon.liked { color: #f884ae; }
.action-count { font-size: 24rpx; color: #7F8C8D; }
.action-label { font-size: 24rpx; color: #7F8C8D; }
</style>
