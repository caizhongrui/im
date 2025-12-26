<template>
  <div class="message-content">
    <!-- 回复引用 -->
    <div
      v-if="message.replyTo"
      class="mb-2 px-3 py-2 bg-gradient-to-r from-primary-100/80 to-primary-50/50 dark:from-primary-900/40 dark:to-primary-800/20 rounded-lg border-l-3 border-primary-500 shadow-sm"
    >
      <div class="flex items-center gap-1.5 mb-1">
        <svg class="w-3 h-3 text-primary-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 10h10a8 8 0 018 8v2M3 10l6 6m-6-6l6-6" />
        </svg>
        <span class="text-xs text-primary-600 dark:text-primary-400 font-semibold">{{ message.replyTo.senderName }}</span>
      </div>
      <div class="text-xs text-text-primary dark:text-text-primary-dark/80 line-clamp-2">
        {{ formatReplyContent(message.replyTo) }}
      </div>
    </div>

    <!-- 文本消息 -->
    <template v-if="message.type === 'TEXT'">
      <p class="whitespace-pre-wrap break-words leading-relaxed selectable" v-html="highlightMentions(message.content)"></p>
    </template>

    <!-- 图片消息 -->
    <template v-else-if="message.type === 'IMAGE'">
      <div class="relative group">
        <img
          :src="message.content"
          class="max-w-[280px] max-h-[200px] rounded-lg object-cover cursor-pointer transition-transform hover:scale-[1.02]"
          loading="lazy"
          @click="openImagePreview"
        />
        <!-- 图片操作按钮 -->
        <div class="absolute inset-0 bg-black/30 rounded-lg opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-2">
          <button
            class="p-2 bg-white/20 backdrop-blur-sm rounded-full hover:bg-white/30 transition-colors"
            @click.stop="openImagePreview"
            title="预览"
          >
            <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0zM10 7v3m0 0v3m0-3h3m-3 0H7" />
            </svg>
          </button>
          <button
            class="p-2 backdrop-blur-sm rounded-full transition-colors"
            :class="imageDownloaded ? 'bg-green-500/50 hover:bg-green-500/70' : 'bg-white/20 hover:bg-white/30'"
            :disabled="imageDownloading"
            @click.stop="downloadImage(message.content)"
            :title="imageDownloaded ? '打开文件位置' : '下载'"
          >
            <!-- 下载中 -->
            <svg v-if="imageDownloading" class="w-5 h-5 text-white animate-spin" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" fill="none" />
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
            </svg>
            <!-- 已下载 - 显示文件夹图标 -->
            <svg v-else-if="imageDownloaded" class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 19a2 2 0 01-2-2V7a2 2 0 012-2h4l2 2h4a2 2 0 012 2v1M5 19h14a2 2 0 002-2v-5a2 2 0 00-2-2H9a2 2 0 00-2 2v5a2 2 0 01-2 2z" />
            </svg>
            <!-- 未下载 -->
            <svg v-else class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
            </svg>
          </button>
        </div>
        <!-- 已下载标识 -->
        <div v-if="imageDownloaded" class="absolute top-2 right-2 bg-green-500 rounded-full p-1">
          <svg class="w-3 h-3 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M5 13l4 4L19 7" />
          </svg>
        </div>
      </div>

      <!-- 图片预览弹窗 -->
      <ImagePreview
        v-model:visible="showImagePreview"
        :src="message.content"
      />
    </template>

    <!-- 文件消息 -->
    <template v-else-if="message.type === 'FILE'">
      <div class="relative p-3 bg-panel dark:bg-sidebar rounded-xl min-w-[200px] max-w-[280px]">
        <div class="flex items-center">
          <!-- 文件图标 -->
          <div class="w-10 h-10 rounded-lg flex items-center justify-center shrink-0 relative" :class="fileDownloaded ? 'bg-success' : getFileIconClass(fileInfo.name)">
            <!-- 已下载 - 显示勾选图标 -->
            <svg v-if="fileDownloaded && !fileDownloading" class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
            </svg>
            <!-- 未下载 - 显示文件图标 -->
            <svg v-else-if="!fileDownloading" class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
            <!-- 下载中 - 显示进度环 -->
            <svg v-else class="w-6 h-6 text-white" viewBox="0 0 36 36">
              <circle
                class="opacity-30"
                cx="18" cy="18" r="14"
                stroke="currentColor" stroke-width="3" fill="none"
              />
              <circle
                cx="18" cy="18" r="14"
                stroke="currentColor" stroke-width="3" fill="none"
                stroke-linecap="round"
                :stroke-dasharray="`${fileDownloadProgress * 0.88} 88`"
                transform="rotate(-90 18 18)"
              />
            </svg>
          </div>
          <div class="ml-3 flex-1 min-w-0">
            <p class="font-medium text-text-primary dark:text-text-primary-dark truncate text-sm selectable">
              {{ fileInfo.name }}
            </p>
            <p v-if="fileDownloaded && !fileDownloading" class="text-xs text-success mt-0.5">已下载</p>
            <p v-else-if="!fileDownloading" class="text-xs text-text-muted mt-0.5">{{ formatFileSize(fileInfo.size) }}</p>
            <p v-else class="text-xs text-primary-500 mt-0.5">下载中 {{ fileDownloadProgress }}%</p>
          </div>
          <button
            class="ml-2 p-2 rounded-lg transition-colors shrink-0"
            :class="fileDownloaded ? 'text-success hover:bg-success/10' : 'text-primary-500 hover:bg-primary-50 dark:hover:bg-primary-900/30'"
            :disabled="fileDownloading"
            @click="downloadFile"
            :title="fileDownloaded ? '打开文件位置' : '下载'"
          >
            <!-- 已下载 - 显示文件夹图标 -->
            <svg v-if="fileDownloaded && !fileDownloading" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 19a2 2 0 01-2-2V7a2 2 0 012-2h4l2 2h4a2 2 0 012 2v1M5 19h14a2 2 0 002-2v-5a2 2 0 00-2-2H9a2 2 0 00-2 2v5a2 2 0 01-2 2z" />
            </svg>
            <!-- 未下载 - 显示下载图标 -->
            <svg v-else-if="!fileDownloading" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
            </svg>
            <!-- 下载中 - 显示加载动画 -->
            <svg v-else class="w-5 h-5 animate-pulse" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
            </svg>
          </button>
        </div>
        <!-- 下载进度条 -->
        <div v-if="fileDownloading" class="mt-2 h-1 bg-gray-200 dark:bg-gray-700 rounded-full overflow-hidden">
          <div
            class="h-full bg-primary-500 rounded-full transition-all duration-300"
            :style="{ width: `${fileDownloadProgress}%` }"
          ></div>
        </div>
      </div>
    </template>

    <!-- 代码消息 -->
    <template v-else-if="message.type === 'CODE'">
      <div class="code-block rounded-xl overflow-hidden min-w-[280px] max-w-[500px]">
        <div class="flex items-center justify-between px-4 py-2 bg-[#1e1e1e] border-b border-[#333]">
          <div class="flex items-center gap-2">
            <div class="flex gap-1.5">
              <span class="w-3 h-3 rounded-full bg-[#ff5f56]"></span>
              <span class="w-3 h-3 rounded-full bg-[#ffbd2e]"></span>
              <span class="w-3 h-3 rounded-full bg-[#27ca40]"></span>
            </div>
            <span class="text-xs text-gray-400 ml-2">
              {{ codeInfo.languageName }}
              <span v-if="codeInfo.autoDetected" class="text-gray-500">(自动识别)</span>
              <span v-if="codeInfo.lineCount > 0" class="text-gray-500 ml-1">· {{ codeInfo.lineCount }} 行</span>
            </span>
          </div>
          <div class="flex items-center gap-2">
            <button
              class="text-xs text-gray-400 hover:text-gray-200 flex items-center gap-1 transition-colors"
              @click="openCodePreview"
              title="查看完整代码"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 8V4m0 0h4M4 4l5 5m11-1V4m0 0h-4m4 0l-5 5M4 16v4m0 0h4m-4 0l5-5m11 5l-5-5m5 5v-4m0 4h-4" />
              </svg>
            </button>
            <button
              class="text-xs text-gray-400 hover:text-gray-200 flex items-center gap-1 transition-colors"
              @click="copyCode"
            >
              <svg v-if="copied" class="w-4 h-4 text-green-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
              </svg>
              <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" />
              </svg>
              {{ copied ? '已复制' : '复制' }}
            </button>
          </div>
        </div>
        <!-- 代码预览（限制高度） -->
        <div class="relative">
          <pre
            class="p-4 text-sm overflow-x-auto selectable bg-[#1e1e1e] transition-all duration-300"
            :class="codeExpanded ? 'max-h-[600px]' : 'max-h-[200px]'"
            :style="{ overflow: codeExpanded ? 'auto' : 'hidden' }"
          ><code class="hljs font-mono" v-html="codeInfo.highlightedCode"></code></pre>
          <!-- 展开/收起按钮 -->
          <div
            v-if="codeInfo.lineCount > 8"
            class="absolute bottom-0 left-0 right-0 flex justify-center pb-2 pt-8"
            :class="codeExpanded ? '' : 'bg-gradient-to-t from-[#1e1e1e] via-[#1e1e1e]/80 to-transparent'"
          >
            <button
              class="px-3 py-1 text-xs text-gray-300 bg-[#333] hover:bg-[#444] rounded-full transition-colors flex items-center gap-1"
              @click="codeExpanded = !codeExpanded"
            >
              <svg
                class="w-3.5 h-3.5 transition-transform"
                :class="codeExpanded ? 'rotate-180' : ''"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
              </svg>
              {{ codeExpanded ? '收起' : '展开全部' }}
            </button>
          </div>
        </div>
      </div>

      <!-- 代码预览弹窗 -->
      <Teleport to="body">
        <Transition name="fade">
          <div
            v-if="showCodePreview"
            class="fixed inset-0 z-50 flex items-center justify-center bg-black/70"
            @click.self="showCodePreview = false"
          >
            <div class="bg-[#1e1e1e] rounded-xl shadow-2xl w-[900px] max-w-[95vw] max-h-[90vh] flex flex-col overflow-hidden">
              <!-- 弹窗头部 -->
              <div class="flex items-center justify-between px-5 py-3 border-b border-[#333] shrink-0">
                <div class="flex items-center gap-3">
                  <div class="flex gap-1.5">
                    <span class="w-3 h-3 rounded-full bg-[#ff5f56]"></span>
                    <span class="w-3 h-3 rounded-full bg-[#ffbd2e]"></span>
                    <span class="w-3 h-3 rounded-full bg-[#27ca40]"></span>
                  </div>
                  <span class="text-sm text-gray-300">
                    {{ codeInfo.title || codeInfo.languageName }}
                  </span>
                  <span class="text-xs text-gray-500">{{ codeInfo.lineCount }} 行</span>
                </div>
                <div class="flex items-center gap-3">
                  <button
                    class="text-sm text-gray-400 hover:text-gray-200 flex items-center gap-1.5 transition-colors"
                    @click="copyCode"
                  >
                    <svg v-if="copied" class="w-4 h-4 text-green-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
                    </svg>
                    <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" />
                    </svg>
                    {{ copied ? '已复制' : '复制代码' }}
                  </button>
                  <button
                    class="p-1.5 text-gray-400 hover:text-gray-200 rounded-lg hover:bg-[#333] transition-colors"
                    @click="showCodePreview = false"
                  >
                    <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                    </svg>
                  </button>
                </div>
              </div>
              <!-- 代码内容 -->
              <div class="flex-1 overflow-auto bg-[#1e1e1e]">
                <pre class="p-5 text-sm bg-[#1e1e1e] text-gray-100"><code class="hljs font-mono leading-relaxed" v-html="codeInfo.highlightedCode"></code></pre>
              </div>
            </div>
          </div>
        </Transition>
      </Teleport>
    </template>

    <!-- 转发消息（合并转发的聊天记录） -->
    <template v-else-if="message.type === 'FORWARD'">
      <ForwardMessageCard
        :content="message.content"
        @preview-image="handleForwardImagePreview"
      />
      <!-- 转发消息中的图片预览 -->
      <ImagePreview
        v-model:visible="showForwardImagePreview"
        :src="forwardImagePreviewUrl"
      />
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
          <p class="text-sm text-text-primary dark:text-text-primary-dark truncate selectable">{{ locationInfo.address }}</p>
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
import { highlightCode } from '@im/shared/utils'
import ImagePreview from './ImagePreview.vue'
import ForwardMessageCard from './ForwardMessageCard.vue'
import { downloadToLocal, showInFolder } from '@/utils/download'

const props = defineProps<{
  message: Message
}>()

const copied = ref(false)
const isPlaying = ref(false)
const audioProgress = ref(0)
const showImagePreview = ref(false)
const showCodePreview = ref(false)
const codeExpanded = ref(false)
// 文件下载状态
const fileDownloading = ref(false)
const fileDownloadProgress = ref(0)
const fileDownloaded = ref(false)
const downloadedFilePath = ref('')
// 图片下载状态
const imageDownloading = ref(false)
const imageDownloaded = ref(false)
const imageDownloadedPath = ref('')

// 解析文件信息
const fileInfo = computed(() => {
  try {
    return JSON.parse(props.message.content)
  } catch {
    return { name: '未知文件', size: 0, url: '' }
  }
})

// 解析代码信息（支持自动识别语言和语法高亮）
const codeInfo = computed(() => {
  try {
    const parsed = JSON.parse(props.message.content)
    // 使用 highlight.js 进行语法高亮
    // 如果指定了语言就用指定的，否则自动检测
    const highlightResult = highlightCode(parsed.code, parsed.language || 'auto')
    const lineCount = (parsed.code || '').split('\n').length
    return {
      ...parsed,
      language: highlightResult.language,
      languageName: highlightResult.languageName,
      highlightedCode: highlightResult.html,
      autoDetected: highlightResult.autoDetected,
      lineCount
    }
  } catch {
    // 降级处理：直接高亮消息内容
    const highlightResult = highlightCode(props.message.content)
    const lineCount = (props.message.content || '').split('\n').length
    return {
      language: highlightResult.language,
      languageName: highlightResult.languageName,
      code: props.message.content,
      highlightedCode: highlightResult.html,
      autoDetected: true,
      lineCount
    }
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

// 打开图片预览
const openImagePreview = () => {
  showImagePreview.value = true
}

// 打开代码预览弹窗
const openCodePreview = () => {
  showCodePreview.value = true
}

// 下载图片
const downloadImage = async (url: string) => {
  if (imageDownloading.value) return

  // 如果已下载，打开文件所在目录
  if (imageDownloaded.value && imageDownloadedPath.value) {
    await showInFolder(imageDownloadedPath.value)
    return
  }

  imageDownloading.value = true

  try {
    const filename = url.split('/').pop()?.split('?')[0] || 'image.png'
    const result = await downloadToLocal(url, filename)

    if (result.success && result.filePath) {
      imageDownloaded.value = true
      imageDownloadedPath.value = result.filePath
    } else {
      throw new Error(result.error || '下载失败')
    }
  } catch (error) {
    console.error('下载失败:', error)
    window.open(url, '_blank')
  } finally {
    imageDownloading.value = false
  }
}

// 下载文件
const downloadFile = async () => {
  if (!fileInfo.value.url || fileDownloading.value) return

  // 如果已下载，打开文件所在目录
  if (fileDownloaded.value && downloadedFilePath.value) {
    await showInFolder(downloadedFilePath.value)
    return
  }

  fileDownloading.value = true
  fileDownloadProgress.value = 0

  try {
    const result = await downloadToLocal(
      fileInfo.value.url,
      fileInfo.value.name,
      (progress) => {
        fileDownloadProgress.value = progress.percent
      }
    )

    if (result.success && result.filePath) {
      fileDownloaded.value = true
      downloadedFilePath.value = result.filePath
      fileDownloadProgress.value = 100
    } else {
      throw new Error(result.error || '下载失败')
    }
  } catch (error) {
    console.error('下载失败:', error)
    // 降级方案
    window.open(fileInfo.value.url, '_blank')
  } finally {
    setTimeout(() => {
      fileDownloading.value = false
      fileDownloadProgress.value = 0
    }, 800)
  }
}

// 复制代码
const copyCode = async () => {
  const code = codeInfo.value.code
  if (!code) {
    console.error('No code to copy, codeInfo:', codeInfo.value)
    return
  }

  // 通用的成功处理
  const onSuccess = () => {
    copied.value = true
    setTimeout(() => {
      copied.value = false
    }, 2000)
  }

  // 方法1: 使用 execCommand (最可靠的方式)
  const copyWithExecCommand = (): boolean => {
    try {
      const textarea = document.createElement('textarea')
      textarea.value = code
      textarea.style.position = 'fixed'
      textarea.style.left = '-9999px'
      textarea.style.top = '-9999px'
      textarea.style.opacity = '0'
      textarea.setAttribute('readonly', '')
      document.body.appendChild(textarea)
      textarea.focus()
      textarea.select()
      textarea.setSelectionRange(0, code.length)
      const success = document.execCommand('copy')
      document.body.removeChild(textarea)
      return success
    } catch {
      return false
    }
  }

  // 方法2: 使用 Tauri 剪贴板
  const copyWithTauri = async (): Promise<boolean> => {
    try {
      const { writeText } = await import('@tauri-apps/plugin-clipboard-manager')
      await writeText(code)
      return true
    } catch {
      return false
    }
  }

  // 方法3: 使用浏览器 Clipboard API
  const copyWithClipboardAPI = async (): Promise<boolean> => {
    try {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        await navigator.clipboard.writeText(code)
        return true
      }
      return false
    } catch {
      return false
    }
  }

  // 按优先级尝试复制
  // 1. 先尝试 Tauri (桌面应用首选)
  if (await copyWithTauri()) {
    onSuccess()
    return
  }

  // 2. 再尝试 Clipboard API
  if (await copyWithClipboardAPI()) {
    onSuccess()
    return
  }

  // 3. 最后用 execCommand
  if (copyWithExecCommand()) {
    onSuccess()
    return
  }

  console.error('All copy methods failed')
}

// 播放语音
const playAudio = () => {
  isPlaying.value = !isPlaying.value
  // TODO: 实现语音播放逻辑
}

// 高亮显示 @提醒
const highlightMentions = (content: string): string => {
  if (!content) return ''
  // 转义HTML特殊字符，防止XSS
  const escaped = content
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;')
  // 高亮 @用户名 格式（@后跟非空白字符直到空格或结束）
  // 使用更醒目的蓝色背景和深蓝色文字
  return escaped.replace(/@(\S+)/g, '<span class="inline-block px-1 py-0.5 mx-0.5 rounded bg-blue-100 dark:bg-blue-900/50 text-blue-700 dark:text-blue-300 font-medium">@$1</span>')
}

// 格式化回复内容
const formatReplyContent = (replyTo: Message): string => {
  if (!replyTo) return ''
  switch (replyTo.type) {
    case 'TEXT':
      return replyTo.content.length > 50 ? replyTo.content.slice(0, 50) + '...' : replyTo.content
    case 'IMAGE':
      return '[图片]'
    case 'FILE':
      return '[文件]'
    case 'CODE':
      return '[代码]'
    case 'FORWARD':
      return '[聊天记录]'
    case 'REVOKED':
      return '[消息已撤回]'
    default:
      return '[消息]'
  }
}

// 转发消息中的图片预览变量
const forwardImagePreviewUrl = ref('')
const showForwardImagePreview = ref(false)

// 处理转发消息中的图片预览
const handleForwardImagePreview = (url: string) => {
  forwardImagePreviewUrl.value = url
  showForwardImagePreview.value = true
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

/* VS Code Dark+ 主题风格 */
.code-block :deep(.hljs) {
  color: #d4d4d4;
  background: #1e1e1e;
}

.code-block :deep(.hljs-comment),
.code-block :deep(.hljs-quote) {
  color: #6a9955;
  font-style: italic;
}

.code-block :deep(.hljs-keyword),
.code-block :deep(.hljs-selector-tag),
.code-block :deep(.hljs-literal) {
  color: #569cd6;
}

.code-block :deep(.hljs-string),
.code-block :deep(.hljs-doctag) {
  color: #ce9178;
}

.code-block :deep(.hljs-number),
.code-block :deep(.hljs-built_in),
.code-block :deep(.hljs-symbol),
.code-block :deep(.hljs-bullet),
.code-block :deep(.hljs-link) {
  color: #b5cea8;
}

.code-block :deep(.hljs-title),
.code-block :deep(.hljs-section) {
  color: #dcdcaa;
}

.code-block :deep(.hljs-class .hljs-title),
.code-block :deep(.hljs-type) {
  color: #4ec9b0;
}

.code-block :deep(.hljs-attr),
.code-block :deep(.hljs-variable),
.code-block :deep(.hljs-template-variable) {
  color: #9cdcfe;
}

.code-block :deep(.hljs-attribute) {
  color: #9cdcfe;
}

.code-block :deep(.hljs-tag) {
  color: #569cd6;
}

.code-block :deep(.hljs-name) {
  color: #569cd6;
}

.code-block :deep(.hljs-selector-id),
.code-block :deep(.hljs-selector-class) {
  color: #d7ba7d;
}

.code-block :deep(.hljs-regexp),
.code-block :deep(.hljs-meta) {
  color: #d16969;
}

.code-block :deep(.hljs-function) {
  color: #dcdcaa;
}

.code-block :deep(.hljs-params) {
  color: #9cdcfe;
}

.code-block :deep(.hljs-addition) {
  color: #b5cea8;
  background-color: rgba(181, 206, 168, 0.1);
}

.code-block :deep(.hljs-deletion) {
  color: #ce9178;
  background-color: rgba(206, 145, 120, 0.1);
}
</style>
