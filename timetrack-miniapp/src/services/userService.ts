import { mockUser, mockUserStats } from '@/mock/user'
import type { User, UserStats } from '@/mock/types'

export function fetchUser(): Promise<User> {
  return Promise.resolve({ ...mockUser })
}

export function fetchUserStats(): Promise<UserStats> {
  return Promise.resolve({ ...mockUserStats })
}

export function updateUser(data: Partial<User>): Promise<User> {
  const updated = { ...mockUser, ...data }
  return Promise.resolve(updated)
}

export function login(email: string, code: string): Promise<{ token: string; user: User }> {
  // Mock login — always succeed with demo token
  return Promise.resolve({
    token: 'mock_token_demo_2026',
    user: { ...mockUser, email },
  })
}
