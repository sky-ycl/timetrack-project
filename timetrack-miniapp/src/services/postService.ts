import { request } from '@/api/index'
import type { Post } from '@/mock/types'

/**
 * 获取广场动态列表（分页）
 */
export function fetchPosts(options?: { topic?: string; page?: number; size?: number }): Promise<{
  list: Post[]
  total: number
  page: number
  size: number
}> {
  const params = new URLSearchParams()
  if (options?.topic) params.set('topic', options.topic)
  if (options?.page) params.set('page', String(options.page))
  if (options?.size) params.set('size', String(options.size))
  const qs = params.toString() ? `?${params.toString()}` : ''

  return request<{ list: Post[]; total: number; page: number; size: number }>({
    url: `/api/posts${qs}`,
    method: 'GET',
  })
}

/**
 * 点赞/取消点赞
 */
export function toggleLike(postId: string): Promise<{ liked: boolean; likesCount: number }> {
  return request<{ liked: boolean; likesCount: number }>({
    url: `/api/posts/${postId}/like`,
    method: 'POST',
  })
}
