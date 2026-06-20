import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Post } from '@/mock/types'
import { fetchPosts, toggleLike as toggleLikeService } from '@/services/postService'

export const usePostStore = defineStore('post', () => {
  const posts = ref<Post[]>([])
  const currentPost = ref<Post | null>(null)

  async function fetchList(topic?: string) {
    posts.value = await fetchPosts(topic)
  }

  function setCurrentPost(postId: string) {
    currentPost.value = posts.value.find(p => p.id === postId) || null
  }

  async function toggleLike(postId: string) {
    const updated = await toggleLikeService(postId)
    const idx = posts.value.findIndex(p => p.id === postId)
    if (idx !== -1) posts.value[idx] = updated
    if (currentPost.value?.id === postId) currentPost.value = updated
  }

  return { posts, currentPost, fetchList, setCurrentPost, toggleLike }
})
