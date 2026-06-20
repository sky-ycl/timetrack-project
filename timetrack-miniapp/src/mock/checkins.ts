import type { CheckinRecord } from './types'

// Generate check-in records for June 2026 (days 1-19)
function generateJuneCheckins(): CheckinRecord[] {
  const records: CheckinRecord[] = []
  const moods: CheckinRecord['mood'][] = ['happy', 'calm', 'neutral', 'tired', 'sad']
  const contents = [
    '今天读完了《原子习惯》第一章，受益匪浅。',
    '完成晨跑 5 公里！感觉很好。',
    '按时早睡的一天，精神不错。',
    '学习了一小时西语，坚持！',
    '今天有点疲惫，但完成了基础打卡。',
  ]

  for (let day = 1; day <= 19; day++) {
    const dateStr = `2026-06-${String(day).padStart(2, '0')}`
    records.push({
      id: `c${day}`,
      goalId: day % 2 === 0 ? 'g1' : 'g3',
      date: dateStr,
      mood: moods[day % moods.length],
      content: contents[day % contents.length],
      images: [],
      isPublic: true,
      tags: [day % 2 === 0 ? '#每日晨读' : '#极简生活'],
      reminder: null,
      createdAt: `${dateStr}T08:00:00.000Z`,
    })
  }
  return records
}

export const mockCheckins: CheckinRecord[] = generateJuneCheckins()
