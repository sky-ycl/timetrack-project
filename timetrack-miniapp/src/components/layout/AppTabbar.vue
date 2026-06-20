<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'

const tabs = [
  { key: 'home', label: '首页', icon: '/static/icons/home.svg', iconActive: '/static/icons/home-active.svg', path: '/pages/home/index' },
  { key: 'goals', label: '目标', icon: '/static/icons/target.svg', iconActive: '/static/icons/target-active.svg', path: '/pages/goals/index' },
  { key: 'checkin', label: '', icon: '', iconActive: '', path: '/pages/checkin/index' },
  { key: 'square', label: '广场', icon: '/static/icons/explore.svg', iconActive: '/static/icons/explore-active.svg', path: '/pages/square/index' },
  { key: 'profile', label: '我的', icon: '/static/icons/person.svg', iconActive: '/static/icons/person-active.svg', path: '/pages/profile/index' },
]

const activeKey = ref('home')

onShow(() => {
  const pages = getCurrentPages()
  if (pages.length > 0) {
    const route = pages[pages.length - 1].route || ''
    const tab = tabs.find(t => t.path === route)
    if (tab) activeKey.value = tab.key
  }
})

function switchTab(tab: typeof tabs[0]) {
  activeKey.value = tab.key
  uni.switchTab({ url: tab.path })
}
</script>

<template>
  <view class="nav-glass fixed bottom-0 left-0 w-full z-50 flex justify-around items-center px-md pb-safe pt-xs rounded-t-lg">
    <template v-for="tab in tabs" :key="tab.key">
      <!-- Center FAB Button -->
      <view
        v-if="tab.key === 'checkin'"
        class="relative -top-6"
        @click="switchTab(tab)"
      >
        <view class="btn-fab w-14 h-14 flex items-center justify-center">
          <image src="/static/icons/add-circle.svg" mode="aspectFit" style="width: 32px; height: 32px;" />
        </view>
      </view>
      <!-- Normal Tabs -->
      <view
        v-else
        class="flex flex-col items-center justify-center px-3 py-1"
        @click="switchTab(tab)"
      >
        <image
          :src="activeKey === tab.key ? tab.iconActive : tab.icon"
          mode="aspectFit"
          style="width: 24px; height: 24px;"
        />
        <text
          class="text-label-sm mt-1"
          :class="activeKey === tab.key ? 'text-primary font-bold' : 'text-text-muted'"
        >{{ tab.label }}</text>
      </view>
    </template>
  </view>
</template>
