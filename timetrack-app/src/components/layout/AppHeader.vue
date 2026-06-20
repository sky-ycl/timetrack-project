<script setup lang="ts">
import { useUserStore } from '@/stores/user'

const user = useUserStore()
</script>

<template>
  <header class="fixed top-0 w-full z-40 bg-surface/70 backdrop-blur-md flex flex-col justify-center px-safe py-md">
    <div class="flex items-center justify-between">
      <div class="flex items-center gap-sm">
        <div class="w-10 h-10 rounded-full overflow-hidden bg-surface-variant flex-shrink-0">
          <img :src="user.avatar" alt="Avatar" class="w-full h-full object-cover" />
        </div>
        <h1 class="text-display-lg-mobile text-primary tracking-tight">{{ user.nickname }}</h1>
      </div>
      <button class="w-10 h-10 flex items-center justify-center rounded-full hover:bg-surface-variant/50 transition-colors">
        <span class="material-symbols-outlined text-on-surface-variant" style="font-variation-settings: 'FILL' 0;">notifications</span>
      </button>
    </div>
  </header>
</template>
