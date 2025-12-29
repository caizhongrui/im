// 用户相关类型
export interface User {
  id: number
  username: string
  nickname: string
  avatar: string
  email: string
  phone: string
  signature?: string
  status: UserStatus
  online?: boolean
  settings?: string  // JSON格式的用户配置
  lastLoginTime: string
  createdAt: string
  updatedAt: string
}

// 显示模式
export type DisplayMode = 'normal' | 'compact' | 'minimal'

// 主题模式：浅色、深色、跟随系统
export type ThemeMode = 'light' | 'dark' | 'system'

// 用户设置配置
export interface UserSettings {
  theme: string          // 主题色：支持任意 hex 颜色（如 #3b82f6）
  themeMode: ThemeMode   // 主题模式：light-浅色, dark-深色, system-跟随系统
  displayMode: DisplayMode  // 显示模式：normal-正常, compact-精简, minimal-极简
  notification: boolean  // 桌面通知
  sound: boolean         // 消息声音
}

// 默认用户设置
export const DEFAULT_USER_SETTINGS: UserSettings = {
  theme: '#3b82f6',     // 天空蓝
  themeMode: 'system',  // 默认跟随系统
  displayMode: 'normal',
  notification: true,
  sound: true,
}

export enum UserStatus {
  ACTIVE = 'ACTIVE',
  DISABLED = 'DISABLED',
  DELETED = 'DELETED'
}

// 会话相关类型
export interface Conversation {
  id: number
  type: ConversationType
  name: string
  avatar: string
  ownerId: number
  targetId?: number  // 私聊对方ID或群组ID
  online?: boolean   // 私聊对方是否在线
  memberAvatars?: string[]  // 群成员头像列表（用于生成群头像，最多9个）
  memberNames?: string[]    // 群成员昵称列表（用于搜索）
  lastMessage: Message | null
  lastMessageTime: string
  unreadCount: number
  isPinned: boolean
  isMuted: boolean
  createdAt: string
  updatedAt: string
}

export enum ConversationType {
  PRIVATE = 'PRIVATE',
  GROUP = 'GROUP',
  PROJECT = 'PROJECT'
}

// 消息相关类型
export interface Message {
  id: number
  conversationId: number
  senderId: number
  senderName?: string
  senderAvatar?: string
  sender?: User  // 可选，兼容旧代码
  type: MessageType
  content: string
  replyToId: number | null
  replyTo?: Message  // 回复的消息
  atUserIds: number[]
  status: MessageStatus
  sendTime: string
  createdAt: string
  updatedAt?: string
  isNew?: boolean  // 前端标记新消息动画
  // 已读状态
  readCount?: number  // 已读人数
  isRead?: boolean    // 是否已读（私聊用）
}

export enum MessageType {
  TEXT = 'TEXT',
  IMAGE = 'IMAGE',
  FILE = 'FILE',
  CODE = 'CODE',
  SYSTEM = 'SYSTEM',
  REVOKED = 'REVOKED',
  FORWARD = 'FORWARD'  // 合并转发的聊天记录
}

// 转发类型
export enum ForwardType {
  SINGLE = 'SINGLE',  // 逐条转发
  MERGE = 'MERGE'     // 合并转发
}

// 合并转发消息内容结构
export interface ForwardMessageContent {
  title: string           // 标题，如"张三和李四的聊天记录"
  messages: ForwardedMessage[]  // 消息列表
}

// 转发的消息项
export interface ForwardedMessage {
  senderName: string
  content: string
  type: string
  sendTime: string
}

export enum MessageStatus {
  SENDING = 'SENDING',
  SENT = 'SENT',
  DELIVERED = 'DELIVERED',
  READ = 'READ',
  REVOKED = 'REVOKED',
  FAILED = 'FAILED'
}

// 消息已读状态类型
export interface MessageReader {
  userId: number
  nickname: string
  avatar: string
  readTime: string
}

// 未读成员信息
export interface MessageUnreader {
  userId: number
  nickname: string
  avatar: string
}

export interface MessageReadInfo {
  messageId: number
  readCount: number      // 已读人数
  totalCount: number     // 总人数（群聊用，私聊为1）
  allRead?: boolean      // 是否全部已读
  isRead?: boolean       // 是否已读（兼容）
  readers?: MessageReader[]    // 已读成员列表（兼容旧字段名）
  readUsers?: MessageReader[]  // 已读成员列表
  unreadUsers?: MessageUnreader[]  // 未读成员列表
}

// 群组相关类型
export interface Group {
  id: number
  name: string
  avatar: string
  description: string
  ownerId: number
  owner: User
  type: GroupType
  maxMembers: number
  memberCount: number
  projectId: number | null
  createdAt: string
  updatedAt: string
}

export enum GroupType {
  NORMAL = 'NORMAL',
  PROJECT = 'PROJECT'
}

export interface GroupMember {
  userId: number
  nickname: string      // 用户昵称
  avatar: string
  role: GroupMemberRole
  groupNickname?: string  // 群内昵称
  joinTime: string
  online?: boolean       // 在线状态
}

export enum GroupMemberRole {
  OWNER = 'OWNER',
  ADMIN = 'ADMIN',
  MEMBER = 'MEMBER'
}

// 群组共享文件类型
export interface GroupFile {
  id: number
  groupId: number
  fileId: number
  uploaderId: number
  uploaderName?: string
  uploaderAvatar?: string
  description?: string
  downloadCount: number
  fileName: string
  fileSize: number
  fileType: string
  fileUrl: string
  createdAt: string
}

// 文件相关类型
export interface FileInfo {
  id: number
  name: string
  originalName: string
  size: number
  type: string
  path: string
  url: string
  uploaderId: number
  createdAt: string
}

// 代码片段类型
export interface CodeSnippet {
  id: number
  messageId: number
  language: string
  code: string
  title: string
  createdAt: string
}

// API 响应类型
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
  totalPages: number
}

// WebSocket 消息类型
export interface WSMessage<T = any> {
  type: WSMessageType
  data: T
  timestamp: number
  seq: number
}

export enum WSMessageType {
  MESSAGE = 'MESSAGE',
  ACK = 'ACK',
  PING = 'PING',
  PONG = 'PONG',
  NOTIFY = 'NOTIFY',
  TYPING = 'TYPING',
  READ = 'READ',
  ONLINE = 'ONLINE',
  OFFLINE = 'OFFLINE',
  FRIEND_REQUEST = 'FRIEND_REQUEST',
  FRIEND_ACCEPTED = 'FRIEND_ACCEPTED',
  FRIEND_REJECTED = 'FRIEND_REJECTED',
  GROUP_EVENT = 'GROUP_EVENT',
  REVOKE = 'REVOKE',
  KICKED = 'KICKED'  // 被踢下线（其他设备登录）
}

// 群组事件类型
export type GroupEventType =
  | 'GROUP_UPDATED'
  | 'GROUP_MEMBER_ADDED'
  | 'GROUP_MEMBER_REMOVED'
  | 'GROUP_MEMBER_LEFT'
  | 'GROUP_DISSOLVED'

// 开放平台相关类型
export interface OAuthClient {
  id: number
  clientId: string
  name: string
  description: string
  logo: string
  homepageUrl: string
  callbackUrls: string[]
  ownerId: number
  status: OAuthClientStatus
  scopes: string[]
  createdAt: string
  updatedAt: string
}

export enum OAuthClientStatus {
  PENDING = 'PENDING',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  DISABLED = 'DISABLED'
}

export interface ApiCallLog {
  id: number
  clientId: string
  userId: number
  apiPath: string
  method: string
  responseCode: number
  responseTime: number
  ipAddress: string
  createdAt: string
}
