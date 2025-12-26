import { get, post, put, del, uploadFile } from './index'
import type { Group, GroupMember, GroupFile, PageResult } from '../types'

export interface CreateGroupParams {
  name: string
  avatar?: string
  description?: string
  memberIds: number[]
}

export interface UpdateGroupParams {
  name?: string
  avatar?: string
  description?: string
}

export interface GroupAnnouncement {
  id: number
  groupId: number
  content: string
  publisherId: number
  isPinned: boolean
  createdAt: string
}

export const groupApi = {
  // 创建群组
  createGroup: (params: CreateGroupParams) => post<Group>('/groups', params),

  // 获取群组详情
  getGroup: (id: number) => get<Group>(`/groups/${id}`),

  // 更新群组信息
  updateGroup: (id: number, params: UpdateGroupParams) => put<Group>(`/groups/${id}`, params),

  // 解散群组
  dissolveGroup: (id: number) => del<void>(`/groups/${id}`),

  // 退出群组
  leaveGroup: (id: number) => post<void>(`/groups/${id}/leave`),

  // 获取群成员列表
  getMembers: (id: number, page = 1, pageSize = 50) =>
    get<PageResult<GroupMember>>(`/groups/${id}/members`, { page, pageSize }),

  // 添加群成员
  addMembers: (id: number, userIds: number[]) =>
    post<void>(`/groups/${id}/members`, { userIds }),

  // 移除群成员
  removeMember: (id: number, userId: number) =>
    del<void>(`/groups/${id}/members/${userId}`),

  // 设置管理员
  setAdmin: (id: number, userId: number) =>
    put<void>(`/groups/${id}/members/${userId}/admin`),

  // 取消管理员
  removeAdmin: (id: number, userId: number) =>
    del<void>(`/groups/${id}/members/${userId}/admin`),

  // 转让群主
  transferOwner: (id: number, userId: number) =>
    put<void>(`/groups/${id}/transfer`, { userId }),

  // 修改群内昵称
  updateNickname: (id: number, nickname: string) =>
    put<void>(`/groups/${id}/nickname`, { nickname }),

  // 获取群公告列表
  getAnnouncements: (id: number) => get<GroupAnnouncement[]>(`/groups/${id}/announcements`),

  // 发布群公告
  createAnnouncement: (id: number, content: string) =>
    post<GroupAnnouncement>(`/groups/${id}/announcements`, { content }),

  // 删除群公告
  deleteAnnouncement: (id: number, announcementId: number) =>
    del<void>(`/groups/${id}/announcements/${announcementId}`),

  // 置顶群公告
  pinAnnouncement: (id: number, announcementId: number) =>
    put<void>(`/groups/${id}/announcements/${announcementId}/pin`),

  // 搜索群组
  searchGroups: (keyword: string, page = 1, pageSize = 20) =>
    get<PageResult<Group>>('/groups/search', { keyword, page, pageSize }),

  // 获取我加入的群组
  getMyGroups: () => get<Group[]>('/groups'),

  // ==================== 群组共享文件 ====================

  // 获取群组文件列表（通过会话ID）
  getFilesByConversationId: (conversationId: number | string) =>
    get<GroupFile[]>(`/groups/conversation/${conversationId}/files`),

  // 上传文件到群组（通过会话ID）
  uploadFileByConversationId: (conversationId: number | string, file: File, description?: string) => {
    const formData = new FormData()
    formData.append('file', file)
    if (description) {
      formData.append('description', description)
    }
    return uploadFile<GroupFile>(`/groups/conversation/${conversationId}/files`, formData)
  },

  // 获取文件下载URL（通过会话ID）
  getFileDownloadUrl: (conversationId: number | string, fileId: number | string) =>
    get<string>(`/groups/conversation/${conversationId}/files/${fileId}/download`),

  // 删除群文件（通过会话ID）
  deleteFile: (conversationId: number | string, fileId: number | string) =>
    del<void>(`/groups/conversation/${conversationId}/files/${fileId}`)
}
