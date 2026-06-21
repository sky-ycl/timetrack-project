<script setup lang="ts">
import type { Post } from '@/mock/types'

const props = defineProps<{ post: Post }>()
const emit = defineEmits<{ like: [postId: string]; tap: [postId: string] }>()
</script>

<template>
  <view class="card p-md flex-col gap-sm" @click="emit('tap', post.id)">
    <view class="flex items-center justify-between">
      <view class="flex items-center gap-xs">
        <wd-avatar :src="post.author.avatar" size="40px" />
        <view class="flex-col">
          <text class="text-title-lg text-text-main block">{{ post.author.nickname }}</text>
          <text class="text-label-sm text-text-muted mt-1 block">{{ post.createdAt }}</text>
        </view>
      </view>
    </view>

    <view>
      <wd-tag v-for="tag in post.tags" :key="tag" type="primary" size="small" class="mr-xs">
        {{ tag }}
      </wd-tag>
      <text class="text-body-md text-text-main mt-sm block">{{ post.content }}</text>
    </view>

    <view class="flex items-center justify-between pt-xs border-t border-outline-variant/20">
      <view class="flex items-center gap-base" @click.stop="emit('like', post.id)">
        <wd-icon :name="post.hasLiked ? 'heart-filled' : 'heart'" size="20px" :color="post.hasLiked ? '#f884ae' : '#7F8C8D'" />
        <text class="text-label-sm text-text-muted">{{ post.likes }}</text>
      </view>
      <view class="flex items-center gap-base">
        <wd-icon name="chat" size="20px" color="#7F8C8D" />
        <text class="text-label-sm text-text-muted">{{ post.comments }}</text>
      </view>
      <view class="flex items-center gap-base">
        <wd-icon name="share" size="20px" color="#7F8C8D" />
      </view>
    </view>
  </view>
</template>
