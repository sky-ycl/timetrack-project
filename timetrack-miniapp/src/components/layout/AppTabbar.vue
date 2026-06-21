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

function openCheckin() {
  uni.navigateTo({ url: '/pages/checkin/index' })
}
</script>

<template>
  <view class="nav-glass fixed bottom-0 left-0 w-full z-50 flex items-center pb-safe pt-xs rounded-t-lg">
    <!-- Home -->
    <view class="flex-1 flex flex-col items-center justify-center py-1" @click="switchTab(tabs[0])">
      <image :src="activeKey === 'home' ? tabs[0].iconActive : tabs[0].icon" mode="aspectFit" style="width: 24px; height: 24px;" />
      <text class="text-label-sm mt-1" :class="activeKey === 'home' ? 'text-primary font-bold' : 'text-text-muted'">首页</text>
    </view>
    <!-- Goals -->
    <view class="flex-1 flex flex-col items-center justify-center py-1" @click="switchTab(tabs[1])">
      <image :src="activeKey === 'goals' ? tabs[1].iconActive : tabs[1].icon" mode="aspectFit" style="width: 24px; height: 24px;" />
      <text class="text-label-sm mt-1" :class="activeKey === 'goals' ? 'text-primary font-bold' : 'text-text-muted'">目标</text>
    </view>
    <!-- Checkin FAB (center) -->
    <view class="flex-1 flex flex-col items-center justify-center relative -top-3" @click="openCheckin">
      <view class="btn-fab w-14 h-14 flex items-center justify-center">
        <image src="/static/icons/add-circle.svg" mode="aspectFit" style="width: 32px; height: 32px;" />
      </view>
      <text class="text-label-sm text-text-muted mt-1">打卡</text>
    </view>
    <!-- Square -->
    <view class="flex-1 flex flex-col items-center justify-center py-1" @click="switchTab(tabs[3])">
      <image :src="activeKey === 'square' ? tabs[3].iconActive : tabs[3].icon" mode="aspectFit" style="width: 24px; height: 24px;" />
      <text class="text-label-sm mt-1" :class="activeKey === 'square' ? 'text-primary font-bold' : 'text-text-muted'">广场</text>
    </view>
    <!-- Profile -->
    <view class="flex-1 flex flex-col items-center justify-center py-1" @click="switchTab(tabs[4])">
      <image :src="activeKey === 'profile' ? tabs[4].iconActive : tabs[4].icon" mode="aspectFit" style="width: 24px; height: 24px;" />
      <text class="text-label-sm mt-1" :class="activeKey === 'profile' ? 'text-primary font-bold' : 'text-text-muted'">我的</text>
    </view>
  </view>
</template>
