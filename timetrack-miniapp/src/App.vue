<script setup lang="ts">
import { ref, computed } from 'vue'
import { onLaunch, onShow } from '@dcloudio/uni-app'
import AppNavbar from '@/components/layout/AppNavbar.vue'
import AppTabbar from '@/components/layout/AppTabbar.vue'
import { useUserStore } from '@/stores/user'

const tabBarPages = [
  'pages/home/index',
  'pages/goals/index',
  'pages/checkin/index',
  'pages/square/index',
  'pages/profile/index',
]
const hideNavbarPages = [
  'pages/login/index',
  'pages/profile-edit/index',
  'pages/goal-detail/index',
  'pages/post-detail/index',
  'pages/checkin/index',
]

const currentRoute = ref('')

onLaunch(() => {
  const userStore = useUserStore()
  if (!userStore.isLoggedIn) {
    uni.reLaunch({ url: '/pages/login/index' })
  }
})

onShow(() => {
  const pages = getCurrentPages()
  if (pages.length > 0) {
    currentRoute.value = pages[pages.length - 1].route || ''
  }
})

const showTabbar = computed(() => tabBarPages.includes(currentRoute.value))
const showNavbar = computed(() => !hideNavbarPages.includes(currentRoute.value))
const contentClass = computed(() => showTabbar.value ? 'pb-24' : '')
</script>

<template>
  <view class="min-h-screen bg-surface">
    <AppNavbar v-if="showNavbar" />
    <view :class="contentClass">
      <router-view />
    </view>
    <AppTabbar v-if="showTabbar" />
  </view>
</template>

<style>
page {
  background-color: #faf9f6;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC',
    'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  color: #1a1c1a;
  -webkit-tap-highlight-color: transparent;
}
</style>
