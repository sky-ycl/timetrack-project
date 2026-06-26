import { request } from '@/api/index'
import type { User, UserStats } from '@/mock/types'

/**
 * 发送邮箱验证码
 */
export function sendCode(email: string): Promise<void> {
  return request<void>({
    url: '/api/auth/send-code',
    method: 'POST',
    data: { email },
    showLoading: true,
  })
}

/**
 * 邮箱验证码登录
 */
export function login(email: string, code: string): Promise<{ token: string; user: User }> {
  return request<{ token: string; user: User }>({
    url: '/api/auth/login',
    method: 'POST',
    data: { email, code },
    showLoading: true,
  })
}

/**
 * 获取当前用户信息
 */
export function fetchUser(): Promise<User> {
  return request<User>({
    url: '/api/user/profile',
    method: 'GET',
  })
}

/**
 * 获取用户统计数据
 */
export function fetchUserStats(): Promise<UserStats> {
  return request<UserStats>({
    url: '/api/user/stats',
    method: 'GET',
  })
}

/**
 * 更新用户信息
 */
export function updateUser(data: Partial<User>): Promise<void> {
  return request<void>({
    url: '/api/user/profile',
    method: 'PUT',
    data,
  })
}

/**
 * 上传头像
 */
export async function uploadAvatar(filePath: string): Promise<{ url: string }> {
  const { uploadFile } = await import('@/api/index')
  return uploadFile<{ url: string }>('/api/user/avatar', filePath)
}
