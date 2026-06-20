<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const user = useUserStore()

const stats = [
  { icon: 'task_alt', color: 'text-secondary-container', value: '158', label: '总打卡数' },
  { icon: 'trending_up', color: 'text-active-green', value: '92%', label: '本月完成率' },
  { icon: 'flag', color: 'text-sky-blue', value: '4', label: '进行中目标' },
  { icon: 'calendar_today', color: 'text-primary', value: '52', label: '最长连续' },
  { icon: 'star', color: 'text-tertiary-container', value: '12', label: '获得勋章' },
  { icon: 'favorite', color: 'text-error', value: '286', label: '收获点赞' },
]

const menuItems = [
  { icon: 'history', color: 'text-secondary', iconBg: 'bg-secondary-container/10', label: '历史动态' },
  { icon: 'tune', color: 'text-primary', iconBg: 'bg-primary-container/10', label: '目标管理' },
  { icon: 'workspace_premium', color: 'text-tertiary', iconBg: 'bg-tertiary-container/10', label: '勋章墙' },
  { icon: 'notifications_active', color: 'text-on-surface-variant', iconBg: 'bg-surface-variant/50', label: '提醒设置' },
  { icon: 'lock', color: 'text-on-surface-variant', iconBg: 'bg-surface-variant/50', label: '隐私与安全' },
]

function handleMenuClick(label: string) {
  if (label === '编辑资料') {
    router.push('/profile/edit')
  } else {
    window.alert('正在跳转到 ' + label + '...')
  }
}

function handleLogout() {
  if (window.confirm('确定要退出登录吗？')) {
    window.alert('退出登录成功')
  }
}
</script>

<template>
  <div class="text-on-background font-body-md antialiased pb-24">
    <!-- Mobile Header -->
    <div class="md:hidden flex bg-surface/70 backdrop-blur-md sticky top-0 z-50 flex-col justify-center px-safe py-md w-full">
      <div class="flex items-center justify-between">
        <h1 class="text-display-lg-mobile text-primary">Habit Sanctuary</h1>
        <button class="hover:opacity-80 transition-opacity">
          <span class="material-symbols-outlined text-primary">notifications</span>
        </button>
      </div>
    </div>

    <main class="px-safe mx-auto max-w-md md:max-w-3xl pt-md pb-xl flex flex-col space-y-md">
      <!-- Profile Card -->
      <section class="glass-card rounded-[24px] p-lg shadow-[0_8px_32px_0_rgba(0,0,0,0.05)] flex flex-col items-center text-center">
        <div class="relative w-24 h-24 mb-sm rounded-full bg-soft-mint overflow-hidden shadow-inner flex items-center justify-center">
          <img :src="user.avatar" alt="Avatar" class="object-cover w-full h-full" />
        </div>
        <div class="flex items-center justify-center space-x-2 mb-xs">
          <h2 class="text-title-lg text-on-surface">{{ user.nickname }}</h2>
          <button class="p-1 rounded-full hover:bg-surface-variant/30 transition-colors flex items-center justify-center" @click="router.push('/profile/edit')">
            <span class="material-symbols-outlined text-on-surface-variant text-xl">edit</span>
          </button>
        </div>
        <p class="text-body-sm text-on-surface-variant text-sm mb-md">ID: MINIMAL_8821</p>
        <div class="bg-primary/5 rounded-full px-lg py-sm inline-flex items-center space-x-2">
          <span class="material-symbols-outlined text-primary text-xl">local_fire_department</span>
          <span class="text-body-md text-primary font-medium">连续打卡 {{ user.streak }} 天</span>
        </div>
      </section>

      <!-- Growth Data Grid -->
      <section class="grid grid-cols-2 md:grid-cols-3 gap-sm">
        <div v-for="stat in stats" :key="stat.label"
          class="glass-card rounded-[20px] p-md flex flex-col items-center justify-center text-center">
          <span class="material-symbols-outlined text-secondary-container mb-2 text-3xl" style="font-variation-settings: 'FILL' 1;">{{ stat.icon }}</span>
          <span class="text-headline-md text-on-surface">{{ stat.value }}</span>
          <span class="text-label-sm text-on-surface-variant mt-1">{{ stat.label }}</span>
        </div>
      </section>

      <!-- Menu List -->
      <section class="glass-card rounded-[24px] overflow-hidden shadow-[0_8px_32px_0_rgba(0,0,0,0.05)] mt-sm">
        <ul class="flex flex-col">
          <li v-for="item in menuItems" :key="item.label">
            <button @click="handleMenuClick(item.label)"
              class="w-full flex items-center justify-between p-md hover:bg-surface-variant/30 transition-colors border-b border-surface-variant/20">
              <div class="flex items-center space-x-md">
                <div class="w-10 h-10 rounded-full flex items-center justify-center" :class="item.iconBg">
                  <span class="material-symbols-outlined" :class="item.color">{{ item.icon }}</span>
                </div>
                <span class="text-body-lg text-on-surface">{{ item.label }}</span>
              </div>
              <span class="material-symbols-outlined text-on-surface-variant">chevron_right</span>
            </button>
          </li>
          <li>
            <button @click="handleLogout"
              class="w-full flex items-center justify-between p-md hover:bg-error-container/30 transition-colors">
              <div class="flex items-center space-x-md">
                <div class="w-10 h-10 rounded-full bg-error-container flex items-center justify-center">
                  <span class="material-symbols-outlined text-error">logout</span>
                </div>
                <span class="text-body-lg text-error">退出登录</span>
              </div>
            </button>
          </li>
        </ul>
      </section>
    </main>
  </div>
</template>
