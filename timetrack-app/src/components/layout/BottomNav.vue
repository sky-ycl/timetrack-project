<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { computed } from 'vue'

const route = useRoute()
const router = useRouter()

const tabs = [
  { path: '/', icon: 'home', label: '首页' },
  { path: '/goals', icon: 'target', label: '目标' },
  { path: '/checkin', icon: 'add_circle', label: '打卡' },
  { path: '/square', icon: 'explore', label: '广场' },
  { path: '/profile', icon: 'person', label: '我的' },
]

function isActive(path: string) {
  return route.path === path
}

function navigate(path: string) {
  router.push(path)
}

function iconStyle(path: string): Record<string, string> {
  return { fontVariationSettings: isActive(path) ? "'FILL' 1" : "'FILL' 0" }
}
</script>

<template>
  <nav class="fixed bottom-0 left-0 w-full z-50 flex justify-around items-center px-md pb-safe pt-xs bg-surface/70 backdrop-blur-lg rounded-t-lg shadow-[0_-4px_20px_0_rgba(0,0,0,0.04)] md:hidden">
    <button
      v-for="tab in tabs"
      :key="tab.path"
      @click="navigate(tab.path)"
      :class="[
        'flex flex-col items-center justify-center rounded-xl px-3 py-1 transition-all',
        isActive(tab.path)
          ? 'text-primary bg-soft-mint scale-90'
          : 'text-on-surface-variant hover:bg-surface-variant/30'
      ]"
    >
      <span
        class="material-symbols-outlined mb-1"
        :style="iconStyle(tab.path)"
      >{{ tab.icon }}</span>
      <span class="text-label-sm" :class="{ 'font-bold': isActive(tab.path) }">{{ tab.label }}</span>
    </button>
  </nav>
</template>
