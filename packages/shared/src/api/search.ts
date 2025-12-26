import { get } from './index'

export interface SearchMessageParams {
  keyword: string
  conversationId?: number
  senderId?: number
  messageType?: string
  startTime?: string
  endTime?: string
  page?: number
  size?: number
}

export interface MessageSearchResult {
  messageId: number
  conversationId: number
  conversationName?: string
  senderId: number
  senderName: string
  senderAvatar?: string
  type: string
  content: string
  highlightContent?: string
  sendTime: string
}

export interface SearchResultResponse {
  total: number
  page: number
  size: number
  totalPages: number
  results: MessageSearchResult[]
}

export const searchApi = {
  // 搜索消息
  searchMessages: (params: SearchMessageParams) =>
    get<SearchResultResponse>('/search/messages', params),
}
