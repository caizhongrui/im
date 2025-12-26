<template>
  <div class="settings-page flex-1 overflow-y-auto">
    <div class="max-w-2xl mx-auto py-8 px-6">
      <!-- 页面标题 -->
      <h1 class="text-2xl font-bold text-text-primary dark:text-text-primary-dark mb-8">设置</h1>

      <!-- 外观设置 -->
      <section class="settings-card">
        <div class="settings-header">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M7 21a4 4 0 01-4-4V5a2 2 0 012-2h4a2 2 0 012 2v12a4 4 0 01-4 4zm0 0h12a2 2 0 002-2v-4a2 2 0 00-2-2h-2.343M11 7.343l1.657-1.657a2 2 0 012.828 0l2.829 2.829a2 2 0 010 2.828l-8.486 8.485M7 17h.01" />
          </svg>
          <h2>外观</h2>
        </div>

        <div class="settings-content">
          <!-- 主题色 -->
          <div class="settings-row flex-col !items-start gap-3">
            <div class="settings-label">
              <span class="settings-title">主题色</span>
              <span class="settings-desc">选择预设颜色或自定义你喜欢的颜色</span>
            </div>
            <div class="flex items-center gap-3 w-full">
              <!-- 预设颜色 -->
              <div class="flex gap-2 flex-wrap">
                <button
                  v-for="preset in PRESET_COLORS"
                  :key="preset.color"
                  class="color-btn"
                  :style="{ backgroundColor: preset.color }"
                  :class="{ 'color-btn-active': theme === preset.color }"
                  :title="preset.name"
                  @click="updateSetting('theme', preset.color)"
                >
                  <svg v-if="theme === preset.color" class="w-4 h-4 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7" />
                  </svg>
                </button>
              </div>
              <!-- 自定义颜色选择器 -->
              <input
                type="color"
                :value="theme"
                class="color-picker"
                title="自定义颜色"
                @input="(e) => updateSetting('theme', (e.target as HTMLInputElement).value)"
              />
            </div>
          </div>

          <!-- 主题模式 -->
          <div class="settings-row flex-col !items-start gap-3">
            <div class="settings-label">
              <span class="settings-title">外观模式</span>
              <span class="settings-desc">选择浅色、深色或跟随系统设置</span>
            </div>
            <div class="flex gap-2 w-full">
              <button
                v-for="(mode, key) in THEME_MODES"
                :key="key"
                class="theme-mode-btn"
                :class="{ 'theme-mode-btn-active': themeMode === key }"
                @click="updateSetting('themeMode', key)"
              >
                <span class="text-base">{{ mode.icon }}</span>
                <span class="font-medium">{{ mode.name }}</span>
              </button>
            </div>
          </div>

          <!-- 显示模式 -->
          <div class="settings-row flex-col !items-start gap-3">
            <div class="settings-label">
              <span class="settings-title">显示密度</span>
              <span class="settings-desc">调整界面元素的紧凑程度</span>
            </div>
            <div class="flex gap-2 w-full">
              <button
                v-for="(mode, key) in DISPLAY_MODES"
                :key="key"
                class="display-mode-btn"
                :class="{ 'display-mode-btn-active': displayMode === key }"
                @click="updateSetting('displayMode', key)"
              >
                <span class="font-medium">{{ mode.name }}</span>
              </button>
            </div>
          </div>
        </div>
      </section>

      <!-- 通知设置 -->
      <section class="settings-card">
        <div class="settings-header">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
          </svg>
          <h2>通知</h2>
        </div>

        <div class="settings-content">
          <div class="settings-row">
            <div class="settings-label">
              <span class="settings-title">桌面通知</span>
              <span class="settings-desc">接收新消息时显示系统通知</span>
            </div>
            <label class="toggle">
              <input type="checkbox" :checked="notification" @change="updateSetting('notification', !notification)" />
              <span class="toggle-slider"></span>
            </label>
          </div>

          <div class="settings-row">
            <div class="settings-label">
              <span class="settings-title">消息提示音</span>
              <span class="settings-desc">收到新消息时播放声音</span>
            </div>
            <label class="toggle">
              <input type="checkbox" :checked="sound" @change="updateSetting('sound', !sound)" />
              <span class="toggle-slider"></span>
            </label>
          </div>

          <div class="settings-row">
            <div class="settings-label">
              <span class="settings-title">开机自启</span>
              <span class="settings-desc">系统启动时自动运行</span>
            </div>
            <label class="toggle">
              <input type="checkbox" v-model="autoStart" @change="toggleAutoStart" />
              <span class="toggle-slider"></span>
            </label>
          </div>
        </div>
      </section>

      <!-- 存储设置 -->
      <section class="settings-card">
        <div class="settings-header">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z" />
          </svg>
          <h2>存储</h2>
        </div>

        <div class="settings-content">
          <div class="settings-row flex-col !items-start gap-2">
            <div class="settings-label">
              <span class="settings-title">下载位置</span>
              <span class="settings-desc">文件和图片的保存目录</span>
            </div>
            <div class="flex items-center gap-2 w-full">
              <input
                v-model="downloadPath"
                type="text"
                class="input flex-1 text-sm"
                placeholder="默认下载位置"
                readonly
              />
              <button class="btn btn-secondary btn-sm" @click="selectDownloadPath">选择</button>
              <button class="btn btn-secondary btn-sm" @click="openDownloadFolder" title="打开目录">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14" />
                </svg>
              </button>
            </div>
          </div>

          <!-- 同步历史消息 -->
          <div class="settings-row flex-col !items-start gap-2 pt-4 border-t border-gray-100 dark:border-gray-700">
            <div class="settings-label">
              <span class="settings-title">同步历史消息</span>
              <span class="settings-desc">从服务器同步所有会话的历史消息到本地，支持离线搜索</span>
            </div>
            <div class="w-full">
              <button
                class="btn btn-primary btn-sm"
                :disabled="syncing"
                @click="syncHistoryMessages"
              >
                <svg v-if="syncing" class="w-4 h-4 mr-1.5 animate-spin" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
                </svg>
                <svg v-else class="w-4 h-4 mr-1.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12" />
                </svg>
                {{ syncing ? '同步中...' : '开始同步' }}
              </button>

              <!-- 同步进度 -->
              <div v-if="syncing || syncStatus" class="mt-3">
                <div v-if="syncing" class="w-full bg-gray-200 dark:bg-gray-700 rounded-full h-2 mb-2">
                  <div
                    class="h-2 rounded-full transition-all duration-300"
                    :style="{
                      width: `${syncProgress}%`,
                      background: 'linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%)'
                    }"
                  ></div>
                </div>
                <p class="text-xs text-gray-500 dark:text-gray-400">{{ syncStatus }}</p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 高级设置 -->
      <section class="settings-card">
        <div class="settings-header">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
          </svg>
          <h2>高级</h2>
        </div>

        <div class="settings-content">
          <div class="settings-row flex-col !items-start gap-2">
            <div class="settings-label">
              <span class="settings-title">服务器地址</span>
              <span class="settings-desc">API 服务器连接地址</span>
            </div>
            <div class="flex items-center gap-2 w-full">
              <input v-model="serverUrl" type="text" class="input flex-1 text-sm" placeholder="http://localhost:8080" />
              <button class="btn btn-primary btn-sm" @click="saveServerUrl">保存</button>
            </div>
          </div>
        </div>
      </section>

      <!-- 关于 -->
      <section class="settings-card">
        <div class="settings-header">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
          </svg>
          <h2>关于</h2>
        </div>

        <div class="settings-content">
          <div class="flex items-center justify-between text-sm">
            <span class="text-gray-500 dark:text-gray-400">版本</span>
            <span class="text-gray-900 dark:text-white font-medium">v{{ appVersion }}</span>
          </div>
          <div class="flex items-center justify-between text-sm mt-3">
            <span class="text-gray-500 dark:text-gray-400">技术栈</span>
            <span class="text-gray-900 dark:text-white font-medium">Tauri 2.0 + Vue 3</span>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getDownloadPath, getDefaultDownloadPath, setDownloadPath, openDownloadDir } from '@/utils/download'
import { useToast } from '@/composables/useToast'
import { useUserSettings, PRESET_COLORS, DISPLAY_MODES } from '@/composables/useUserSettings'
import { useConversationStore } from '@im/shared/stores'
import { messageApi } from '@im/shared/api'
import { saveMessages, type LocalMessage } from '@im/shared/db'
import type { Message } from '@im/shared/types'

const toast = useToast()
const conversationStore = useConversationStore()
const {
  theme,
  themeMode,
  displayMode,
  notification,
  sound,
  updateSetting,
  THEME_MODES,
} = useUserSettings()

const appVersion = ref('1.0.0')
const serverUrl = ref(localStorage.getItem('serverUrl') || 'http://localhost:8080')
const downloadPath = ref('')
const autoStart = ref(false)

// 同步历史消息状态
const syncing = ref(false)
const syncProgress = ref(0)
const syncStatus = ref('')
const syncTotal = ref(0)
const syncCurrent = ref(0)

onMounted(async () => {
  try {
    const { invoke } = await import('@tauri-apps/api/core')
    appVersion.value = await invoke('get_app_version')
  } catch {
    // Not in Tauri environment
  }

  try {
    downloadPath.value = await getDownloadPath()
  } catch {
    downloadPath.value = '默认下载位置'
  }

  try {
    const { isEnabled } = await import('@tauri-apps/plugin-autostart')
    autoStart.value = await isEnabled()
  } catch {
    // Not in Tauri environment
  }
})

const toggleAutoStart = async () => {
  try {
    const { enable, disable } = await import('@tauri-apps/plugin-autostart')
    if (autoStart.value) {
      await enable()
    } else {
      await disable()
    }
  } catch (error) {
    console.error('设置开机自启失败:', error)
    autoStart.value = !autoStart.value
  }
}

const saveServerUrl = () => {
  localStorage.setItem('serverUrl', serverUrl.value)
  toast.success('服务器地址已保存')
}

const selectDownloadPath = async () => {
  try {
    const { open } = await import('@tauri-apps/plugin-dialog')
    const selected = await open({
      directory: true,
      multiple: false,
      title: '选择下载目录'
    })
    if (selected && typeof selected === 'string') {
      downloadPath.value = selected
      setDownloadPath(selected)
    }
  } catch (error) {
    console.error('选择目录失败:', error)
  }
}

const openDownloadFolder = async () => {
  try {
    await openDownloadDir()
  } catch (error) {
    console.error('打开目录失败:', error)
  }
}

// 转换消息格式
const convertToLocalMessage = (msg: Message): LocalMessage => ({
  id: msg.id,
  conversation_id: msg.conversationId,
  sender_id: msg.senderId,
  sender_name: msg.senderName,
  sender_avatar: msg.senderAvatar,
  type: msg.type,
  content: msg.content,
  reply_to_id: msg.replyToId,
  at_user_ids: msg.atUserIds ? JSON.stringify(msg.atUserIds) : undefined,
  status: msg.status,
  send_time: msg.sendTime
})

// 同步历史消息
const syncHistoryMessages = async () => {
  if (syncing.value) return

  syncing.value = true
  syncProgress.value = 0
  syncStatus.value = '正在获取会话列表...'
  syncCurrent.value = 0

  try {
    // 确保会话列表已加载
    if (conversationStore.conversations.length === 0) {
      await conversationStore.fetchConversations()
    }

    const conversations = conversationStore.conversations
    syncTotal.value = conversations.length

    if (conversations.length === 0) {
      toast.info('没有会话需要同步')
      return
    }

    let totalMessages = 0

    for (let i = 0; i < conversations.length; i++) {
      const conv = conversations[i]
      syncCurrent.value = i + 1
      syncStatus.value = `正在同步: ${conv.displayName || '会话'} (${i + 1}/${conversations.length})`
      syncProgress.value = Math.round((i / conversations.length) * 100)

      try {
        // 分页获取所有消息
        let beforeMessageId: number | undefined
        let hasMore = true
        let pageCount = 0
        const maxPages = 100 // 防止无限循环

        while (hasMore && pageCount < maxPages) {
          const messages = await messageApi.getMessages(conv.id, {
            beforeMessageId,
            limit: 50
          })

          if (messages.length > 0) {
            // 保存到本地数据库
            await saveMessages(messages.map(convertToLocalMessage))
            totalMessages += messages.length

            // 获取最早的消息ID用于下一页
            beforeMessageId = Math.min(...messages.map(m => m.id))
            hasMore = messages.length === 50
          } else {
            hasMore = false
          }

          pageCount++
        }
      } catch (error) {
        console.error(`同步会话 ${conv.id} 失败:`, error)
        // 继续同步其他会话
      }
    }

    syncProgress.value = 100
    syncStatus.value = `同步完成，共同步 ${totalMessages} 条消息`
    toast.success(`同步完成，共同步 ${totalMessages} 条消息`)
  } catch (error) {
    console.error('同步历史消息失败:', error)
    toast.error('同步失败，请稍后重试')
    syncStatus.value = '同步失败'
  } finally {
    syncing.value = false
  }
}
</script>

<style scoped>
/* 设置页面背景 */
.settings-page {
  background-color: var(--color-bg-tertiary);
}

/* 设置卡片 */
.settings-card {
  @apply rounded-xl mb-5 overflow-hidden;
  background-color: var(--color-bg-primary);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--color-border-light);
}

.dark .settings-card {
  border-color: var(--color-border);
}

.settings-header {
  @apply flex items-center gap-2.5 px-5 py-3.5;
  color: var(--color-primary);
  border-bottom: 1px solid var(--color-border-light);
}

.dark .settings-header {
  border-color: var(--color-border);
}

.settings-header h2 {
  @apply text-sm font-semibold;
  color: var(--color-text-primary);
}

.settings-content {
  @apply px-5 py-5 space-y-5;
}

.settings-row {
  @apply flex items-center justify-between;
}

.settings-label {
  @apply flex flex-col;
}

.settings-title {
  @apply text-sm font-medium;
  color: var(--color-text-primary);
}

.settings-desc {
  @apply text-xs mt-1;
  color: var(--color-text-secondary);
}

/* 颜色选择按钮 */
.color-btn {
  @apply w-9 h-9 rounded-xl flex items-center justify-center cursor-pointer border-0;
  transition: all var(--transition-fast) ease;
}

.color-btn:hover {
  transform: scale(1.08);
  box-shadow: var(--shadow-md);
}

.color-btn-active {
  transform: scale(1.08);
  box-shadow: 0 0 0 3px var(--color-bg-primary), 0 0 0 5px currentColor;
}

/* 自定义颜色选择器 */
.color-picker {
  @apply w-9 h-9 rounded-xl cursor-pointer;
  -webkit-appearance: none;
  appearance: none;
  padding: 0;
  background: transparent;
  border: 2px dashed var(--color-border);
}

.color-picker::-webkit-color-swatch-wrapper {
  padding: 2px;
}

.color-picker::-webkit-color-swatch {
  @apply rounded-md border-0;
}

.color-picker::-moz-color-swatch {
  @apply rounded-md border-0;
}

.color-picker:hover {
  border-color: var(--color-text-muted);
}

/* 主题模式按钮 */
.theme-mode-btn {
  @apply flex-1 py-2.5 px-3 rounded-xl text-sm text-center;
  @apply flex items-center justify-center gap-2;
  border: 1.5px solid var(--color-border);
  color: var(--color-text-secondary);
  transition: all var(--transition-fast) ease;
}

.theme-mode-btn:hover {
  border-color: var(--color-text-muted);
  background-color: var(--color-bg-hover);
}

.theme-mode-btn-active {
  border-color: var(--color-primary);
  background-color: color-mix(in srgb, var(--color-primary) 8%, transparent);
  color: var(--color-primary);
}

/* 显示模式按钮 */
.display-mode-btn {
  @apply flex-1 py-2.5 px-3 rounded-xl text-sm text-center;
  border: 1.5px solid var(--color-border);
  color: var(--color-text-secondary);
  transition: all var(--transition-fast) ease;
}

.display-mode-btn:hover {
  border-color: var(--color-text-muted);
  background-color: var(--color-bg-hover);
}

.display-mode-btn-active {
  border-color: var(--color-primary);
  background-color: color-mix(in srgb, var(--color-primary) 8%, transparent);
  color: var(--color-primary);
}

/* 开关 */
.toggle {
  @apply relative inline-block w-11 h-6 cursor-pointer;
}

.toggle input {
  @apply opacity-0 w-0 h-0;
}

.toggle-slider {
  @apply absolute inset-0 rounded-full;
  background-color: var(--color-border);
  transition: all var(--transition-normal) ease;
}

.toggle-slider::before {
  content: '';
  @apply absolute w-5 h-5 left-0.5 bottom-0.5 bg-white rounded-full;
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-normal) ease;
}

.toggle input:checked + .toggle-slider {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
}

.toggle input:checked + .toggle-slider::before {
  transform: translateX(20px);
}
</style>
