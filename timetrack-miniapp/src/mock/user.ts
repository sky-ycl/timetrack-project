import type { User, UserStats } from './types'

export const mockUser: User = {
  id: 'MINIMAL_8821',
  nickname: '极简肝帝',
  email: 'hello@example.com',
  avatar: '',
  gender: 'female',
  bio: '保持呼吸，慢一点也没关系。',
  birthday: '1998-05-20',
  city: '杭州市',
  streak: 46,
  createdAt: '2026-01-15T08:00:00.000Z',
}

export const mockUserStats: UserStats = {
  totalCheckins: 158,
  monthlyRate: 92,
  activeGoals: 4,
  maxStreak: 52,
  medals: 12,
  totalLikes: 286,
}
