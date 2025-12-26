import { appDataDir, join } from '@tauri-apps/api/path'
import { exists, mkdir, writeFile } from '@tauri-apps/plugin-fs'

// 下载设置的 key
const DOWNLOAD_PATH_KEY = 'download_path'

// 获取默认下载目录
export const getDefaultDownloadPath = async (): Promise<string> => {
  const appDir = await appDataDir()
  return await join(appDir, 'downloads')
}

// 获取当前下载目录
export const getDownloadPath = async (): Promise<string> => {
  const saved = localStorage.getItem(DOWNLOAD_PATH_KEY)
  if (saved) {
    return saved
  }
  return await getDefaultDownloadPath()
}

// 设置下载目录
export const setDownloadPath = (path: string) => {
  localStorage.setItem(DOWNLOAD_PATH_KEY, path)
}

// 确保下载目录存在
export const ensureDownloadDir = async (): Promise<string> => {
  const downloadPath = await getDownloadPath()
  const dirExists = await exists(downloadPath)
  if (!dirExists) {
    await mkdir(downloadPath, { recursive: true })
  }
  return downloadPath
}

// 生成唯一文件名（避免覆盖）
const getUniqueFilename = async (dir: string, filename: string): Promise<string> => {
  const filePath = await join(dir, filename)
  const fileExists = await exists(filePath)

  if (!fileExists) {
    return filename
  }

  // 文件已存在，添加序号
  const ext = filename.includes('.') ? '.' + filename.split('.').pop() : ''
  const baseName = ext ? filename.slice(0, -ext.length) : filename

  let counter = 1
  while (true) {
    const newName = `${baseName} (${counter})${ext}`
    const newPath = await join(dir, newName)
    if (!(await exists(newPath))) {
      return newName
    }
    counter++
    if (counter > 100) break // 防止无限循环
  }

  // 使用时间戳
  return `${baseName}_${Date.now()}${ext}`
}

export interface DownloadProgress {
  loaded: number
  total: number
  percent: number
}

export interface DownloadResult {
  success: boolean
  filePath?: string
  error?: string
}

// 下载文件到本地
export const downloadToLocal = async (
  url: string,
  filename: string,
  onProgress?: (progress: DownloadProgress) => void
): Promise<DownloadResult> => {
  try {
    // 确保目录存在
    const downloadDir = await ensureDownloadDir()

    // 获取唯一文件名
    const uniqueFilename = await getUniqueFilename(downloadDir, filename)
    const filePath = await join(downloadDir, uniqueFilename)

    // 开始下载
    const response = await fetch(url)

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const contentLength = response.headers.get('content-length')
    const total = contentLength ? parseInt(contentLength, 10) : 0

    if (!response.body) {
      throw new Error('无法获取响应体')
    }

    const reader = response.body.getReader()
    const chunks: Uint8Array[] = []
    let loaded = 0

    while (true) {
      const { done, value } = await reader.read()

      if (done) break

      chunks.push(value)
      loaded += value.length

      if (onProgress) {
        const percent = total > 0 ? Math.round((loaded / total) * 100) : 0
        onProgress({ loaded, total, percent })
      }
    }

    // 合并数据
    const totalLength = chunks.reduce((acc, chunk) => acc + chunk.length, 0)
    const data = new Uint8Array(totalLength)
    let offset = 0
    for (const chunk of chunks) {
      data.set(chunk, offset)
      offset += chunk.length
    }

    // 写入文件
    await writeFile(filePath, data)

    // 完成
    if (onProgress) {
      onProgress({ loaded: totalLength, total: totalLength, percent: 100 })
    }

    return { success: true, filePath }
  } catch (error) {
    console.error('下载失败:', error)
    return {
      success: false,
      error: error instanceof Error ? error.message : '下载失败'
    }
  }
}

// 打开下载目录
export const openDownloadDir = async () => {
  try {
    const { invoke } = await import('@tauri-apps/api/core')
    const downloadPath = await ensureDownloadDir()
    await invoke('open_path', { path: downloadPath })
  } catch (error) {
    console.error('打开目录失败:', error)
  }
}

// 在文件管理器中显示文件
export const showInFolder = async (filePath: string) => {
  try {
    const { invoke } = await import('@tauri-apps/api/core')
    await invoke('show_in_folder', { path: filePath })
  } catch (error) {
    console.error('显示文件失败:', error)
  }
}
