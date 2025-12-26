// 日期时间格式化
export const formatDate = (date: string | Date, format = 'YYYY-MM-DD HH:mm:ss'): string => {
  const d = typeof date === 'string' ? new Date(date) : date

  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', String(year))
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

// 相对时间格式化
export const formatRelativeTime = (date: string | Date): string => {
  const d = typeof date === 'string' ? new Date(date) : date
  const now = new Date()
  const diff = now.getTime() - d.getTime()

  const seconds = Math.floor(diff / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)

  if (seconds < 60) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`

  return formatDate(d, 'MM-DD HH:mm')
}

// 消息时间格式化
export const formatMessageTime = (date: string | Date): string => {
  const d = typeof date === 'string' ? new Date(date) : date
  const now = new Date()

  const isToday = d.toDateString() === now.toDateString()
  const isYesterday = new Date(now.getTime() - 86400000).toDateString() === d.toDateString()
  const isThisYear = d.getFullYear() === now.getFullYear()

  if (isToday) return formatDate(d, 'HH:mm')
  if (isYesterday) return `昨天 ${formatDate(d, 'HH:mm')}`
  if (isThisYear) return formatDate(d, 'MM-DD HH:mm')

  return formatDate(d, 'YYYY-MM-DD HH:mm')
}

// 文件大小格式化
export const formatFileSize = (bytes: number): string => {
  if (bytes === 0) return '0 B'

  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))

  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 计算文件 MD5
export const calculateMD5 = async (file: File): Promise<string> => {
  const buffer = await file.arrayBuffer()
  const hashBuffer = await crypto.subtle.digest('SHA-256', buffer)
  const hashArray = Array.from(new Uint8Array(hashBuffer))
  return hashArray.map(b => b.toString(16).padStart(2, '0')).join('')
}

// 获取文件类型图标
export const getFileIcon = (filename: string): string => {
  const ext = filename.split('.').pop()?.toLowerCase() || ''

  const iconMap: Record<string, string> = {
    // 图片
    jpg: 'image', jpeg: 'image', png: 'image', gif: 'image', webp: 'image', svg: 'image',
    // 文档
    doc: 'word', docx: 'word',
    xls: 'excel', xlsx: 'excel',
    ppt: 'ppt', pptx: 'ppt',
    pdf: 'pdf',
    txt: 'text', md: 'text',
    // 代码
    js: 'code', ts: 'code', jsx: 'code', tsx: 'code',
    vue: 'code', html: 'code', css: 'code', scss: 'code',
    java: 'code', py: 'code', go: 'code', rs: 'code',
    // 压缩包
    zip: 'zip', rar: 'zip', '7z': 'zip', tar: 'zip', gz: 'zip',
    // 视频
    mp4: 'video', avi: 'video', mov: 'video', mkv: 'video',
    // 音频
    mp3: 'audio', wav: 'audio', flac: 'audio', aac: 'audio'
  }

  return iconMap[ext] || 'file'
}

// 判断是否为图片
export const isImage = (filename: string): boolean => {
  const ext = filename.split('.').pop()?.toLowerCase() || ''
  return ['jpg', 'jpeg', 'png', 'gif', 'webp', 'svg', 'bmp'].includes(ext)
}

// 判断是否为视频
export const isVideo = (filename: string): boolean => {
  const ext = filename.split('.').pop()?.toLowerCase() || ''
  return ['mp4', 'avi', 'mov', 'mkv', 'webm', 'flv'].includes(ext)
}

// 防抖函数
export const debounce = <T extends (...args: any[]) => any>(
  fn: T,
  delay: number
): ((...args: Parameters<T>) => void) => {
  let timer: number | null = null
  return (...args: Parameters<T>) => {
    if (timer) clearTimeout(timer)
    timer = window.setTimeout(() => fn(...args), delay)
  }
}

// 节流函数
export const throttle = <T extends (...args: any[]) => any>(
  fn: T,
  delay: number
): ((...args: Parameters<T>) => void) => {
  let last = 0
  return (...args: Parameters<T>) => {
    const now = Date.now()
    if (now - last >= delay) {
      last = now
      fn(...args)
    }
  }
}

// 复制到剪贴板
export const copyToClipboard = async (text: string): Promise<boolean> => {
  try {
    await navigator.clipboard.writeText(text)
    return true
  } catch {
    // 降级方案
    const textarea = document.createElement('textarea')
    textarea.value = text
    textarea.style.position = 'fixed'
    textarea.style.opacity = '0'
    document.body.appendChild(textarea)
    textarea.select()
    const success = document.execCommand('copy')
    document.body.removeChild(textarea)
    return success
  }
}

// 生成唯一 ID
export const generateId = (): string => {
  return Date.now().toString(36) + Math.random().toString(36).substr(2, 9)
}

// 解析 @ 用户
export const parseAtUsers = (content: string): { text: string; userIds: number[] } => {
  const regex = /@\[(\d+)\]/g
  const userIds: number[] = []
  const text = content.replace(regex, (_, userId) => {
    userIds.push(parseInt(userId))
    return ''
  })
  return { text: text.trim(), userIds }
}

// 高亮搜索关键词
export const highlightKeyword = (text: string, keyword: string): string => {
  if (!keyword) return text
  const regex = new RegExp(`(${keyword})`, 'gi')
  return text.replace(regex, '<mark>$1</mark>')
}

// 获取代码语言显示名称
export const getLanguageName = (lang: string): string => {
  const names: Record<string, string> = {
    javascript: 'JavaScript',
    typescript: 'TypeScript',
    python: 'Python',
    java: 'Java',
    go: 'Go',
    rust: 'Rust',
    cpp: 'C++',
    c: 'C',
    csharp: 'C#',
    php: 'PHP',
    ruby: 'Ruby',
    swift: 'Swift',
    kotlin: 'Kotlin',
    sql: 'SQL',
    html: 'HTML',
    css: 'CSS',
    scss: 'SCSS',
    json: 'JSON',
    yaml: 'YAML',
    xml: 'XML',
    markdown: 'Markdown',
    bash: 'Bash',
    shell: 'Shell'
  }
  return names[lang.toLowerCase()] || lang
}

// ==================== 代码高亮工具 ====================

import hljs from 'highlight.js/lib/core'

// 按需注册常用语言（减少打包体积）
import javascript from 'highlight.js/lib/languages/javascript'
import typescript from 'highlight.js/lib/languages/typescript'
import python from 'highlight.js/lib/languages/python'
import java from 'highlight.js/lib/languages/java'
import go from 'highlight.js/lib/languages/go'
import rust from 'highlight.js/lib/languages/rust'
import cpp from 'highlight.js/lib/languages/cpp'
import c from 'highlight.js/lib/languages/c'
import csharp from 'highlight.js/lib/languages/csharp'
import php from 'highlight.js/lib/languages/php'
import ruby from 'highlight.js/lib/languages/ruby'
import swift from 'highlight.js/lib/languages/swift'
import kotlin from 'highlight.js/lib/languages/kotlin'
import sql from 'highlight.js/lib/languages/sql'
import bash from 'highlight.js/lib/languages/bash'
import shell from 'highlight.js/lib/languages/shell'
import powershell from 'highlight.js/lib/languages/powershell'
import html from 'highlight.js/lib/languages/xml'
import css from 'highlight.js/lib/languages/css'
import scss from 'highlight.js/lib/languages/scss'
import json from 'highlight.js/lib/languages/json'
import yaml from 'highlight.js/lib/languages/yaml'
import xml from 'highlight.js/lib/languages/xml'
import markdown from 'highlight.js/lib/languages/markdown'
import dockerfile from 'highlight.js/lib/languages/dockerfile'
import nginx from 'highlight.js/lib/languages/nginx'
import graphql from 'highlight.js/lib/languages/graphql'

// 注册语言
hljs.registerLanguage('javascript', javascript)
hljs.registerLanguage('js', javascript)
hljs.registerLanguage('typescript', typescript)
hljs.registerLanguage('ts', typescript)
hljs.registerLanguage('python', python)
hljs.registerLanguage('py', python)
hljs.registerLanguage('java', java)
hljs.registerLanguage('go', go)
hljs.registerLanguage('rust', rust)
hljs.registerLanguage('cpp', cpp)
hljs.registerLanguage('c', c)
hljs.registerLanguage('csharp', csharp)
hljs.registerLanguage('cs', csharp)
hljs.registerLanguage('php', php)
hljs.registerLanguage('ruby', ruby)
hljs.registerLanguage('rb', ruby)
hljs.registerLanguage('swift', swift)
hljs.registerLanguage('kotlin', kotlin)
hljs.registerLanguage('kt', kotlin)
hljs.registerLanguage('sql', sql)
hljs.registerLanguage('bash', bash)
hljs.registerLanguage('shell', shell)
hljs.registerLanguage('sh', shell)
hljs.registerLanguage('powershell', powershell)
hljs.registerLanguage('ps1', powershell)
hljs.registerLanguage('html', html)
hljs.registerLanguage('css', css)
hljs.registerLanguage('scss', scss)
hljs.registerLanguage('json', json)
hljs.registerLanguage('yaml', yaml)
hljs.registerLanguage('yml', yaml)
hljs.registerLanguage('xml', xml)
hljs.registerLanguage('markdown', markdown)
hljs.registerLanguage('md', markdown)
hljs.registerLanguage('dockerfile', dockerfile)
hljs.registerLanguage('nginx', nginx)
hljs.registerLanguage('graphql', graphql)

/**
 * 代码高亮结果
 */
export interface HighlightResult {
  /** 高亮后的 HTML */
  html: string
  /** 检测到的语言 */
  language: string
  /** 语言显示名称 */
  languageName: string
  /** 是否自动检测 */
  autoDetected: boolean
}

/**
 * 高亮代码（支持自动识别语言）
 * @param code 代码内容
 * @param language 指定语言（可选，不指定则自动检测）
 * @returns 高亮结果
 */
export const highlightCode = (code: string, language?: string): HighlightResult => {
  try {
    if (language && language !== 'auto') {
      // 指定语言
      const lang = language.toLowerCase()
      const result = hljs.highlight(code, { language: lang, ignoreIllegals: true })
      return {
        html: result.value,
        language: lang,
        languageName: getLanguageName(lang),
        autoDetected: false
      }
    } else {
      // 自动检测语言
      const result = hljs.highlightAuto(code)
      const detectedLang = result.language || 'plaintext'
      return {
        html: result.value,
        language: detectedLang,
        languageName: getLanguageName(detectedLang),
        autoDetected: true
      }
    }
  } catch (error) {
    // 高亮失败，返回转义后的原始代码
    console.warn('Code highlight failed:', error)
    const escaped = code
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
    return {
      html: escaped,
      language: 'plaintext',
      languageName: 'Plain Text',
      autoDetected: true
    }
  }
}

/**
 * 检测代码语言
 * @param code 代码内容
 * @returns 检测到的语言
 */
export const detectLanguage = (code: string): string => {
  try {
    const result = hljs.highlightAuto(code)
    return result.language || 'plaintext'
  } catch {
    return 'plaintext'
  }
}

/**
 * 获取所有支持的语言列表
 */
export const getSupportedLanguages = (): string[] => {
  return hljs.listLanguages()
}

/**
 * 消息通知声音播放器
 * 使用 Web Audio API 生成简单的提示音
 */
let audioContext: AudioContext | null = null

const getAudioContext = (): AudioContext => {
  if (!audioContext) {
    audioContext = new (window.AudioContext || (window as any).webkitAudioContext)()
  }
  return audioContext
}

/**
 * 播放消息通知声音
 * 生成一个简短的"叮"声
 */
export const playNotificationSound = (): void => {
  try {
    const ctx = getAudioContext()

    // 如果 AudioContext 被暂停，尝试恢复
    if (ctx.state === 'suspended') {
      ctx.resume()
    }

    const now = ctx.currentTime

    // 创建振荡器（产生声音）
    const oscillator = ctx.createOscillator()
    oscillator.type = 'sine'  // 正弦波，声音柔和
    oscillator.frequency.setValueAtTime(880, now)  // A5 音符
    oscillator.frequency.exponentialRampToValueAtTime(440, now + 0.1)  // 降到 A4

    // 创建增益节点（控制音量）
    const gainNode = ctx.createGain()
    gainNode.gain.setValueAtTime(0.3, now)  // 初始音量
    gainNode.gain.exponentialRampToValueAtTime(0.01, now + 0.3)  // 淡出

    // 连接节点
    oscillator.connect(gainNode)
    gainNode.connect(ctx.destination)

    // 播放声音
    oscillator.start(now)
    oscillator.stop(now + 0.3)

    // 清理
    oscillator.onended = () => {
      oscillator.disconnect()
      gainNode.disconnect()
    }
  } catch (error) {
    console.warn('Failed to play notification sound:', error)
  }
}
