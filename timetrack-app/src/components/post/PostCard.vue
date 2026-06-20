<script setup lang="ts">
import type { Post } from '@/mock/types'
import { usePostsStore } from '@/stores/posts'

const props = defineProps<{ post: Post }>()
const store = usePostsStore()

function toggleLike() {
  store.toggleLike(props.post.id)
}

function likeStyle(): Record<string, string> {
  return {
    fontVariationSettings: props.post.isLiked ? "'FILL' 1" : "'FILL' 0",
    color: props.post.isLiked ? '#f884ae' : '',
  }
}
</script>

<template>
  <article class="glass-card rounded-lg p-md">
    <div class="flex items-center justify-between mb-sm">
      <div class="flex items-center gap-xs">
        <div class="w-10 h-10 rounded-full bg-soft-mint overflow-hidden">
          <img :src="post.avatar" alt="Avatar" class="w-full h-full object-cover" />
        </div>
        <div>
          <h3 class="text-[16px] leading-[20px] font-semibold text-text-main">{{ post.userName }}</h3>
          <p class="text-label-sm text-text-muted mt-[2px]">{{ post.createdAt }}</p>
        </div>
      </div>
      <button class="text-text-muted hover:text-primary transition-colors">
        <span class="material-symbols-outlined">more_horiz</span>
      </button>
    </div>

    <div class="mb-sm">
      <span class="inline-block text-primary text-label-sm mb-1 mr-1">{{ post.topic }}</span>
      <p class="text-body-md text-on-surface leading-relaxed">{{ post.content }}</p>
    </div>

    <div v-if="post.images.length" class="w-full h-48 rounded-DEFAULT overflow-hidden mb-sm bg-surface-variant">
      <img :src="post.images[0]" alt="Post image" class="w-full h-full object-cover" />
    </div>

    <div class="flex items-center justify-between pt-xs border-t border-surface-variant/30 text-text-muted">
      <button @click="toggleLike" :class="post.isLiked ? 'text-tertiary-container' : 'hover:text-primary'" class="flex items-center gap-base cursor-pointer transition-colors">
        <span class="material-symbols-outlined text-[20px]" :style="likeStyle()">favorite</span>
        <span class="text-label-sm">{{ post.likes }}</span>
      </button>
      <button class="flex items-center gap-base hover:text-secondary transition-colors cursor-pointer">
        <span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 0;">chat_bubble</span>
        <span class="text-label-sm">{{ post.comments }}</span>
      </button>
      <button class="flex items-center gap-base hover:text-text-main transition-colors cursor-pointer">
        <span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 0;">share</span>
        <span class="text-label-sm">分享</span>
      </button>
    </div>
  </article>
</template>
