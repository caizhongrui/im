import { get, post, put, del } from './index'
import type { Message, PageResult, CodeSnippet, MessageReadInfo, ForwardType } from '../types'

export interface SendMessageParams {
  conversationId: number
  type: string
  content: string
  replyToId?: number
  atUserIds?: number[]
}

export interface SendCodeParams {
  conversationId: number
  language: string
  code: string
  title?: string
}

export const messageApi = {
  // 发送消息
  sendMessage: (params: SendMessageParams) => post<Message>('/messages', params),

  // 发送代码片段
  sendCode: (params: SendCodeParams) => post<Message>('/code/send', params),

  // 获取消息列表
  getMessages: (conversationId: number, params?: { beforeMessageId?: number; limit?: number }) =>
    get<Message[]>(`/messages/conversation/${conversationId}`, {
      beforeMessageId: params?.beforeMessageId,
      limit: params?.limit ?? 50
    }),

  // 获取消息详情
  getMessage: (messageId: number) => get<Message>(`/messages/${messageId}`),

  // 撤回消息
  revokeMessage: (messageId: number) => post<void>(`/messages/${messageId}/revoke`),

  // 编辑消息
  editMessage: (messageId: number, content: string) =>
    put<Message>(`/messages/${messageId}`, { content }),

  // 删除消息（仅自己可见）
  deleteMessage: (messageId: number) => del<void>(`/messages/${messageId}`),

  // 标记消息已读
  markAsRead: (messageId: number) =>
    post<void>(`/messages/${messageId}/read`),

  // 标记会话所有消息已读（更新 ES 中的已读状态）
  markAllAsRead: (conversationId: number) =>
    post<void>(`/messages/read/all/${conversationId}`),

  // 批量标记已读（清空会话未读数）
  batchMarkAsRead: (conversationId: number) =>
    post<void>(`/messages/read-all/${conversationId}`),

  // 搜索消息
  searchMessages: (params: {
    keyword: string
    conversationId?: number
    senderId?: number
    startTime?: string
    endTime?: string
    page?: number
    pageSize?: number
  }) => get<PageResult<Message>>('/messages/search', params),

  // 获取代码片段
  getCodeSnippet: (messageId: number) => get<CodeSnippet>(`/messages/${messageId}/code`),

  // 获取 @ 我的消息
  getMentions: (page = 1, pageSize = 20) =>
    get<PageResult<Message>>('/messages/mentions', { page, pageSize }),

  // 获取未读消息
  getUnreadMessages: (conversationId: number) =>
    get<Message[]>(`/messages/unread/${conversationId}`),

  // 批量获取消息
  getMessagesByIds: (messageIds: number[]) =>
    post<Message[]>('/messages/batch', messageIds),

  // 获取消息已读状态
  getReadStatus: (messageId: number) =>
    get<MessageReadInfo>(`/messages/${messageId}/read-status`),

  // 转发消息
  forwardMessages: (params: {
    messageIds: number[]
    targetConversationIds: number[]
    forwardType: ForwardType
  }) => post<Message[]>('/messages/forward', params)
}
