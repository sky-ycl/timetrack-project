import { storage } from '@/utils/storage'

// 后端 API 基础地址（开发环境）
const BASE_URL = 'http://localhost:8080'

interface RequestConfig {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: Record<string, unknown> | unknown
  showLoading?: boolean
  contentType?: string
}

export async function request<T>(config: RequestConfig): Promise<T> {
  const { url, method = 'GET', data, showLoading = false, contentType = 'application/json' } = config

  if (showLoading) uni.showLoading({ title: '加载中...', mask: true })

  try {
    const token = storage.get<string>('token')
    const res = await uni.request({
      url: `${BASE_URL}${url}`,
      method,
      data,
      header: {
        'Content-Type': contentType,
        ...(token ? { Authorization: `${token}` } : {}),
      },
    })

    if (res.statusCode !== 200) {
      // 401 未登录 → 跳转登录页
      if (res.statusCode === 401) {
        storage.remove('token')
        storage.remove('user')
        uni.reLaunch({ url: '/pages/login/index' })
        throw new Error('未登录')
      }
      uni.showToast({ title: `请求失败 (${res.statusCode})`, icon: 'none' })
      throw new Error(`HTTP ${res.statusCode}`)
    }

    // 后端统一响应格式: { code: 200, message: "success", data: {} }
    const body = res.data as { code: number; data: T; message: string }
    if (body.code === 401) {
      // 业务层返回 401
      storage.remove('token')
      storage.remove('user')
      uni.reLaunch({ url: '/pages/login/index' })
      throw new Error('未登录')
    }
    if (body.code !== 200) {
      uni.showToast({ title: body.message || '请求失败', icon: 'none' })
      throw new Error(body.message)
    }

    return body.data
  } catch (err) {
    if ((err as Error).message && !(err as Error).message.startsWith('HTTP')) {
      uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
    }
    throw err
  } finally {
    if (showLoading) uni.hideLoading()
  }
}

// 文件上传专用（multipart/form-data）
export async function uploadFile<T>(url: string, filePath: string, name = 'file'): Promise<T> {
  const token = storage.get<string>('token')

  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: `${BASE_URL}${url}`,
      filePath,
      name,
      header: token ? { Authorization: `${token}` } : {},
      success: (res) => {
        if (res.statusCode !== 200) {
          reject(new Error(`Upload failed: ${res.statusCode}`))
          return
        }
        const body = JSON.parse(res.data) as { code: number; data: T; message: string }
        if (body.code !== 200) {
          uni.showToast({ title: body.message || '上传失败', icon: 'none' })
          reject(new Error(body.message))
          return
        }
        resolve(body.data)
      },
      fail: (err) => {
        uni.showToast({ title: '上传失败', icon: 'none' })
        reject(err)
      },
    })
  })
}
