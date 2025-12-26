import { get, post, put, del } from './index'
import type { Conversation, User, GroupMember, Group } from '../types'

export interface CreateConversationParams {
  type: 'PRIVATE' | 'GROUP'
  name?: string
  avatar?: string
  memberIds?: number[]
  targetUserId?: number
}

export interface UpdateGroupParams {
  name?: string
  avatar?: string
  description?: string
}

export const conversationApi = {
  // 获取会话列表
  getConversations: () => get<Conversation[]>('/conversations'),

  // 获取会话详情
  getConversation: (id: number) => get<Conversation>(`/conversations/${id}`),

  // 创建会话
  createConversation: (params: CreateConversationParams) =>
    post<Conversation>('/conversations', params),

  // 获取或创建私聊会话
  getOrCreatePrivateConversation: (targetUserId: number) =>
    post<Conversation>(`/conversations/private/${targetUserId}`),

  // 删除会话（仅自己可见）
  deleteConversation: (id: number) => del<void>(`/conversations/${id}`),

  // 置顶会话
  pinConversation: (id: number, isPinned: boolean = true) =>
    put<void>(`/conversations/${id}/pin?isPinned=${isPinned}`),

  // 设置免打扰
  muteConversation: (id: number, isMuted: boolean = true) =>
    put<void>(`/conversations/${id}/mute?isMuted=${isMuted}`),

  // 标记会话已读
  markAsRead: (id: number | string, lastMessageId: number | string) =>
    put<void>(`/conversations/${id}/read?lastMessageId=${lastMessageId}`),

  // 获取会话成员ID列表
  getMembers: (id: number) => get<number[]>(`/conversations/${id}/members`),

  // 获取群聊成员详细信息
  getGroupMembers: (id: number) => get<GroupMember[]>(`/conversations/${id}/group-members`),

  // 获取群组信息
  getGroupInfo: (id: number) => get<Group>(`/conversations/${id}/group`),

  // 更新群组信息
  updateGroup: (id: number, params: UpdateGroupParams) =>
    put<Group>(`/conversations/${id}/group`, params),

  // 添加群成员
  addGroupMembers: (id: number, memberIds: number[]) =>
    post<void>(`/conversations/${id}/group-members`, { memberIds }),

  // 移除群成员
  removeGroupMember: (id: number, memberId: number) =>
    del<void>(`/conversations/${id}/group-members/${memberId}`),

  // 退出群组
  leaveGroup: (id: number) => post<void>(`/conversations/${id}/leave`),

  // 解散群组
  dissolveGroup: (id: number) => del<void>(`/conversations/${id}/group`),

  // 检查是否是管理员
  isAdmin: (id: number) => get<boolean>(`/conversations/${id}/is-admin`),
}
