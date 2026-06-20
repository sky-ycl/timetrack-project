<script setup lang="ts">
import { computed } from 'vue'

// TabBar 只在 5 个主 Tab 页显示
const tabBarPages = ['pages/home/index', 'pages/goals/index', 'pages/checkin/index', 'pages/square/index', 'pages/profile/index']
const currentRoute = computed(() => {
  const pages = getCurrentPages()
  return pages.length > 0 ? pages[pages.length - 1].route : ''
})
const showTabbar = computed(() => tabBarPages.includes(currentRoute.value))

// Navbar 在登录/编辑资料/详情页隐藏
const hideNavbarPages = ['pages/login/index', 'pages/profile-edit/index', 'pages/goal-detail/index', 'pages/post-detail/index']
const showNavbar = computed(() => !hideNavbarPages.includes(currentRoute.value))
</script>

<template>
  <view class="min-h-screen bg-surface">
    <AppNavbar v-if="showNavbar" />
    <view :class="showTabbar ? 'pb-24' : ''">
      <router-view />
    </view>
    <AppTabbar v-if="showTabbar" />
  </view>
</template>
