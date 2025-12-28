import axios, { type AxiosInstance, type AxiosRequestConfig, type AxiosResponse, type InternalAxiosRequestConfig } from 'axios'
import type { ApiResponse } from '../types'

/**
 * 将 JSON 字符串中的大整数（超过 JS 安全整数范围）转换为字符串
 * 用于处理后端返回的雪花算法 ID 等大整数
 */
const transformBigIntToString = (data: string): string => {
  if (!data || typeof data !== 'string') return data
  // 匹配 JSON 中的纯数字（不在引号内），将超过安全范围的大整数用引号包裹
  return data.replace(/:\s*(\d{16,})\s*([,}\]])/g, (match, num, suffix) => {
    // 超过 JS 安全整数范围的数字转为字符串
    if (BigInt(num) > BigInt(Number.MAX_SAFE_INTEGER)) {
      return `: "${num}"${suffix}`
    }
    return match
  })
}

// Token 刷新状态
let isRefreshing = false
let refreshSubscribers: Array<(token: string) => void> = []

// 订阅 token 刷新
const subscribeTokenRefresh = (callback: (token: string) => void) => {
  refreshSubscribers.push(callback)
}

// 通知所有订阅者
const onTokenRefreshed = (token: string) => {
  refreshSubscribers.forEach(callback => callback(token))
  refreshSubscribers = []
}

// 刷新 token
const refreshAccessToken = async (baseURL: string): Promise<string | null> => {
  const refreshToken = localStorage.getItem('refresh_token')
  if (!refreshToken) {
    return null
  }

  try {
    const response = await axios.post<ApiResponse<{ accessToken: string; refreshToken: string }>>(
      `${baseURL}/auth/refresh`,
      { refreshToken }
    )

    if (response.data.code === 200 && response.data.data) {
      const { accessToken, refreshToken: newRefreshToken } = response.data.data
      localStorage.setItem('access_token', accessToken)
      if (newRefreshToken) {
        localStorage.setItem('refresh_token', newRefreshToken)
      }
      return accessToken
    }
  } catch (error) {
    console.error('Token 刷新失败:', error)
  }

  return null
}

// 跳转到登录页
const redirectToLogin = () => {
  localStorage.removeItem('access_token')
  localStorage.removeItem('refresh_token')
  // 避免重复跳转
  if (!window.location.pathname.includes('/login')) {
    window.location.href = '/login'
  }
}

// 创建 axios 实例
const createApiClient = (baseURL: string): AxiosInstance => {
  const instance = axios.create({
    baseURL,
    timeout: 30000,
    headers: {
      'Content-Type': 'application/json'
    },
    // 自定义 JSON 转换，处理大整数
    transformResponse: [(data) => {
      if (typeof data === 'string') {
        try {
          return JSON.parse(transformBigIntToString(data))
        } catch {
          return data
        }
      }
      return data
    }]
  })

  // 请求拦截器
  instance.interceptors.request.use(
    (config) => {
      const token = localStorage.getItem('access_token')
      if (token) {
        config.headers.Authorization = `Bearer ${token}`
      }
      return config
    },
    (error) => {
      return Promise.reject(error)
    }
  )

  // 响应拦截器
  instance.interceptors.response.use(
    (response: AxiosResponse<ApiResponse>) => {
      const { data } = response
      if (data.code === 200) {
        return response
      }
      // 处理业务错误 401
      if (data.code === 401) {
        redirectToLogin()
      }
      return Promise.reject(new Error(data.message || '请求失败'))
    },
    async (error) => {
      const originalRequest = error.config as InternalAxiosRequestConfig & { _retry?: boolean }

      // 处理 401 错误 - 尝试刷新 token
      if (error.response?.status === 401 && !originalRequest._retry) {
        // 如果已经在刷新中，等待刷新完成
        if (isRefreshing) {
          return new Promise((resolve) => {
            subscribeTokenRefresh((token: string) => {
              originalRequest.headers.Authorization = `Bearer ${token}`
              resolve(instance(originalRequest))
            })
          })
        }

        originalRequest._retry = true
        isRefreshing = true

        try {
          const newToken = await refreshAccessToken(baseURL)

          if (newToken) {
            // 刷新成功，通知所有等待的请求
            onTokenRefreshed(newToken)
            originalRequest.headers.Authorization = `Bearer ${newToken}`
            return instance(originalRequest)
          } else {
            // 刷新失败，跳转登录
            redirectToLogin()
          }
        } catch (refreshError) {
          redirectToLogin()
          return Promise.reject(refreshError)
        } finally {
          isRefreshing = false
        }
      }

      // 处理其他网络错误
      if (error.response) {
        switch (error.response.status) {
          case 403:
            console.error('没有权限访问')
            break
          case 404:
            console.error('请求的资源不存在')
            break
          case 500:
            console.error('服务器错误')
            break
        }
      }
      return Promise.reject(error)
    }
  )

  return instance
}

// API 客户端实例
let apiClient: AxiosInstance | null = null

export const initApiClient = (baseURL: string) => {
  apiClient = createApiClient(baseURL)
}

export const getApiClient = (): AxiosInstance => {
  if (!apiClient) {
    throw new Error('API client not initialized. Call initApiClient first.')
  }
  return apiClient
}

// 通用请求方法
export const request = async <T>(config: AxiosRequestConfig): Promise<T> => {
  const response = await getApiClient().request<ApiResponse<T>>(config)
  return response.data.data
}

export const get = async <T>(url: string, params?: any): Promise<T> => {
  return request<T>({ method: 'GET', url, params })
}

export const post = async <T>(url: string, data?: any): Promise<T> => {
  return request<T>({ method: 'POST', url, data })
}

// 文件上传专用方法
export const uploadFile = async <T>(url: string, formData: FormData): Promise<T> => {
  const client = getApiClient()
  const response = await client.post<ApiResponse<T>>(url, formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
  return response.data.data
}

export const put = async <T>(url: string, data?: any): Promise<T> => {
  return request<T>({ method: 'PUT', url, data })
}

export const del = async <T>(url: string, params?: any): Promise<T> => {
  return request<T>({ method: 'DELETE', url, params })
}

// 用户 API
export * from './user'
export * from './message'
export * from './conversation'
export * from './group'
export * from './file'
export * from './search'
