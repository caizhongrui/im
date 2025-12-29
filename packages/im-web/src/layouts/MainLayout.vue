<template>
  <div class="flex h-screen overflow-hidden">
    <!-- 侧边导航栏 - HuLa 风格深色主题 -->
    <aside class="w-[72px] bg-sidebar flex flex-col items-center py-4 shrink-0">
      <!-- Logo -->
      <div class="mb-6">
        <div class="w-11 h-11 bg-gradient-to-br from-primary-400 to-primary-600 rounded-xl flex items-center justify-center text-white font-bold text-lg shadow-lg hover-lift cursor-pointer">
          IM
        </div>
      </div>

      <!-- 主导航菜单 -->
      <nav class="flex-1 flex flex-col items-center space-y-2 w-full px-3">
        <!-- 消息 -->
        <router-link
          to="/chat"
          class="nav-item group"
          :class="{ 'nav-item-active': route.path.startsWith('/chat') }"
        >
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                  d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
          </svg>
          <span v-if="totalUnread > 0" class="badge">{{ totalUnread > 99 ? '99+' : totalUnread }}</span>
          <!-- 工具提示 -->
          <span class="tooltip left-full ml-3 group-hover:opacity-100 group-hover:visible">消息</span>
        </router-link>

        <!-- 联系人 -->
        <router-link
          to="/contacts"
          class="nav-item group"
          :class="{ 'nav-item-active': route.path === '/contacts' }"
        >
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                  d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
          </svg>
          <span class="tooltip left-full ml-3 group-hover:opacity-100 group-hover:visible">联系人</span>
        </router-link>

        <!-- 收藏 -->
        <button class="nav-item group">
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                  d="M5 5a2 2 0 012-2h10a2 2 0 012 2v16l-7-3.5L5 21V5z" />
          </svg>
          <span class="tooltip left-full ml-3 group-hover:opacity-100 group-hover:visible">收藏</span>
        </button>

        <!-- 文件 -->
        <button class="nav-item group">
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                  d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z" />
          </svg>
          <span class="tooltip left-full ml-3 group-hover:opacity-100 group-hover:visible">文件</span>
        </button>
      </nav>

      <!-- 底部菜单 -->
      <div class="flex flex-col items-center space-y-2 w-full px-3">
        <!-- 主题切换 -->
        <button
          class="nav-item group"
          @click="toggleTheme"
        >
          <svg v-if="isDark" class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                  d="M12 3v1m0 16v1m9-9h-1M4 12H3m15.364 6.364l-.707-.707M6.343 6.343l-.707-.707m12.728 0l-.707.707M6.343 17.657l-.707.707M16 12a4 4 0 11-8 0 4 4 0 018 0z" />
          </svg>
          <svg v-else class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                  d="M20.354 15.354A9 9 0 018.646 3.646 9.003 9.003 0 0012 21a9.003 9.003 0 008.354-5.646z" />
          </svg>
          <span class="tooltip left-full ml-3 group-hover:opacity-100 group-hover:visible">
            {{ isDark ? '浅色模式' : '深色模式' }}
          </span>
        </button>

        <!-- 设置 -->
        <router-link
          to="/settings"
          class="nav-item group"
          :class="{ 'nav-item-active': route.path === '/settings' }"
        >
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                  d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
          </svg>
          <span class="tooltip left-full ml-3 group-hover:opacity-100 group-hover:visible">设置</span>
        </router-link>

        <!-- 用户头像 -->
        <div class="relative mt-2" @click.stop="showUserMenu = !showUserMenu">
          <img
            v-if="userStore.user?.avatar"
            :src="userStore.user.avatar"
            class="w-10 h-10 rounded-full cursor-pointer ring-2 ring-transparent hover:ring-primary-500/50 transition-all duration-200"
          />
          <div
            v-else
            class="avatar cursor-pointer ring-2 ring-transparent hover:ring-primary-500/50 transition-all duration-200"
          >
            {{ userStore.user?.nickname?.[0] || 'U' }}
          </div>
          <!-- 在线状态 -->
          <span class="status-indicator status-online"></span>

          <!-- 用户下拉菜单 -->
          <Transition name="dropdown">
            <div
              v-if="showUserMenu"
              class="dropdown left-full bottom-0 ml-3 w-52"
            >
              <!-- 用户信息 -->
              <div class="px-4 py-3 border-b border-border dark:border-border-dark">
                <p class="font-medium text-text-primary dark:text-text-primary-dark truncate">
                  {{ userStore.user?.nickname }}
                </p>
                <p class="text-sm text-text-secondary truncate mt-0.5">
                  {{ userStore.user?.email }}
                </p>
              </div>

              <!-- 菜单项 -->
              <div class="py-1">
                <button class="dropdown-item w-full">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                  </svg>
                  个人资料
                </button>
                <button class="dropdown-item w-full">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
                  </svg>
                  账号安全
                </button>
              </div>

              <div class="divider"></div>

              <!-- 退出登录 -->
              <div class="py-1">
                <button
                  class="dropdown-item w-full text-danger hover:bg-red-50 dark:hover:bg-red-900/20"
                  @click="handleLogout"
                >
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
                  </svg>
                  退出登录
                </button>
              </div>
            </div>
          </Transition>
        </div>
      </div>
    </aside>

    <!-- 主内容区 -->
    <main class="flex-1 flex overflow-hidden bg-panel dark:bg-panel-dark">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore, useConversationStore, useMessageStore } from '@im/shared/stores'
import { initWebSocket, getWebSocket } from '@im/shared/socket'
import type { WSMessage, Message } from '@im/shared/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const conversationStore = useConversationStore()
const messageStore = useMessageStore()

const showUserMenu = ref(false)
const isDark = ref(false)
const totalUnread = computed(() => conversationStore.totalUnread)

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
}

// 更新用户在线状态
const updateUserOnlineStatus = (userId: string, online: boolean) => {
  console.log('[MainLayout] Updating online status:', { userId, online })
  // 遍历私聊会话，更新对方用户的在线状态
  conversationStore.conversations.forEach(conv => {
    // 只处理私聊会话
    if (conv.type === 'PRIVATE') {
      // 私聊会话的 targetId 是对方用户ID
      if (String(conv.targetId) === userId) {
        console.log('[MainLayout] Matched conversation:', conv.id, 'targetId:', conv.targetId)
        conversationStore.updateConversation(String(conv.id), { online })
      }
    }
  })
}

// 初始化主题
const initTheme = () => {
  const savedTheme = localStorage.getItem('theme')
  if (savedTheme === 'dark' || (!savedTheme && window.matchMedia('(prefers-color-scheme: dark)').matches)) {
    isDark.value = true
    document.documentElement.classList.add('dark')
  }
}

// 切换主题
const toggleTheme = () => {
  isDark.value = !isDark.value
  if (isDark.value) {
    document.documentElement.classList.add('dark')
    localStorage.setItem('theme', 'dark')
  } else {
    document.documentElement.classList.remove('dark')
    localStorage.setItem('theme', 'light')
  }
}

// 浏览器关闭/刷新时断开 WebSocket
const handleBeforeUnload = () => {
  const ws = getWebSocket()
  if (ws) {
    ws.disconnect()
  }
}

// 初始化 WebSocket
let unsubscribeMessage: (() => void) | null = null

onMounted(async () => {
  initTheme()

  if (userStore.token) {
    // 开发环境直接连接 WebSocket 服务器，生产环境使用相同域名
    const wsProtocol = location.protocol === 'https:' ? 'wss:' : 'ws:'
    const wsHost = import.meta.env.DEV
      ? 'localhost:8081'  // 开发环境直连 WebSocket 服务器
      : location.host     // 生产环境使用 Nginx 代理

    const ws = initWebSocket({
      url: `${wsProtocol}//${wsHost}/ws`,
      token: userStore.token,
    })
    ws.connect()

    // 注册全局消息处理器（使用 * 监听所有消息）
    unsubscribeMessage = ws.on('*', handleGlobalMessage)

    // 监听浏览器关闭事件
    window.addEventListener('beforeunload', handleBeforeUnload)

    // 获取会话列表
    await conversationStore.fetchConversations()
  }
})

// 点击外部关闭菜单
const handleClickOutside = (e: MouseEvent) => {
  showUserMenu.value = false
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
  // 取消全局消息订阅
  if (unsubscribeMessage) {
    unsubscribeMessage()
    unsubscribeMessage = null
  }
})

const handleLogout = async () => {
  await userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
/* 下拉菜单动画 */
.dropdown-enter-active,
.dropdown-leave-active {
  transition: all 0.2s ease;
}

.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: translateX(-8px);
}
</style>
