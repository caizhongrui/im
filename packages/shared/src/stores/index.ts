import { defineStore } from 'pinia'
import { ref, shallowRef, computed } from 'vue'
import type { User, Conversation, Message, Group } from '../types'
import { userApi } from '../api/user'
import { conversationApi } from '../api/conversation'
import { groupApi } from '../api/group'
import { getWebSocket } from '../socket'
import { closeDatabase } from '../db'

// 用户状态管理
export const useUserStore = defineStore('user', () => {
  const user = ref<User | null>(null)
  const token = ref<string | null>(localStorage.getItem('access_token'))
  const isLoggedIn = computed(() => !!token.value && !!user.value)

  const setToken = (accessToken: string, refreshToken?: string) => {
    token.value = accessToken
    localStorage.setItem('access_token', accessToken)
    if (refreshToken) {
      localStorage.setItem('refresh_token', refreshToken)
    }
  }

  const clearToken = () => {
    token.value = null
    localStorage.removeItem('access_token')
    localStorage.removeItem('refresh_token')
  }

  const setUser = (userData: User) => {
    user.value = userData
  }

  const fetchCurrentUser = async () => {
    try {
      const userData = await userApi.getCurrentUser()
      setUser(userData)
      return userData
    } catch (error) {
      clearToken()
      throw error
    }
  }

  const logout = async () => {
    try {
      // 断开 WebSocket 连接
      const ws = getWebSocket()
      if (ws) {
        ws.disconnect()
      }
      // 关闭本地数据库
      await closeDatabase()
      await userApi.logout()
    } finally {
      user.value = null
      clearToken()
      // 重置其他 store 的状态
      const conversationStore = useConversationStore()
      const messageStore = useMessageStore()
      const contactStore = useContactStore()
      conversationStore.$reset()
      messageStore.$reset()
      contactStore.$reset()
    }
  }

  return {
    user,
    token,
    isLoggedIn,
    setToken,
    clearToken,
    setUser,
    fetchCurrentUser,
    logout
  }
})

// 会话状态管理
export const useConversationStore = defineStore('conversation', () => {
  // 使用 shallowRef 避免深度响应式追踪，提升性能
  const conversations = shallowRef<Conversation[]>([])
  const currentConversation = shallowRef<Conversation | null>(null)
  const loading = ref(false)

  const sortedConversations = computed(() => {
    return [...conversations.value].sort((a, b) => {
      // 置顶优先
      if (a.isPinned !== b.isPinned) {
        return a.isPinned ? -1 : 1
      }
      // 按最后消息时间排序
      return new Date(b.lastMessageTime).getTime() - new Date(a.lastMessageTime).getTime()
    })
  })

  const totalUnread = computed(() => {
    return conversations.value.reduce((sum, conv) => sum + (conv.isMuted ? 0 : conv.unreadCount), 0)
  })

  const fetchConversations = async () => {
    loading.value = true
    try {
      conversations.value = await conversationApi.getConversations()
    } finally {
      loading.value = false
    }
  }

  const setCurrentConversation = (conversation: Conversation | null) => {
    currentConversation.value = conversation
  }

  const updateConversation = (id: number | string, updates: Partial<Conversation>) => {
    // 使用字符串比较避免大数精度问题
    const idStr = String(id)
    const index = conversations.value.findIndex(c => String(c.id) === idStr)
    if (index !== -1) {
      // 创建新数组以触发 shallowRef 更新
      const updated = { ...conversations.value[index], ...updates }
      const newConversations = [...conversations.value]
      newConversations[index] = updated
      conversations.value = newConversations
      // 同时更新 currentConversation 如果是当前会话
      if (currentConversation.value && String(currentConversation.value.id) === idStr) {
        currentConversation.value = updated
      }
    }
  }

  const addConversation = (conversation: Conversation) => {
    const exists = conversations.value.find(c => c.id === conversation.id)
    if (!exists) {
      // 创建新数组以触发 shallowRef 更新
      conversations.value = [conversation, ...conversations.value]
    }
  }

  const removeConversation = (id: number | string) => {
    const idStr = String(id)
    conversations.value = conversations.value.filter(c => String(c.id) !== idStr)
    if (currentConversation.value && String(currentConversation.value.id) === idStr) {
      currentConversation.value = null
    }
  }

  // 重置状态（退出登录时调用）
  const $reset = () => {
    conversations.value = []
    currentConversation.value = null
    loading.value = false
  }

  // 获取或创建私聊会话
  const getOrCreatePrivateConversation = async (targetUserId: number): Promise<Conversation> => {
    const conversation = await conversationApi.getOrCreatePrivateConversation(targetUserId)
    addConversation(conversation)
    return conversation
  }

  // 获取群聊会话
  const getGroupConversation = async (groupId: number): Promise<Conversation | null> => {
    // 先从本地查找
    const local = conversations.value.find(c => c.type === 'GROUP' && c.targetId === groupId)
    if (local) return local

    // 如果本地没有，尝试从服务器获取
    try {
      const conv = await conversationApi.getConversation(groupId)
      addConversation(conv)
      return conv
    } catch {
      return null
    }
  }

  // 刷新单个会话信息（用于群成员变化时更新群头像等）
  const refreshConversation = async (conversationId: number | string) => {
    try {
      const conv = await conversationApi.getConversation(Number(conversationId))
      updateConversation(conversationId, conv)
    } catch (e) {
      console.error('Failed to refresh conversation:', e)
    }
  }

  return {
    conversations,
    currentConversation,
    loading,
    sortedConversations,
    totalUnread,
    fetchConversations,
    setCurrentConversation,
    updateConversation,
    addConversation,
    removeConversation,
    getOrCreatePrivateConversation,
    getGroupConversation,
    refreshConversation,
    $reset
  }
})

// 消息状态管理
export const useMessageStore = defineStore('message', () => {
  // 使用 shallowRef 避免深度响应式追踪，提升性能
  // 使用字符串作为 key 避免大数精度问题
  const messagesMap = shallowRef<Map<string, Message[]>>(new Map())
  const loading = ref(false)
  const hasMore = shallowRef<Map<string, boolean>>(new Map())

  const getMessages = (conversationId: number | string): Message[] => {
    return messagesMap.value.get(String(conversationId)) || []
  }

  const setMessages = (conversationId: number | string, messages: Message[]) => {
    const convIdStr = String(conversationId)
    // 创建新 Map 以触发 Vue 响应式更新
    const newMap = new Map(messagesMap.value)
    newMap.set(convIdStr, messages)
    messagesMap.value = newMap
  }

  const addMessage = (conversationId: number | string, message: Message) => {
    const convIdStr = String(conversationId)
    const messages = getMessages(convIdStr)
    // 使用字符串比较 ID
    const exists = messages.find(m => String(m.id) === String(message.id))
    if (!exists) {
      // 创建新数组以触发 Vue 响应式更新
      setMessages(convIdStr, [...messages, message])
    }
  }

  const prependMessages = (conversationId: number | string, newMessages: Message[]) => {
    const convIdStr = String(conversationId)
    const messages = getMessages(convIdStr)
    const filtered = newMessages.filter(m => !messages.find(em => String(em.id) === String(m.id)))
    setMessages(convIdStr, [...filtered, ...messages])
  }

  const updateMessage = (conversationId: number | string, messageId: number | string, updates: Partial<Message>) => {
    const convIdStr = String(conversationId)
    const msgIdStr = String(messageId)
    const messages = getMessages(convIdStr)
    const index = messages.findIndex(m => String(m.id) === msgIdStr)
    if (index !== -1) {
      // 创建新数组以触发 Vue 响应式更新
      const newMessages = [...messages]
      newMessages[index] = { ...messages[index], ...updates }
      setMessages(convIdStr, newMessages)
    }
  }

  const removeMessage = (conversationId: number | string, messageId: number | string) => {
    const convIdStr = String(conversationId)
    const msgIdStr = String(messageId)
    const messages = getMessages(convIdStr)
    setMessages(convIdStr, messages.filter(m => String(m.id) !== msgIdStr))
  }

  // 替换消息（用于乐观更新后用服务器返回的消息替换临时消息，避免闪烁）
  const replaceMessage = (conversationId: number | string, oldMessageId: number | string, newMessage: Message) => {
    const convIdStr = String(conversationId)
    const oldMsgIdStr = String(oldMessageId)
    const messages = getMessages(convIdStr)
    const index = messages.findIndex(m => String(m.id) === oldMsgIdStr)
    if (index !== -1) {
      // 直接替换，单次更新避免闪烁
      const newMessages = [...messages]
      newMessages[index] = newMessage
      setMessages(convIdStr, newMessages)
    }
  }

  const clearMessages = (conversationId: number | string) => {
    const convIdStr = String(conversationId)
    // 创建新 Map 以触发 Vue 响应式更新
    const newMap = new Map(messagesMap.value)
    newMap.delete(convIdStr)
    messagesMap.value = newMap

    const newHasMore = new Map(hasMore.value)
    newHasMore.delete(convIdStr)
    hasMore.value = newHasMore
  }

  // 重置状态（退出登录时调用）
  const $reset = () => {
    messagesMap.value = new Map()
    loading.value = false
    hasMore.value = new Map()
  }

  return {
    messagesMap,
    loading,
    hasMore,
    getMessages,
    setMessages,
    addMessage,
    prependMessages,
    updateMessage,
    removeMessage,
    replaceMessage,
    clearMessages,
    $reset
  }
})

// 联系人状态管理（好友和群组）
export const useContactStore = defineStore('contact', () => {
  // 使用 shallowRef 避免深度响应式追踪，提升性能
  const friends = shallowRef<User[]>([])
  const groups = shallowRef<Group[]>([])
  const friendRequests = shallowRef<User[]>([])
  const loading = ref(false)

  const fetchFriends = async () => {
    loading.value = true
    try {
      friends.value = await userApi.getFriends()
    } catch (error) {
      console.error('Failed to fetch friends:', error)
      // 暂时使用空数组，后端 API 可能尚未实现
      friends.value = []
    } finally {
      loading.value = false
    }
  }

  const fetchGroups = async () => {
    loading.value = true
    try {
      groups.value = await groupApi.getMyGroups()
    } catch (error) {
      console.error('Failed to fetch groups:', error)
      groups.value = []
    } finally {
      loading.value = false
    }
  }

  const fetchFriendRequests = async () => {
    try {
      friendRequests.value = await userApi.getFriendRequests()
    } catch (error) {
      console.error('Failed to fetch friend requests:', error)
      friendRequests.value = []
    }
  }

  const addFriend = (friend: User) => {
    const exists = friends.value.find(f => f.id === friend.id)
    if (!exists) {
      // 创建新数组以触发 shallowRef 更新
      friends.value = [...friends.value, friend]
    }
  }

  const removeFriend = (userId: number) => {
    friends.value = friends.value.filter(f => f.id !== userId)
  }

  const addGroup = (group: Group) => {
    const exists = groups.value.find(g => g.id === group.id)
    if (!exists) {
      // 创建新数组以触发 shallowRef 更新
      groups.value = [...groups.value, group]
    }
  }

  const removeGroup = (groupId: number) => {
    groups.value = groups.value.filter(g => g.id !== groupId)
  }

  // 重置状态（退出登录时调用）
  const $reset = () => {
    friends.value = []
    groups.value = []
    friendRequests.value = []
    loading.value = false
  }

  return {
    friends,
    groups,
    friendRequests,
    loading,
    fetchFriends,
    fetchGroups,
    fetchFriendRequests,
    addFriend,
    removeFriend,
    addGroup,
    removeGroup,
    $reset
  }
})
