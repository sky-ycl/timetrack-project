import { mockCheckins } from '@/mock/checkins'
import type { CheckinRecord, Mood } from '@/mock/types'

export function fetchMonthlyCheckins(year: number, month: number): Promise<CheckinRecord[]> {
  const prefix = `${year}-${String(month).padStart(2, '0')}`
  const records = mockCheckins.filter(r => r.date.startsWith(prefix))
  return Promise.resolve(records)
}

export function publishCheckin(data: {
  goalId?: string
  mood: Mood
  content: string
  images: string[]
  isPublic: boolean
  tags: string[]
  reminder?: string
}): Promise<CheckinRecord> {
  const record: CheckinRecord = {
    id: `c${Date.now()}`,
    goalId: data.goalId || null,
    date: new Date().toISOString().slice(0, 10),
    mood: data.mood,
    content: data.content,
    images: data.images,
    isPublic: data.isPublic,
    tags: data.tags,
    reminder: data.reminder || null,
    createdAt: new Date().toISOString(),
  }
  mockCheckins.unshift(record)
  return Promise.resolve(record)
}
