<script setup lang="ts">
import { onMounted } from 'vue'
import { useProfileDashboard } from '@/composables/useProfileDashboard'
import { useUserStore } from '@/stores/user'
import ProfileHeader from '@/components/profile/ProfileHeader.vue'
import GrowthGrid from '@/components/profile/GrowthGrid.vue'
import MenuList from '@/components/profile/MenuList.vue'

const { profile, stats, fetchAll } = useProfileDashboard()
const userStore = useUserStore()

onMounted(() => fetchAll())

function goEdit() { uni.navigateTo({ url: '/pages/profile-edit/index' }) }

function onNavigate(page: string) {
  const pageMap: Record<string, string> = {
    goals: '/pages/goals/index',
    // others lead to stub or future pages
  }
  const path = pageMap[page]
  if (path) uni.navigateTo({ url: path })
}

function onLogout() {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
        uni.reLaunch({ url: '/pages/login/index' })
      }
    },
  })
}
import AppTabbar from '@/components/layout/AppTabbar.vue'
</script>

<template>
  <view class="px-safe pb-24" style="padding-top: calc(var(--status-bar-height) + 40px);">
    <view class="mb-md">
      <ProfileHeader :user="profile" @edit="goEdit" />
    </view>
    <view class="mb-md">
      <GrowthGrid :stats="stats" />
    </view>
    <MenuList @navigate="onNavigate" @logout="onLogout" />
  </view>
  <AppTabbar />

</template>
