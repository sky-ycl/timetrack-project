import { storage } from '@/utils/storage'

const BASE_URL = ''

interface RequestConfig {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: Record<string, unknown>
  showLoading?: boolean
}

export async function request<T>(config: RequestConfig): Promise<T> {
  const { url, method = 'GET', data, showLoading = false } = config

  if (showLoading) uni.showLoading({ title: '加载中...', mask: true })

  try {
    const token = storage.get<string>('token')
    const res = await uni.request({
      url: `${BASE_URL}${url}`,
      method,
      data,
      header: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
    })

    if (res.statusCode !== 200) {
      throw new Error(`HTTP ${res.statusCode}`)
    }

    const body = res.data as { code: number; data: T; message: string }
    if (body.code !== 0) {
      uni.showToast({ title: body.message, icon: 'none' })
      throw new Error(body.message)
    }

    return body.data
  } catch (err) {
    uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
    throw err
  } finally {
    if (showLoading) uni.hideLoading()
  }
}
