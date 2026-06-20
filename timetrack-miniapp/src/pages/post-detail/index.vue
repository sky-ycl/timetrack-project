<script setup lang="ts">
import { onMounted } from 'vue'
import { usePostStore } from '@/stores/post'
import AppNavbar from '@/components/layout/AppNavbar.vue'
import PostCard from '@/components/square/PostCard.vue'

const postStore = usePostStore()
onMounted(() => {
  // const id = route query — navigate param
})
</script>

<template>
  <view class="px-safe py-md pb-24">
    <AppNavbar title="动态详情" show-back />
    <PostCard v-if="postStore.currentPost" :post="postStore.currentPost" @like="postStore.toggleLike" />
    <!-- comments list placeholder -->
  </view>
</template>
