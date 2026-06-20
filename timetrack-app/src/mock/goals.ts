import type { Goal } from './types'

export const mockGoals: Goal[] = [
  {
    id: 'g1', name: '每日早起阅读', icon: 'menu_book',
    color: '#126d27', bgColor: '#E8F5E9',
    frequency: 'daily', status: 'active',
    streak: 21, totalCount: 42, progress: 70,
    createdAt: '2026-05-01',
  },
  {
    id: 'g2', name: '晨间健身', icon: 'fitness_center',
    color: '#006688', bgColor: '#E1F5FE',
    frequency: 'daily', status: 'active',
    streak: 5, totalCount: 15, progress: 40,
    createdAt: '2026-05-15',
  },
  {
    id: 'g3', name: '23:00 前早睡', icon: 'bed',
    color: '#E65100', bgColor: '#FFF3E0',
    frequency: 'daily', status: 'active',
    streak: 14, totalCount: 28, progress: 90,
    createdAt: '2026-04-20',
  },
  {
    id: 'g4', name: '学习西班牙语', icon: 'language',
    color: '#4A148C', bgColor: '#F3E5F5',
    frequency: 'daily', status: 'active',
    streak: 2, totalCount: 10, progress: 23,
    createdAt: '2026-06-01',
  },
]
