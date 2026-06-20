import { mockPosts } from '@/mock/posts'
import type { Post } from '@/mock/types'

export function fetchPosts(topic?: string): Promise<Post[]> {
  const result = topic
    ? mockPosts.filter(p => p.tags.includes(topic))
    : [...mockPosts]
  return Promise.resolve(result)
}

export function toggleLike(postId: string): Promise<Post> {
  const post = mockPosts.find(p => p.id === postId)
  if (!post) return Promise.reject(new Error('Post not found'))
  post.hasLiked = !post.hasLiked
  post.likes += post.hasLiked ? 1 : -1
  return Promise.resolve({ ...post })
}
