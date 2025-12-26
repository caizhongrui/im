import axios, { type AxiosInstance, type AxiosRequestConfig, type AxiosResponse } from 'axios'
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
      // 处理业务错误
      if (data.code === 401) {
        // Token 过期，跳转登录
        localStorage.removeItem('access_token')
        window.location.href = '/login'
      }
      return Promise.reject(new Error(data.message || '请求失败'))
    },
    (error) => {
      // 处理网络错误
      if (error.response) {
        switch (error.response.status) {
          case 401:
            localStorage.removeItem('access_token')
            window.location.href = '/login'
            break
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
