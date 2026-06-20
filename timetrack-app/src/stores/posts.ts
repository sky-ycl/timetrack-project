import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Post } from '@/mock/types'
import { mockPosts } from '@/mock/posts'
import { loadFromStorage, saveToStorage } from '@/mock/localStorage'

export const usePostsStore = defineStore('posts', () => {
  const posts = ref<Post[]>(loadFromStorage('posts', mockPosts))

  function toggleLike(postId: string) {
    const post = posts.value.find(p => p.id === postId)
    if (post) {
      post.isLiked = !post.isLiked
      post.likes += post.isLiked ? 1 : -1
      saveToStorage('posts', posts.value)
    }
  }

  function fetchPosts() {
    return posts.value
  }

  function loadMore() {
    return posts.value
  }

  return { posts, toggleLike, fetchPosts, loadMore }
})
