<template>
  <div
    class="titlebar h-8 bg-sidebar flex items-center justify-between px-3 select-none"
    @mousedown="startDrag"
  >
    <!-- 左侧：Logo 和标题 -->
    <div class="flex items-center gap-2">
      <div class="w-5 h-5 bg-gradient-to-br from-primary-400 to-primary-600 rounded flex items-center justify-center">
        <span class="text-white text-xs font-bold">灵</span>
      </div>
      <span class="text-white/90 text-sm font-medium">天和·灵通</span>
    </div>

    <!-- 右侧：窗口控制按钮 -->
    <div class="flex items-center" @mousedown.stop>
      <!-- 最小化 -->
      <button
        class="window-btn hover:bg-white/10"
        @click="minimize"
        title="最小化"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 12H4" />
        </svg>
      </button>

      <!-- 最大化/还原 -->
      <button
        class="window-btn hover:bg-white/10"
        @click="toggleMaximize"
        :title="isMaximized ? '还原' : '最大化'"
      >
        <svg v-if="!isMaximized" class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <rect x="4" y="4" width="16" height="16" rx="1" stroke-width="2" />
        </svg>
        <svg v-else class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 4h12v12M4 8h12v12H4z" />
        </svg>
      </button>

      <!-- 关闭（隐藏到托盘） -->
      <button
        class="window-btn hover:bg-danger"
        @click="close"
        title="关闭"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
        </svg>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const isMaximized = ref(false)

// 拖动窗口
const startDrag = async () => {
  try {
    const { getCurrentWindow } = await import('@tauri-apps/api/window')
    const window = getCurrentWindow()
    await window.startDragging()
  } catch (error) {
    // 非 Tauri 环境忽略
  }
}

const minimize = async () => {
  try {
    const { getCurrentWindow } = await import('@tauri-apps/api/window')
    const window = getCurrentWindow()
    await window.minimize()
  } catch (error) {
    console.error('Failed to minimize window:', error)
  }
}

const toggleMaximize = async () => {
  try {
    const { getCurrentWindow } = await import('@tauri-apps/api/window')
    const window = getCurrentWindow()
    await window.toggleMaximize()
    isMaximized.value = await window.isMaximized()
  } catch (error) {
    console.error('Failed to toggle maximize:', error)
  }
}

const close = async () => {
  try {
    const { getCurrentWindow } = await import('@tauri-apps/api/window')
    const window = getCurrentWindow()
    // 隐藏到托盘而不是关闭
    await window.hide()
  } catch (error) {
    console.error('Failed to close window:', error)
  }
}

onMounted(async () => {
  try {
    const { getCurrentWindow } = await import('@tauri-apps/api/window')
    const window = getCurrentWindow()
    isMaximized.value = await window.isMaximized()

    // 监听窗口大小变化
    await window.onResized(async () => {
      isMaximized.value = await window.isMaximized()
    })
  } catch (error) {
    console.log('Not running in Tauri environment')
  }
})
</script>

<style scoped>
.window-btn {
  @apply w-8 h-8 flex items-center justify-center text-white/60 hover:text-white
         transition-colors duration-150;
}
</style>
