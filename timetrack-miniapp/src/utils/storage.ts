export const storage = {
  get<T>(key: string): T | null {
    try {
      const raw = uni.getStorageSync(key)
      return raw ? (JSON.parse(raw) as T) : null
    } catch {
      return null
    }
  },

  set(key: string, value: unknown): void {
    try {
      uni.setStorageSync(key, JSON.stringify(value))
    } catch {
      // silently fail on storage full
    }
  },

  remove(key: string): void {
    try {
      uni.removeStorageSync(key)
    } catch {
      // silently fail
    }
  },
}
