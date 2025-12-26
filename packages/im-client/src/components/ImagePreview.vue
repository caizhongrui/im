<template>
  <Teleport to="body">
    <Transition name="fade">
      <div
        v-if="visible"
        class="fixed inset-0 z-[9999] flex items-center justify-center bg-black/90"
        @click.self="close"
      >
        <!-- 关闭按钮 -->
        <button
          class="absolute top-4 right-4 z-20 p-2 text-white/70 hover:text-white transition-colors"
          @click="close"
        >
          <svg class="w-8 h-8" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>

        <!-- 图片容器 -->
        <div
          class="flex-1 flex items-center justify-center overflow-hidden z-10"
          @wheel.prevent="handleWheel"
        >
          <img
            :src="src"
            :style="{ transform: `scale(${scale}) rotate(${rotation}deg)`, transformOrigin: 'center center' }"
            class="max-w-[90vw] max-h-[85vh] object-contain transition-transform duration-200 select-none"
            draggable="false"
          />
        </div>

        <!-- 工具栏 -->
        <div class="absolute bottom-6 left-1/2 -translate-x-1/2 z-20 flex items-center gap-2 bg-black/60 backdrop-blur-sm rounded-full px-4 py-2">
          <!-- 缩小 -->
          <button
            class="p-2 text-white/70 hover:text-white hover:bg-white/10 rounded-full transition-colors"
            @click="zoomOut"
            title="缩小"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0zM13 10H7" />
            </svg>
          </button>

          <!-- 缩放比例 -->
          <span class="text-white text-sm min-w-[50px] text-center">{{ Math.round(scale * 100) }}%</span>

          <!-- 放大 -->
          <button
            class="p-2 text-white/70 hover:text-white hover:bg-white/10 rounded-full transition-colors"
            @click="zoomIn"
            title="放大"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0zM10 7v3m0 0v3m0-3h3m-3 0H7" />
            </svg>
          </button>

          <!-- 分隔线 -->
          <div class="w-px h-5 bg-white/30"></div>

          <!-- 左旋转 -->
          <button
            class="p-2 text-white/70 hover:text-white hover:bg-white/10 rounded-full transition-colors"
            @click="rotateLeft"
            title="向左旋转"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 10h10a8 8 0 018 8v2M3 10l6 6m-6-6l6-6" />
            </svg>
          </button>

          <!-- 右旋转 -->
          <button
            class="p-2 text-white/70 hover:text-white hover:bg-white/10 rounded-full transition-colors"
            @click="rotateRight"
            title="向右旋转"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 10h-10a8 8 0 00-8 8v2m18-10l-6 6m6-6l-6-6" />
            </svg>
          </button>

          <!-- 分隔线 -->
          <div class="w-px h-5 bg-white/30"></div>

          <!-- 重置 -->
          <button
            class="p-2 text-white/70 hover:text-white hover:bg-white/10 rounded-full transition-colors"
            @click="reset"
            title="重置"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
            </svg>
          </button>

          <!-- 下载 -->
          <button
            class="p-2 hover:bg-white/10 rounded-full transition-colors relative"
            :class="downloaded ? 'text-green-400 hover:text-green-300' : 'text-white/70 hover:text-white'"
            @click="download"
            :title="downloaded ? '打开文件位置' : '下载'"
            :disabled="downloading"
          >
            <!-- 已下载 - 显示文件夹图标 -->
            <svg v-if="downloaded && !downloading" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 19a2 2 0 01-2-2V7a2 2 0 012-2h4l2 2h4a2 2 0 012 2v1M5 19h14a2 2 0 002-2v-5a2 2 0 00-2-2H9a2 2 0 00-2 2v5a2 2 0 01-2 2z" />
            </svg>
            <!-- 未下载 - 显示下载图标 -->
            <svg v-else-if="!downloading" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
            </svg>
            <!-- 下载中 - 显示进度环 -->
            <svg v-else class="w-5 h-5 animate-spin" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" fill="none" />
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
            </svg>
          </button>
        </div>

        <!-- 下载进度提示 -->
        <Transition name="fade">
          <div
            v-if="downloading || downloaded"
            class="absolute top-4 left-1/2 -translate-x-1/2 z-20 flex items-center gap-3 bg-black/70 backdrop-blur-sm rounded-full px-4 py-2"
          >
            <template v-if="downloading">
              <div class="w-32 h-1.5 bg-white/20 rounded-full overflow-hidden">
                <div
                  class="h-full bg-primary-500 rounded-full transition-all duration-300"
                  :style="{ width: `${downloadProgress}%` }"
                ></div>
              </div>
              <span class="text-white text-sm">{{ downloadProgress }}%</span>
            </template>
            <template v-else-if="downloaded">
              <svg class="w-4 h-4 text-green-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
              </svg>
              <span class="text-green-400 text-sm">已保存</span>
            </template>
          </div>
        </Transition>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onUnmounted } from 'vue'
import { downloadToLocal, showInFolder } from '@/utils/download'

const props = defineProps<{
  visible: boolean
  src: string
}>()

const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
}>()

const scale = ref(1)
const rotation = ref(0)
const downloading = ref(false)
const downloadProgress = ref(0)
const downloaded = ref(false)
const downloadedFilePath = ref('')
const minScale = 0.1
const maxScale = 5

const close = () => {
  emit('update:visible', false)
}

const zoomIn = () => {
  scale.value = Math.min(scale.value + 0.25, maxScale)
}

const zoomOut = () => {
  scale.value = Math.max(scale.value - 0.25, minScale)
}

const rotateLeft = () => {
  rotation.value -= 90
}

const rotateRight = () => {
  rotation.value += 90
}

const reset = () => {
  scale.value = 1
  rotation.value = 0
}

const handleWheel = (e: WheelEvent) => {
  if (e.deltaY < 0) {
    zoomIn()
  } else {
    zoomOut()
  }
}

const download = async () => {
  if (downloading.value) return

  // 如果已下载，打开文件所在目录
  if (downloaded.value && downloadedFilePath.value) {
    await showInFolder(downloadedFilePath.value)
    return
  }

  downloading.value = true
  downloadProgress.value = 0

  try {
    const filename = props.src.split('/').pop()?.split('?')[0] || 'image.png'
    const result = await downloadToLocal(
      props.src,
      filename,
      (progress) => {
        downloadProgress.value = progress.percent
      }
    )

    if (result.success && result.filePath) {
      downloaded.value = true
      downloadedFilePath.value = result.filePath
      downloadProgress.value = 100
    } else {
      throw new Error(result.error || '下载失败')
    }
  } catch (error) {
    console.error('下载失败:', error)
    window.open(props.src, '_blank')
  } finally {
    setTimeout(() => {
      downloading.value = false
      downloadProgress.value = 0
    }, 800)
  }
}

// 按 ESC 关闭
const handleKeydown = (e: KeyboardEvent) => {
  if (e.key === 'Escape' && props.visible) {
    close()
  }
}

// 重置状态
watch(() => props.visible, (visible) => {
  if (visible) {
    scale.value = 1
    rotation.value = 0
    // 重置下载状态（每次打开都允许重新下载）
    downloaded.value = false
    downloadedFilePath.value = ''
  }
})

onMounted(() => {
  document.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleKeydown)
})
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
