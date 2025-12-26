import { get, post, del, uploadFile } from './index'
import type { FileInfo, PageResult } from '../types'

export interface UploadChunkParams {
  fileId: number
  chunkIndex: number
  data: ArrayBuffer
}

export interface InitUploadRequest {
  filename: string
  fileSize: number
  md5?: string
  totalChunks?: number
}

export interface InitUploadResult {
  fileId: number
  uploadedChunks: number[]
}

export const fileApi = {
  // 初始化分片上传
  initUpload: (request: InitUploadRequest) =>
    post<InitUploadResult>('/files/init', request),

  // 上传文件分片
  uploadChunk: (params: UploadChunkParams) =>
    post<void>(`/files/${params.fileId}/chunks/${params.chunkIndex}`, params.data),

  // 合并分片
  mergeChunks: (fileId: number) =>
    post<FileInfo>(`/files/${fileId}/merge`),

  // 简单上传（小文件）
  upload: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return uploadFile<FileInfo>('/files/upload', formData)
  },

  // 获取文件信息
  getFile: (id: number) => get<FileInfo>(`/files/${id}`),

  // 获取文件下载链接
  getDownloadUrl: (id: number) => get<string>(`/files/${id}/download`),

  // 删除文件
  deleteFile: (id: number) => del<void>(`/files/${id}`),

  // 获取文件预览链接
  getPreviewUrl: (id: number) => get<string>(`/files/${id}/preview`),

  // 检查文件是否已存在（秒传）
  checkFile: (md5: string) => get<FileInfo | null>('/files/check', { md5 })
}
