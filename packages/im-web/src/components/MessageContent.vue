<template>
  <div class="message-content">
    <!-- 文本消息 -->
    <template v-if="message.type === 'TEXT'">
      <p class="whitespace-pre-wrap break-words leading-relaxed">{{ message.content }}</p>
    </template>

    <!-- 图片消息 -->
    <template v-else-if="message.type === 'IMAGE'">
      <div class="relative group">
        <img
          :src="message.content"
          class="max-w-[280px] max-h-[200px] rounded-lg object-cover cursor-pointer transition-transform hover:scale-[1.02]"
          loading="lazy"
          @click="previewImage(message.content)"
        />
        <!-- 图片操作按钮 -->
        <div class="absolute inset-0 bg-black/30 rounded-lg opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-2">
          <button
            class="p-2 bg-white/20 backdrop-blur-sm rounded-full hover:bg-white/30 transition-colors"
            @click="previewImage(message.content)"
            title="预览"
          >
            <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0zM10 7v3m0 0v3m0-3h3m-3 0H7" />
            </svg>
          </button>
          <button
            class="p-2 bg-white/20 backdrop-blur-sm rounded-full hover:bg-white/30 transition-colors"
            @click="downloadImage(message.content)"
            title="下载"
          >
            <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
            </svg>
          </button>
        </div>
      </div>
    </template>

    <!-- 文件消息 -->
    <template v-else-if="message.type === 'FILE'">
      <div class="flex items-center p-3 bg-panel dark:bg-sidebar rounded-xl min-w-[200px] max-w-[280px]">
        <!-- 文件图标 -->
        <div class="w-10 h-10 rounded-lg flex items-center justify-center shrink-0" :class="getFileIconClass(fileInfo.name)">
          <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
          </svg>
        </div>
        <div class="ml-3 flex-1 min-w-0">
          <p class="font-medium text-text-primary dark:text-text-primary-dark truncate text-sm">
            {{ fileInfo.name }}
          </p>
          <p class="text-xs text-text-muted mt-0.5">{{ formatFileSize(fileInfo.size) }}</p>
        </div>
        <button
          class="ml-2 p-2 text-primary-500 hover:bg-primary-50 dark:hover:bg-primary-900/30 rounded-lg transition-colors shrink-0"
          @click="downloadFile"
          title="下载"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
          </svg>
        </button>
      </div>
    </template>

    <!-- 代码消息 -->
    <template v-else-if="message.type === 'CODE'">
      <div class="bg-sidebar-dark rounded-xl overflow-hidden min-w-[280px] max-w-[400px]">
        <div class="flex items-center justify-between px-4 py-2 bg-sidebar border-b border-border-dark">
          <div class="flex items-center gap-2">
            <div class="flex gap-1.5">
              <span class="w-3 h-3 rounded-full bg-danger/80"></span>
              <span class="w-3 h-3 rounded-full bg-warning/80"></span>
              <span class="w-3 h-3 rounded-full bg-success/80"></span>
            </div>
            <span class="text-xs text-text-secondary-dark ml-2">{{ codeInfo.language }}</span>
          </div>
          <button
            class="text-xs text-text-secondary-dark hover:text-text-primary-dark flex items-center gap-1 transition-colors"
            @click="copyCode"
          >
            <svg v-if="copied" class="w-4 h-4 text-success" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
            </svg>
            <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" />
            </svg>
            {{ copied ? '已复制' : '复制' }}
          </button>
        </div>
        <pre class="p-4 text-sm text-gray-100 overflow-x-auto"><code class="font-mono">{{ codeInfo.code }}</code></pre>
      </div>
    </template>

    <!-- 撤回消息 -->
    <template v-else-if="message.type === 'REVOKED'">
      <p class="text-text-muted italic text-sm">消息已撤回</p>
    </template>

    <!-- 系统消息 -->
    <template v-else-if="message.type === 'SYSTEM'">
      <div class="flex justify-center">
        <span class="text-xs text-text-muted bg-panel dark:bg-sidebar px-3 py-1 rounded-full">
          {{ message.content }}
        </span>
      </div>
    </template>

    <!-- 语音消息 -->
    <template v-else-if="message.type === 'AUDIO'">
      <div class="flex items-center gap-2 min-w-[120px]">
        <button
          class="p-2 rounded-full bg-white/20 hover:bg-white/30 transition-colors"
          @click="playAudio"
        >
          <svg v-if="isPlaying" class="w-5 h-5" fill="currentColor" viewBox="0 0 24 24">
            <path d="M6 19h4V5H6v14zm8-14v14h4V5h-4z" />
          </svg>
          <svg v-else class="w-5 h-5" fill="currentColor" viewBox="0 0 24 24">
            <path d="M8 5v14l11-7z" />
          </svg>
        </button>
        <div class="flex-1 h-1 bg-white/30 rounded-full overflow-hidden">
          <div class="h-full bg-white rounded-full" :style="{ width: `${audioProgress}%` }"></div>
        </div>
        <span class="text-xs opacity-80">{{ audioInfo.duration }}''</span>
      </div>
    </template>

    <!-- 位置消息 -->
    <template v-else-if="message.type === 'LOCATION'">
      <div class="rounded-xl overflow-hidden min-w-[200px]">
        <div class="h-[120px] bg-panel dark:bg-sidebar flex items-center justify-center">
          <svg class="w-12 h-12 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
          </svg>
        </div>
        <div class="p-2 bg-panel dark:bg-sidebar">
          <p class="text-sm text-text-primary dark:text-text-primary-dark truncate">{{ locationInfo.address }}</p>
        </div>
      </div>
    </template>

    <!-- 未知消息类型 -->
    <template v-else>
      <p class="text-text-muted text-sm">[不支持的消息类型]</p>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import type { Message } from '@im/shared/types'

const props = defineProps<{
  message: Message
}>()

const copied = ref(false)
const isPlaying = ref(false)
const audioProgress = ref(0)

// 解析文件信息
const fileInfo = computed(() => {
  try {
    return JSON.parse(props.message.content)
  } catch {
    return { name: '未知文件', size: 0, url: '' }
  }
})

// 解析代码信息
const codeInfo = computed(() => {
  try {
    return JSON.parse(props.message.content)
  } catch {
    return { language: 'text', code: props.message.content }
  }
})

// 解析语音信息
const audioInfo = computed(() => {
  try {
    return JSON.parse(props.message.content)
  } catch {
    return { url: '', duration: 0 }
  }
})

// 解析位置信息
const locationInfo = computed(() => {
  try {
    return JSON.parse(props.message.content)
  } catch {
    return { address: '未知位置', lat: 0, lng: 0 }
  }
})

// 获取文件图标样式
const getFileIconClass = (filename: string) => {
  const ext = filename.split('.').pop()?.toLowerCase() || ''
  const iconMap: Record<string, string> = {
    pdf: 'bg-red-500',
    doc: 'bg-blue-500',
    docx: 'bg-blue-500',
    xls: 'bg-green-500',
    xlsx: 'bg-green-500',
    ppt: 'bg-orange-500',
    pptx: 'bg-orange-500',
    zip: 'bg-yellow-500',
    rar: 'bg-yellow-500',
    '7z': 'bg-yellow-500',
    txt: 'bg-gray-500',
    md: 'bg-gray-500',
  }
  return iconMap[ext] || 'bg-primary-500'
}

// 格式化文件大小
const formatFileSize = (bytes: number) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 预览图片
const previewImage = (url: string) => {
  window.open(url, '_blank')
}

// 下载图片
const downloadImage = (url: string) => {
  const link = document.createElement('a')
  link.href = url
  link.download = 'image'
  link.click()
}

// 下载文件
const downloadFile = () => {
  if (fileInfo.value.url) {
    const link = document.createElement('a')
    link.href = fileInfo.value.url
    link.download = fileInfo.value.name
    link.click()
  }
}

// 复制代码
const copyCode = async () => {
  try {
    await navigator.clipboard.writeText(codeInfo.value.code)
    copied.value = true
    setTimeout(() => {
      copied.value = false
    }, 2000)
  } catch {
    console.error('Failed to copy code')
  }
}

// 播放语音
const playAudio = () => {
  isPlaying.value = !isPlaying.value
  // TODO: 实现语音播放逻辑
}
</script>

<style scoped>
.message-content {
  @apply text-sm;
}

pre {
  margin: 0;
}

code {
  font-family: 'Fira Code', 'Monaco', 'Menlo', 'Consolas', monospace;
}
</style>
