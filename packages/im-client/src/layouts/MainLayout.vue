<template>
  <div class="flex h-screen bg-chat dark:bg-chat-dark">
      <!-- 侧边导航 -->
      <aside class="sidebar w-[68px] flex flex-col items-center py-3 shrink-0 overflow-visible relative z-50">
        <!-- Logo -->
        <div class="mb-4 p-1.5">
          <img src="/logo.png" alt="Logo" class="w-9 h-9 object-contain drop-shadow-sm" />
        </div>

        <!-- 主导航 -->
        <nav class="flex-1 flex flex-col items-center gap-2">
          <router-link
            to="/chat"
            class="nav-item"
            :class="{ 'nav-item-active': $route.path.startsWith('/chat') }"
            title="消息"
          >
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
            </svg>
            <!-- 未读消息徽章 -->
            <span v-if="totalUnread > 0" class="badge">{{ totalUnread > 99 ? '99+' : totalUnread }}</span>
          </router-link>

          <router-link
            to="/contacts"
            class="nav-item"
            :class="{ 'nav-item-active': $route.path === '/contacts' }"
            title="联系人"
          >
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
            </svg>
          </router-link>
        </nav>

        <!-- 底部功能区 -->
        <div class="flex flex-col items-center gap-2 pb-2">
          <!-- 主题切换 -->
          <button
            class="nav-item"
            @click="toggleTheme"
            :title="themeMode === 'light' ? '浅色模式（点击切换到深色）' : themeMode === 'dark' ? '深色模式（点击切换到跟随系统）' : '跟随系统（点击切换到浅色）'"
          >
            <!-- 浅色模式：太阳图标 -->
            <svg v-if="themeMode === 'light'" class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 3v1m0 16v1m9-9h-1M4 12H3m15.364 6.364l-.707-.707M6.343 6.343l-.707-.707m12.728 0l-.707.707M6.343 17.657l-.707.707M16 12a4 4 0 11-8 0 4 4 0 018 0z" />
            </svg>
            <!-- 深色模式：月亮图标 -->
            <svg v-else-if="themeMode === 'dark'" class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M20.354 15.354A9 9 0 018.646 3.646 9.003 9.003 0 0012 21a9.003 9.003 0 008.354-5.646z" />
            </svg>
            <!-- 跟随系统：电脑图标 -->
            <svg v-else class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17h14a2 2 0 002-2V5a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
            </svg>
          </button>

          <!-- 设置 -->
          <router-link
            to="/settings"
            class="nav-item"
            :class="{ 'nav-item-active': $route.path === '/settings' }"
            title="设置"
          >
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
            </svg>
          </router-link>

          <!-- 用户头像与菜单 -->
          <div class="relative" ref="userMenuRef">
            <div
              class="cursor-pointer hover:ring-2 hover:ring-primary-400 transition-all rounded-full"
              @click="showUserMenu = !showUserMenu"
            >
              <Avatar
                :src="userStore.user?.avatar"
                :name="userStore.user?.nickname || userStore.user?.username"
                size="md"
              />
              <span class="status-indicator status-online"></span>
            </div>

            <!-- 用户菜单下拉 -->
            <Transition name="dropdown">
              <div v-if="showUserMenu" class="user-menu">
                <div class="user-menu-header">
                  <p class="font-medium truncate">{{ userStore.user?.nickname }}</p>
                  <p class="text-xs text-text-muted mt-0.5">@{{ userStore.user?.username }}</p>
                </div>
                <div class="py-1">
                  <button class="dropdown-item w-full" @click="openProfile">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                    </svg>
                    <span>个人资料</span>
                  </button>
                  <button class="dropdown-item w-full" @click="openSettings">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                    </svg>
                    <span>系统设置</span>
                  </button>
                </div>
                <div class="user-menu-footer">
                  <button class="dropdown-item w-full text-danger hover:bg-danger/10" @click="handleLogout">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
                    </svg>
                    <span>退出登录</span>
                  </button>
                </div>
              </div>
            </Transition>
          </div>
        </div>
      </aside>

      <!-- 主内容区 -->
      <main class="flex-1 flex overflow-hidden min-w-0">
        <router-view v-slot="{ Component }">
          <Transition name="fade" mode="out-in">
            <component :is="Component" />
          </Transition>
        </router-view>
      </main>

    <!-- 全局 Toast 提示 -->
    <Toast />
    <!-- 全局确认弹窗 -->
    <GlobalConfirm />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore, useConversationStore, useMessageStore } from '@im/shared/stores'
import { initWebSocket, getWebSocket } from '@im/shared/socket'
import { saveMessages, type LocalMessage } from '@im/shared/db'
import { playNotificationSound } from '@im/shared/utils'
import type { WSMessage, Message } from '@im/shared/types'
import Toast from '@/components/Toast.vue'
import GlobalConfirm from '@/components/GlobalConfirm.vue'
import Avatar from '@/components/Avatar.vue'
import { useUserSettings } from '@/composables/useUserSettings'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const conversationStore = useConversationStore()
const messageStore = useMessageStore()
const { loadSettings, themeMode, isDarkMode, updateSetting, sound } = useUserSettings()

const showUserMenu = ref(false)
const userMenuRef = ref<HTMLElement | null>(null)

// 计算总未读数
const totalUnread = computed(() => {
  return conversationStore.conversations.reduce((sum, conv) => sum + (conv.unreadCount || 0), 0)
})

// 全局 WebSocket 消息处理 - 更新会话列表和未读数
const handleGlobalMessage = (wsMessage: WSMessage) => {
  // 处理被踢下线
  if (wsMessage.type === 'KICKED') {
    handleKicked(wsMessage.data as string)
    return
  }

  // 处理新消息
  if (wsMessage.type === 'MESSAGE') {
    handleNewMessage(wsMessage)
    return
  }

  // 处理用户上线
  if (wsMessage.type === 'ONLINE') {
    const userId = String(wsMessage.data)
    updateUserOnlineStatus(userId, true)
    return
  }

  // 处理用户下线
  if (wsMessage.type === 'OFFLINE') {
    const userId = String(wsMessage.data)
    updateUserOnlineStatus(userId, false)
    return
  }

  // 处理群组事件
  if (wsMessage.type === 'GROUP_EVENT') {
    const eventData = wsMessage.data as { eventType: string }
    if (eventData.eventType === 'GROUP_CREATED' || eventData.eventType === 'MEMBER_ADDED') {
      // 管理后台创建群组或添加成员 - 刷新会话列表
      conversationStore.fetchConversations()
    }
    return
  }
}

// 处理被踢下线
const handleKicked = async (message: string) => {
  // 断开 WebSocket（防止重连）
  const ws = getWebSocket()
  if (ws) {
    ws.disconnect()
  }

  // 清除本地登录状态
  await userStore.logout()

  // 显示提示并跳转到登录页
  alert(message || '您的账号在其他设备登录，您已被迫下线')
  router.push('/login')
}

// 转换消息格式用于本地存储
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

// 处理新消息
const handleNewMessage = (wsMessage: WSMessage) => {
  const messageData = wsMessage.data as { message: Message; targetUserIds: string[]; conversationId: string }
  const message = messageData.message

  if (!message) return

  const convId = String(message.conversationId)
  const senderId = String(message.senderId)
  const currentUserId = String(userStore.user?.id)

  // 自己发的消息不处理未读数
  if (senderId === currentUserId) return

  // 检查是否当前正在查看这个会话
  const currentPath = route.path
  const isViewingConversation = currentPath.startsWith('/chat/') && currentPath.includes(convId)

  // 更新会话列表
  const conv = conversationStore.conversations.find(c => String(c.id) === convId)
  if (conv) {
    const updates: Partial<typeof conv> = {
      lastMessage: message,
      lastMessageTime: message.sendTime
    }

    // 如果不是正在查看的会话，增加未读数
    if (!isViewingConversation) {
      updates.unreadCount = (conv.unreadCount || 0) + 1
    }

    conversationStore.updateConversation(convId, updates)
  } else {
    // 会话不存在，刷新会话列表
    conversationStore.fetchConversations()
  }

  // 将消息添加到消息存储（这样切换到该会话时能看到）
  messageStore.addMessage(convId, { ...message, isNew: true })

  // 保存消息到本地数据库
  saveMessages([convertToLocalMessage(message)]).catch(e => {
    console.warn('Failed to save message to local db:', e)
  })

  // 播放消息提示音
  // 条件：用户开启了声音提示 && 不是正在查看的会话 && 会话未静音
  if (sound.value && !isViewingConversation) {
    const targetConv = conversationStore.conversations.find(c => String(c.id) === convId)
    if (!targetConv?.isMuted) {
      playNotificationSound()
    }
  }
}

// 更新用户在线状态
const updateUserOnlineStatus = (userId: string, online: boolean) => {
  // 遍历私聊会话，更新对方用户的在线状态
  conversationStore.conversations.forEach(conv => {
    // 只处理私聊会话
    if (conv.type === 'PRIVATE') {
      // 私聊会话的 targetId 是对方用户ID
      if (String(conv.targetId) === userId) {
        conversationStore.updateConversation(String(conv.id), { online })
      }
    }
  })
}

// 主题切换：循环切换 light -> dark -> system
const toggleTheme = () => {
  const modes = ['light', 'dark', 'system'] as const
  const currentIndex = modes.indexOf(themeMode.value)
  const nextIndex = (currentIndex + 1) % modes.length
  updateSetting('themeMode', modes[nextIndex])
}

// 点击外部关闭菜单
const handleClickOutside = (event: MouseEvent) => {
  if (userMenuRef.value && !userMenuRef.value.contains(event.target as Node)) {
    showUserMenu.value = false
  }
}

// 浏览器关闭/刷新时断开 WebSocket
const handleBeforeUnload = () => {
  const ws = getWebSocket()
  if (ws) {
    ws.disconnect()
  }
}

const openProfile = () => {
  showUserMenu.value = false
  router.push('/settings/profile')
}

const openSettings = () => {
  showUserMenu.value = false
  router.push('/settings')
}

const handleLogout = async () => {
  showUserMenu.value = false
  await userStore.logout()
  router.push('/login')
}

// 初始化 WebSocket
let unsubscribeMessage: (() => void) | null = null

onMounted(async () => {
  document.addEventListener('click', handleClickOutside)

  if (userStore.token) {
    // 加载用户设置（会自动应用主题、深色模式等）
    await loadSettings()

    const serverUrl = localStorage.getItem('serverUrl') || 'http://localhost:8081'
    // WebSocket 服务运行在 8083 端口
    const wsUrl = serverUrl.replace('http', 'ws').replace(':8081', ':8083') + '/ws'

    const ws = initWebSocket({
      url: wsUrl,
      token: userStore.token,
    })
    ws.connect()

    // 注册全局消息处理器（使用 * 监听所有消息）
    unsubscribeMessage = ws.on('*', handleGlobalMessage)

    // 监听浏览器/应用关闭事件
    window.addEventListener('beforeunload', handleBeforeUnload)

    await conversationStore.fetchConversations()
  }
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
  window.removeEventListener('beforeunload', handleBeforeUnload)
  // 取消全局消息订阅
  if (unsubscribeMessage) {
    unsubscribeMessage()
    unsubscribeMessage = null
  }
})
</script>

<style scoped>
/* 侧边栏 */
.sidebar {
  background-color: var(--color-sidebar);
  border-right: 1px solid var(--color-border-light);
}

/* Logo 使用主题色 */
.logo-icon {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.dropdown-enter-active,
.dropdown-leave-active {
  transition: all 0.2s ease;
}

.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: translateX(8px);
}

/* 用户菜单 */
.user-menu {
  @apply absolute bottom-full left-full ml-3 mb-2 min-w-[180px] rounded-xl overflow-hidden;
  background-color: var(--color-bg-primary);
  border: 1px solid var(--color-border);
  box-shadow: var(--shadow-xl);
  z-index: 100;
}

.user-menu-header {
  @apply px-4 py-3;
  background-color: var(--color-bg-secondary);
  color: var(--color-text-primary);
}

.user-menu-footer {
  @apply py-1;
  border-top: 1px solid var(--color-border);
}
</style>
