<script setup lang="ts">
import { onLaunch } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'

onLaunch(() => {
  // On first launch, redirect to login if no token
  // (will work once store is created in Task 4)
})
</script>

<template>
  <router-view />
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
