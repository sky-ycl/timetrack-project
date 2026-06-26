import { request } from '@/api/index'
import type { CheckinRecord, Mood } from '@/mock/types'

/**
 * 发布打卡
 */
export function publishCheckin(data: {
  goalId?: string
  mood: Mood
  content: string
  images: string[]
  isPublic: boolean
  tags: string[]
}): Promise<CheckinRecord> {
  return request<CheckinRecord>({
    url: '/api/checkins',
    method: 'POST',
    data: {
      goalId: data.goalId ? Number(data.goalId) : undefined,
      content: data.content,
      mood: moodToNumber(data.mood),
      images: data.images,
      isPublic: data.isPublic,
      tags: data.tags,
    },
    showLoading: true,
  })
}

/**
 * 获取月度打卡记录
 */
export function fetchMonthlyCheckins(year: number, month: number): Promise<CheckinRecord[]> {
  return request<CheckinRecord[]>({
    url: `/api/checkins?year=${year}&month=${month}`,
    method: 'GET',
  })
}

/**
 * 上传打卡媒体
 */
export async function uploadCheckinMedia(filePath: string): Promise<{ url: string }> {
  const { uploadFile } = await import('@/api/index')
  return uploadFile<{ url: string }>('/api/checkins/media', filePath)
}

// 枚举转换: Mood → number
function moodToNumber(mood: Mood): number {
  const map: Record<Mood, number> = { happy: 0, calm: 1, neutral: 2, tired: 3, sad: 4 }
  return map[mood]
}
