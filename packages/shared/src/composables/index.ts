import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useWebSocket, type MessageHandler } from '../socket'
import { useUserStore, useConversationStore, useMessageStore } from '../stores'
import { messageApi } from '../api/message'
import type { Message, WSMessage, WSMessageType } from '../types'

// WebSocket 消息处理 composable
export const useSocketMessage = () => {
  const { client, connected } = useWebSocket()
  const conversationStore = useConversationStore()
  const messageStore = useMessageStore()

  const setupMessageHandlers = () => {
    if (!client.value) return

    // 处理新消息
    client.value.on('MESSAGE', (wsMessage: WSMessage<Message>) => {
      const message = wsMessage.data
      messageStore.addMessage(message.conversationId, message)

      // 更新会话最后消息
      conversationStore.updateConversation(message.conversationId, {
        lastMessage: message,
        lastMessageTime: message.sendTime,
        unreadCount: (conversationStore.conversations.find(c => c.id === message.conversationId)?.unreadCount || 0) + 1
      })
    })

    // 处理消息撤回
    client.value.on('REVOKE', (wsMessage: WSMessage<{ messageId: number; conversationId: number }>) => {
      const { messageId, conversationId } = wsMessage.data
      messageStore.updateMessage(conversationId, messageId, { status: 'REVOKED' as any })
    })

    // 处理已读回执
    client.value.on('READ', (wsMessage: WSMessage<{ conversationId: number; userId: number; messageId: number }>) => {
      // 更新消息已读状态
    })

    // 处理用户上线
    client.value.on('ONLINE', (wsMessage: WSMessage<{ userId: number }>) => {
      // 更新用户在线状态
    })

    // 处理用户下线
    client.value.on('OFFLINE', (wsMessage: WSMessage<{ userId: number }>) => {
      // 更新用户离线状态
    })
  }

  return {
    connected,
    setupMessageHandlers
  }
}

// 消息发送 composable
export const useSendMessage = (conversationId: number) => {
  const { client } = useWebSocket()
  const messageStore = useMessageStore()
  const sending = ref(false)

  const sendTextMessage = async (content: string) => {
    if (!content.trim() || sending.value) return

    sending.value = true
    try {
      const message = await messageApi.sendMessage({
        conversationId,
        type: 'TEXT',
        content
      })
      messageStore.addMessage(conversationId, message)
      return message
    } finally {
      sending.value = false
    }
  }

  const sendCodeMessage = async (language: string, code: string, title?: string) => {
    if (!code.trim() || sending.value) return

    sending.value = true
    try {
      const message = await messageApi.sendCode({
        conversationId,
        language,
        code,
        title
      })
      messageStore.addMessage(conversationId, message)
      return message
    } finally {
      sending.value = false
    }
  }

  return {
    sending,
    sendTextMessage,
    sendCodeMessage
  }
}

// 消息加载 composable
export const useLoadMessages = (conversationId: number) => {
  const messageStore = useMessageStore()
  const loading = ref(false)
  const hasMore = ref(true)

  const messages = computed(() => messageStore.getMessages(conversationId))

  const loadMessages = async (beforeId?: number, limit = 50) => {
    if (loading.value || !hasMore.value) return

    loading.value = true
    try {
      const newMessages = await messageApi.getMessages(conversationId, beforeId, limit)
      if (beforeId) {
        messageStore.prependMessages(conversationId, newMessages)
      } else {
        messageStore.setMessages(conversationId, newMessages)
      }
      hasMore.value = newMessages.length === limit
    } finally {
      loading.value = false
    }
  }

  const loadMore = async () => {
    const msgs = messages.value
    if (msgs.length === 0) return
    await loadMessages(msgs[0].id)
  }

  return {
    messages,
    loading,
    hasMore,
    loadMessages,
    loadMore
  }
}

// 打字状态 composable
export const useTypingStatus = (conversationId: number) => {
  const { client } = useWebSocket()
  const typingUsers = ref<number[]>([])
  let typingTimer: number | null = null

  const sendTyping = () => {
    client.value?.send('TYPING', { conversationId })
  }

  onMounted(() => {
    client.value?.on('TYPING', (wsMessage: WSMessage<{ conversationId: number; userId: number }>) => {
      if (wsMessage.data.conversationId !== conversationId) return

      const userId = wsMessage.data.userId
      if (!typingUsers.value.includes(userId)) {
        typingUsers.value.push(userId)
      }

      // 3秒后清除打字状态
      if (typingTimer) clearTimeout(typingTimer)
      typingTimer = window.setTimeout(() => {
        typingUsers.value = typingUsers.value.filter(id => id !== userId)
      }, 3000)
    })
  })

  onUnmounted(() => {
    if (typingTimer) clearTimeout(typingTimer)
  })

  return {
    typingUsers,
    sendTyping
  }
}

// 在线状态 composable
export const useOnlineStatus = () => {
  const onlineUsers = ref<Set<number>>(new Set())
  const { client } = useWebSocket()

  const isOnline = (userId: number) => onlineUsers.value.has(userId)

  onMounted(() => {
    client.value?.on('ONLINE', (wsMessage: WSMessage<{ userId: number }>) => {
      onlineUsers.value.add(wsMessage.data.userId)
    })

    client.value?.on('OFFLINE', (wsMessage: WSMessage<{ userId: number }>) => {
      onlineUsers.value.delete(wsMessage.data.userId)
    })
  })

  return {
    onlineUsers,
    isOnline
  }
}

// 被踢下线处理 composable
export const useKickedHandler = (onKicked: (message: string) => void) => {
  const { client } = useWebSocket()
  const kicked = ref(false)

  onMounted(() => {
    client.value?.on('KICKED', (wsMessage: WSMessage<string>) => {
      kicked.value = true
      onKicked(wsMessage.data || '您的账号在其他设备登录，您已被迫下线')
    })
  })

  return {
    kicked
  }
}
