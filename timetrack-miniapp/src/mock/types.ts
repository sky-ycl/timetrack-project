export interface User {
  id: string
  nickname: string
  avatar: string
  streak: number
  maxStreak: number
}

export interface Goal {
  id: string
  name: string
  icon: string
  color: string
  bgColor: string
  frequency: 'daily' | 'weekday' | 'custom'
  status: 'active' | 'completed' | 'paused'
  streak: number
  totalCount: number
  progress: number
  createdAt: string
}

export interface Checkin {
  id: string
  goalId: string
  date: string
  content: string
  mood: 'happy' | 'calm' | 'neutral' | 'tired' | 'sad'
  images: string[]
  isPublic: boolean
  tags: string[]
  createdAt: string
}

export interface Post {
  id: string
  userId: string
  userName: string
  avatar: string
  content: string
  images: string[]
  topic: string
  likes: number
  comments: number
  isLiked: boolean
  createdAt: string
}
