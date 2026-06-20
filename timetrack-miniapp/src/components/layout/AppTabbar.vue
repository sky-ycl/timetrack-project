<script setup lang="ts">
const tabs = [
  { key: 'home', label: '首页', icon: 'home', path: '/pages/home/index' },
  { key: 'goals', label: '目标', icon: 'target', path: '/pages/goals/index' },
  { key: 'checkin', label: '', icon: '', path: '/pages/checkin/index' },
  { key: 'square', label: '广场', icon: 'explore', path: '/pages/square/index' },
  { key: 'profile', label: '我的', icon: 'person', path: '/pages/profile/index' },
]

function switchTab(path: string) {
  uni.switchTab({ url: path })
}
</script>

<template>
  <view class="nav-glass fixed bottom-0 left-0 w-full z-50 flex justify-around items-center px-md pb-safe pt-xs rounded-t-lg">
    <template v-for="tab in tabs" :key="tab.key">
      <!-- Center FAB Button -->
      <view
        v-if="tab.key === 'checkin'"
        class="relative -top-6"
        @click="switchTab(tab.path)"
      >
        <view class="btn-fab w-14 h-14 flex items-center justify-center">
          <wd-icon name="add" size="32px" color="#fff" />
        </view>
      </view>
      <!-- Normal Tabs -->
      <view
        v-else
        class="flex flex-col items-center justify-center px-3 py-1"
        @click="switchTab(tab.path)"
      >
        <wd-icon :name="tab.icon" size="24px" color="#7F8C8D" />
        <text class="text-label-sm text-text-muted mt-1">{{ tab.label }}</text>
      </view>
    </template>
  </view>
</template>
