<script setup lang="ts">
import { computed } from 'vue'
import { usePostsStore } from '@/stores/posts'
import PostCard from '@/components/post/PostCard.vue'
import TopicChips from '@/components/post/TopicChips.vue'

const store = usePostsStore()
const posts = computed(() => store.posts)

function handleSearch() {
  const input = document.querySelector<HTMLInputElement>('input[placeholder*="探索"]')
  if (input?.value.trim()) {
    window.alert('正在搜索: ' + input.value)
  }
}

function showToast(msg: string) {
  window.alert(msg)
}
</script>

<template>
  <div class="w-full max-w-[600px] mx-auto">
    <div class="px-safe py-sm">
      <div class="relative w-full">
        <span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-text-muted" style="font-variation-settings: 'FILL' 0;">search</span>
        <input @keydown.enter="handleSearch"
          class="w-full pl-12 pr-4 py-3 bg-white rounded-full border border-white shadow-[0_2px_15px_-3px_rgba(0,0,0,0.03)] focus:outline-none focus:ring-2 focus:ring-primary-fixed-dim/50 text-body-md text-text-main placeholder:text-text-muted transition-all"
          type="text" placeholder="探索习惯与生活方式..." />
      </div>
    </div>

    <TopicChips @select="(t: string) => showToast('正在筛选: ' + t)" />

    <div class="px-safe flex flex-col gap-md mt-md">
      <PostCard v-for="post in posts" :key="post.id" :post="post" />

      <button @click="showToast('已加载更多内容')"
        class="w-full py-4 mt-2 text-text-muted text-label-sm flex items-center justify-center gap-xs hover:text-primary transition-colors cursor-pointer">
        加载更多
      </button>
    </div>
  </div>
</template>
