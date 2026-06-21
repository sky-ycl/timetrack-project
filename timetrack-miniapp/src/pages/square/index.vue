<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { usePostStore } from '@/stores/post'
import PostCard from '@/components/square/PostCard.vue'

const postStore = usePostStore()
const searchQuery = ref('')
const activeTopic = ref('')

const topics = ['#每日晨读', '#运动健身', '#极简生活', '#健康饮食', '#冥想时刻']

onMounted(() => postStore.fetchList())

function filterByTopic(topic: string) {
  activeTopic.value = activeTopic.value === topic ? '' : topic
  postStore.fetchList(activeTopic.value || undefined)
}

function onLike(postId: string) {
  postStore.toggleLike(postId)
}

function goDetail(postId: string) {
  uni.navigateTo({ url: `/pages/post-detail/index?id=${postId}` })
}
import AppTabbar from '@/components/layout/AppTabbar.vue'
</script>

<template>
  <view class="px-safe pb-24 flex-col gap-lg" style="padding-top: calc(var(--status-bar-height) + 40px);">
    <wd-search v-model="searchQuery" placeholder="探索习惯与生活方式..." />

    <view class="flex gap-sm overflow-x-auto pb-xs">
      <wd-tag
        v-for="t in topics" :key="t"
        :type="activeTopic === t ? 'primary' : 'default'"
        size="small"
        @click="filterByTopic(t)"
      >{{ t }}</wd-tag>
    </view>

    <view>
      <view v-for="post in postStore.posts" :key="post.id" class="mb-md">
        <PostCard
          :post="post"
          @like="onLike"
          @tap="goDetail"
        />
      </view>
      <wd-loadmore v-if="postStore.posts.length > 0" state="finished" />
    </view>
  </view>
  <AppTabbar />

</template>
