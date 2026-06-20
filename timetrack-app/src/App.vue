<script setup lang="ts">
import { useRoute } from 'vue-router'
import { computed } from 'vue'
import AppHeader from '@/components/layout/AppHeader.vue'
import BottomNav from '@/components/layout/BottomNav.vue'

const route = useRoute()
const showNav = computed(() => route.path !== '/checkin')
</script>

<template>
  <div class="min-h-dvh bg-background">
    <AppHeader v-if="showNav" />
    <main :class="showNav ? 'pt-[80px] pb-20' : ''">
      <router-view v-slot="{ Component }">
        <keep-alive>
          <component :is="Component" />
        </keep-alive>
      </router-view>
    </main>
    <BottomNav v-if="showNav" />
  </div>
</template>
