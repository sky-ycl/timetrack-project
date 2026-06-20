// ===== 目标 =====
export type GoalStatus = 'active' | 'completed' | 'paused'
export type GoalFrequency = 'daily' | 'weekday' | 'custom'

export interface Goal {
  id: string
  name: string
  icon: string           // Material icon name, e.g. 'menu_book'
  color: string          // CSS color value for icon background
  streak: number         // current check-in streak (days)
  totalCount: number     // total check-in count
  progress: number       // 0-100 percentage
  status: GoalStatus
  frequency: GoalFrequency
  createdAt: string      // ISO date string
}

// ===== 打卡记录 =====
export type Mood = 'happy' | 'calm' | 'neutral' | 'tired' | 'sad'

export interface CheckinRecord {
  id: string
  goalId: string | null  // null = standalone check-in
  date: string           // YYYY-MM-DD
  mood: Mood
  content: string
  images: string[]       // file paths or URLs
  isPublic: boolean
  tags: string[]
  reminder: string | null
  createdAt: string      // ISO datetime
}

// ===== 广场动态 =====
export interface Post {
  id: string
  author: {
    nickname: string
    avatar: string
  }
  content: string
  mood: Mood
  tags: string[]
  image: string | null
  likes: number
  hasLiked: boolean
  comments: number
  createdAt: string
}

// ===== 用户 =====
export type Gender = 'male' | 'female' | 'secret'

export interface User {
  id: string
  nickname: string
  email: string
  avatar: string
  gender: Gender
  bio: string
  birthday: string       // YYYY-MM-DD
  city: string
  streak: number         // continuous check-in days
  createdAt: string
}

export interface UserStats {
  totalCheckins: number
  monthlyRate: number    // 0-100
  activeGoals: number
  maxStreak: number
  medals: number
  totalLikes: number
}

// ===== 日历 =====
export interface CalendarDay {
  date: number
  isChecked: boolean
  isToday: boolean
}
