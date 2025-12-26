import { get, post, put, del, uploadFile } from './index'
import type { User, PageResult } from '../types'

export interface LoginParams {
  username: string
  password: string
}

export interface LoginResult {
  accessToken: string
  refreshToken: string
  expiresIn: number
  user: User
}

export interface RegisterParams {
  username: string
  password: string
  nickname: string
  email?: string
  phone?: string
}

export interface UpdateUserParams {
  nickname?: string
  avatar?: string
  email?: string
  phone?: string
}

export interface UpdatePasswordParams {
  oldPassword: string
  newPassword: string
}

// 用户认证
export const userApi = {
  // 登录
  login: (params: LoginParams) => post<LoginResult>('/auth/login', params),

  // 注册
  register: (params: RegisterParams) => post<User>('/auth/register', params),

  // 刷新 Token
  refreshToken: (refreshToken: string) => post<LoginResult>('/auth/refresh', { refreshToken }),

  // 退出登录
  logout: () => post<void>('/auth/logout'),

  // 获取当前用户信息
  getCurrentUser: () => get<User>('/user/me'),

  // 更新用户信息
  updateUser: (params: UpdateUserParams) => put<User>('/user/me', params),

  // 修改密码
  updatePassword: (params: UpdatePasswordParams) => put<void>('/user/password', params),

  // 上传头像
  uploadAvatar: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return uploadFile<{ url: string }>('/user/avatar', formData)
  },

  // 根据 ID 获取用户
  getUserById: (id: number) => get<User>(`/user/${id}`),

  // 搜索用户
  searchUsers: (keyword: string, page = 1, pageSize = 20) =>
    get<PageResult<User>>('/user/search', { keyword, page, pageSize }),

  // 获取用户在线状态
  getUserOnlineStatus: (userIds: number[]) =>
    post<Record<number, boolean>>('/user/online-status', { userIds }),

  // 获取好友列表
  getFriends: () => get<User[]>('/friends'),

  // 获取好友请求列表
  getFriendRequests: () => get<User[]>('/friends/requests'),

  // 发送好友请求
  sendFriendRequest: (userId: number, message?: string) =>
    post<void>(`/friends/request/${userId}`, { message }),

  // 接受好友请求
  acceptFriendRequest: (requestId: number) =>
    post<void>(`/friends/requests/${requestId}/accept`),

  // 拒绝好友请求
  rejectFriendRequest: (requestId: number) =>
    post<void>(`/friends/requests/${requestId}/reject`),

  // 删除好友
  deleteFriend: (userId: number) =>
    del<void>(`/friends/${userId}`),

  // 获取用户设置
  getSettings: () => get<string>('/user/settings'),

  // 更新用户设置
  updateSettings: (settings: string) => put<void>('/user/settings', settings, {
    headers: { 'Content-Type': 'application/json' }
  }),
}
