<template>
  <view class="page">
    <!-- Profile Card -->
    <view class="profile-card glass-card">
      <view class="avatar-wrap">
        <image class="avatar" :src="user.avatar" mode="aspectFill" />
      </view>
      <view class="name-row">
        <text class="nickname">{{ user.nickname }}</text>
        <text class="edit-icon" @tap="goToEdit">✏️</text>
      </view>
      <text class="uid">ID: MINIMAL_8821</text>
      <view class="streak-badge">
        <text class="streak-icon">🔥</text>
        <text class="streak-text">连续打卡 {{ user.streak }} 天</text>
      </view>
    </view>

    <!-- Stats Grid -->
    <view class="stats-grid">
      <view class="stat-card glass-card" v-for="stat in stats" :key="stat.label">
        <text class="stat-icon">{{ stat.icon }}</text>
        <text class="stat-value">{{ stat.value }}</text>
        <text class="stat-label">{{ stat.label }}</text>
      </view>
    </view>

    <!-- Menu -->
    <view class="menu-card glass-card">
      <view class="menu-item" v-for="item in menuItems" :key="item.label" @tap="handleMenuTap(item.label)">
        <view class="menu-left">
          <view class="menu-icon-wrap" :style="{ backgroundColor: item.iconBg }">
            <text class="menu-icon">{{ item.icon }}</text>
          </view>
          <text class="menu-label">{{ item.label }}</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item logout" @tap="handleLogout">
        <view class="menu-left">
          <view class="menu-icon-wrap" style="background: #ffdad6;">
            <text class="menu-icon">🚪</text>
          </view>
          <text class="menu-label logout-text">退出登录</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const user = computed(() => userStore.user)

const stats = [
  { icon: '✅', value: '158', label: '总打卡数' },
  { icon: '📈', value: '92%', label: '本月完成率' },
  { icon: '🏁', value: '4', label: '进行中目标' },
  { icon: '📅', value: '52', label: '最长连续' },
  { icon: '⭐', value: '12', label: '获得勋章' },
  { icon: '❤️', value: '286', label: '收获点赞' },
]

const menuItems = [
  { icon: '📝', label: '历史动态', iconBg: 'rgba(88,202,254,0.1)' },
  { icon: '🎯', label: '目标管理', iconBg: 'rgba(102,187,106,0.1)' },
  { icon: '🏆', label: '勋章墙', iconBg: 'rgba(248,132,174,0.1)' },
  { icon: '🔔', label: '提醒设置', iconBg: 'rgba(227,226,224,0.5)' },
  { icon: '🔒', label: '隐私与安全', iconBg: 'rgba(227,226,224,0.5)' },
]

function goToEdit() {
  uni.navigateTo({ url: '/pages/profile-edit/index' })
}

function handleMenuTap(label: string) {
  uni.showToast({ title: label + ' 开发中', icon: 'none' })
}

function handleLogout() {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        uni.showToast({ title: '已退出', icon: 'success' })
      }
    }
  })
}
</script>

<style scoped>
.page { padding: 24rpx; padding-bottom: 200rpx; }

.glass-card {
  background: rgba(255,255,255,0.7);
  backdrop-filter: blur(10px);
  border: 1rpx solid rgba(255,255,255,0.8);
  box-shadow: 0 4px 30px rgba(0,0,0,0.04);
}

.profile-card {
  border-radius: 48rpx; padding: 48rpx;
  display: flex; flex-direction: column; align-items: center;
  margin-bottom: 24rpx;
}
.avatar-wrap { width: 192rpx; height: 192rpx; border-radius: 50%; overflow: hidden; margin-bottom: 16rpx; background: #E8F5E9; }
.avatar { width: 100%; height: 100%; }
.name-row { display: flex; align-items: center; gap: 12rpx; margin-bottom: 8rpx; }
.nickname { font-size: 40rpx; font-weight: 600; color: #1a1c1a; }
.edit-icon { font-size: 32rpx; }
.uid { font-size: 28rpx; color: #7F8C8D; margin-bottom: 24rpx; }
.streak-badge { background: rgba(18,109,39,0.05); padding: 16rpx 48rpx; border-radius: 9999rpx; display: flex; align-items: center; gap: 12rpx; }
.streak-icon { font-size: 36rpx; }
.streak-text { font-size: 28rpx; color: #126d27; font-weight: 500; }

.stats-grid { display: flex; flex-wrap: wrap; gap: 16rpx; margin-bottom: 24rpx; }
.stat-card {
  width: calc(50% - 8rpx); padding: 24rpx; border-radius: 40rpx;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
}
.stat-icon { font-size: 48rpx; margin-bottom: 12rpx; }
.stat-value { font-size: 48rpx; font-weight: 700; color: #1a1c1a; }
.stat-label { font-size: 24rpx; color: #40493e; margin-top: 4rpx; }

.menu-card { border-radius: 48rpx; overflow: hidden; }
.menu-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 24rpx 32rpx; border-bottom: 1rpx solid rgba(227,226,224,0.2);
}
.menu-left { display: flex; align-items: center; gap: 24rpx; }
.menu-icon-wrap { width: 80rpx; height: 80rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; }
.menu-icon { font-size: 36rpx; }
.menu-label { font-size: 32rpx; color: #1a1c1a; }
.menu-arrow { font-size: 40rpx; color: #40493e; }
.logout-text { color: #ba1a1a; }
</style>
