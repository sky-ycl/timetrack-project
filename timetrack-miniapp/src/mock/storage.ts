export function loadFromStorage<T>(key: string, fallback: T): T {
  try {
    const stored = uni.getStorageSync(key)
    if (stored) return JSON.parse(stored) as T
  } catch {}
  uni.setStorageSync(key, JSON.stringify(fallback))
  return fallback
}

export function saveToStorage<T>(key: string, data: T): void {
  uni.setStorageSync(key, JSON.stringify(data))
}
