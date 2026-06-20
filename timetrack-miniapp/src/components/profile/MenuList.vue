<script setup lang="ts">
const emit = defineEmits<{
  navigate: [page: string]
  logout: []
}>()

const menuItems = [
  { key: 'history', label: '历史动态', icon: 'history', color: '#58cafe' },
  { key: 'goals', label: '目标管理', icon: 'tune', color: '#66BB6A' },
  { key: 'medals', label: '勋章墙', icon: 'medal', color: '#9d3b63' },
  { key: 'reminder', label: '提醒设置', icon: 'notification', color: '#707a6d' },
  { key: 'privacy', label: '隐私与安全', icon: 'lock', color: '#707a6d' },
]
</script>

<template>
  <view class="card overflow-hidden">
    <wd-cell
      v-for="item in menuItems" :key="item.key"
      :title="item.label"
      :icon="item.icon"
      icon-color=""
      is-link
      @click="emit('navigate', item.key)"
    />
    <wd-cell
      title="退出登录"
      icon="logout"
      title-color="#ba1a1a"
      icon-color="#ba1a1a"
      @click="emit('logout')"
    />
  </view>
</template>
