<template>
  <div class="flex w-full h-full">
    <!-- 会话列表面板 -->
    <div class="w-72 bg-white dark:bg-sidebar-light flex flex-col shrink-0 border-r border-border dark:border-border-dark">
      <!-- 搜索框 -->
      <div class="p-3">
        <div class="relative">
          <input
            v-model="searchKeyword"
            type="text"
            class="input input-search pr-8"
            placeholder="搜索会话"
          />
          <svg class="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
          <!-- 清除按钮 -->
          <button
            v-if="searchKeyword"
            class="absolute right-2 top-1/2 -translate-y-1/2 p-1 text-text-muted hover:text-text-secondary"
            @click="searchKeyword = ''"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>
      </div>

      <!-- 会话列表 -->
      <div class="flex-1 overflow-y-auto">
        <TransitionGroup name="list" tag="div">
          <div
            v-for="conversation in filteredConversations"
            :key="conversation.id"
            class="conversation-item"
            :class="{ 'conversation-item-active': currentConversation?.id === conversation.id }"
            @click="selectConversation(conversation)"
            @contextmenu.prevent="showContextMenu($event, conversation)"
          >
            <!-- 头像 -->
            <div class="relative shrink-0">
              <img
                v-if="conversation.avatar"
                :src="conversation.avatar"
                class="w-11 h-11 rounded-full object-cover"
              />
              <div v-else class="avatar avatar-lg">
                {{ conversation.name?.[0] || '?' }}
              </div>
              <!-- 在线状态（仅单聊显示） -->
              <span
                v-if="conversation.type === 'PRIVATE'"
                class="status-indicator"
                :class="conversation.online ? 'status-online' : 'status-offline'"
              ></span>
              <!-- 未读数量 -->
              <span
                v-if="conversation.unreadCount > 0 && !conversation.isMuted"
                class="badge"
              >
                {{ conversation.unreadCount > 99 ? '99+' : conversation.unreadCount }}
              </span>
              <!-- 静音时显示小红点 -->
              <span
                v-else-if="conversation.unreadCount > 0 && conversation.isMuted"
                class="badge-dot"
              ></span>
            </div>

            <!-- 会话信息 -->
            <div class="flex-1 min-w-0 ml-3">
              <div class="flex items-center justify-between">
                <span class="font-medium text-text-primary dark:text-text-primary-dark truncate text-sm">
                  {{ conversation.name }}
                </span>
                <span class="text-xs text-text-muted shrink-0 ml-2">
                  {{ formatTime(conversation.lastMessageTime) }}
                </span>
              </div>
              <div class="flex items-center mt-1">
                <!-- 消息预览 -->
                <p class="text-xs text-text-secondary truncate flex-1">
                  <span v-if="conversation.lastMessage?.senderName && conversation.type === 'GROUP'" class="text-text-muted">
                    {{ conversation.lastMessage.senderName }}:
                  </span>
                  {{ formatLastMessage(conversation.lastMessage) }}
                </p>
                <!-- 状态图标 -->
                <div class="flex items-center gap-1 ml-1 shrink-0">
                  <svg v-if="conversation.isPinned" class="w-3.5 h-3.5 text-text-muted" fill="currentColor" viewBox="0 0 20 20">
                    <path d="M5 5a2 2 0 012-2h6a2 2 0 012 2v2a2 2 0 01-2 2H7a2 2 0 01-2-2V5z" />
                  </svg>
                  <svg v-if="conversation.isMuted" class="w-3.5 h-3.5 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5.586 15H4a1 1 0 01-1-1v-4a1 1 0 011-1h1.586l4.707-4.707C10.923 3.663 12 4.109 12 5v14c0 .891-1.077 1.337-1.707.707L5.586 15z" />
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2" />
                  </svg>
                </div>
              </div>
            </div>
          </div>
        </TransitionGroup>

        <!-- 空状态 -->
        <div v-if="filteredConversations.length === 0" class="flex flex-col items-center justify-center h-64 text-text-muted">
          <svg class="w-16 h-16 mb-4 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
          </svg>
          <p class="text-sm">{{ searchKeyword ? '未找到匹配的会话' : '暂无会话' }}</p>
        </div>
      </div>
    </div>

    <!-- 聊天区域 -->
    <div class="flex-1 flex bg-chat dark:bg-chat-dark">
      <!-- 聊天主区域 -->
      <div class="flex-1 flex flex-col">
      <template v-if="currentConversation">
        <!-- 聊天头部 -->
        <header class="h-14 px-5 flex items-center justify-between bg-white dark:bg-sidebar-light border-b border-border dark:border-border-dark shrink-0">
          <div class="flex items-center gap-3">
            <h2 class="text-base font-medium text-text-primary dark:text-text-primary-dark">
              {{ currentConversation.name }}
            </h2>
            <span v-if="currentConversation.type === 'GROUP'" class="text-xs text-text-muted bg-panel dark:bg-sidebar px-2 py-0.5 rounded">
              {{ currentConversation.memberCount || 0 }}人
            </span>
          </div>
          <div class="flex items-center gap-1">
            <!-- 搜索消息 -->
            <button class="btn-icon" title="搜索消息">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
              </svg>
            </button>
            <!-- 群成员 -->
            <button
              v-if="currentConversation?.type === 'GROUP'"
              class="btn-icon"
              :class="{ 'text-primary-500': showMemberPanel }"
              title="群成员"
              @click="showMemberPanel = !showMemberPanel"
            >
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
              </svg>
            </button>
            <!-- 更多操作 -->
            <button class="btn-icon" title="更多" @click="showChatMenu = !showChatMenu">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 5v.01M12 12v.01M12 19v.01M12 6a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2z" />
              </svg>
            </button>
          </div>
        </header>

        <!-- 消息列表 -->
        <div ref="messageListRef" class="flex-1 overflow-y-auto px-5 py-4">
          <!-- 加载更多 -->
          <div v-if="hasMoreMessages" class="text-center mb-4">
            <button
              class="text-xs text-primary-500 hover:text-primary-600 px-3 py-1 rounded-full bg-white dark:bg-sidebar-light shadow-sm"
              @click="loadMoreMessages"
            >
              加载更多消息
            </button>
          </div>

          <!-- 消息列表 -->
          <TransitionGroup name="message" tag="div" class="space-y-4">
            <template v-for="(message, index) in messages" :key="message.id">
              <!-- 时间分割线 -->
              <div
                v-if="shouldShowTimeDivider(message, index)"
                class="flex items-center justify-center my-4"
              >
                <span class="text-xs text-text-muted bg-chat dark:bg-chat-dark px-3 py-1 rounded-full">
                  {{ formatMessageTime(message.sendTime) }}
                </span>
              </div>

              <!-- 消息项 -->
              <div
                class="flex gap-3"
                :class="{
                  'flex-row-reverse': message.senderId === userStore.user?.id,
                  'animate-slide-up': message.isNew
                }"
              >
                <!-- 头像 -->
                <div class="shrink-0">
                  <img
                    v-if="message.senderId === userStore.user?.id ? userStore.user?.avatar : message.senderAvatar"
                    :src="message.senderId === userStore.user?.id ? userStore.user?.avatar : message.senderAvatar"
                    class="w-9 h-9 rounded-full object-cover"
                  />
                  <div v-else class="avatar w-9 h-9 text-xs">
                    {{ (message.senderId === userStore.user?.id ? userStore.user?.nickname : message.senderName)?.[0] || '?' }}
                  </div>
                </div>

                <!-- 消息内容 -->
                <div class="max-w-[65%] min-w-0">
                  <!-- 发送者名称（群聊显示） -->
                  <div
                    v-if="message.senderId !== userStore.user?.id && currentConversation?.type === 'GROUP'"
                    class="text-xs text-text-muted mb-1"
                  >
                    {{ message.senderName }}
                  </div>

                  <!-- 消息气泡 -->
                  <div
                    class="message-bubble group"
                    :class="message.senderId === userStore.user?.id ? 'message-bubble-self' : 'message-bubble-other'"
                  >
                    <MessageContent :message="message" />

                    <!-- 消息操作菜单 -->
                    <div
                      class="absolute top-1/2 -translate-y-1/2 opacity-0 group-hover:opacity-100 transition-opacity flex items-center gap-1"
                      :class="message.senderId === userStore.user?.id ? 'right-full mr-2' : 'left-full ml-2'"
                    >
                      <button class="p-1 bg-white dark:bg-sidebar rounded shadow-sm hover:bg-gray-100 dark:hover:bg-sidebar-light" title="回复">
                        <svg class="w-4 h-4 text-text-secondary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 10h10a8 8 0 018 8v2M3 10l6 6m-6-6l6-6" />
                        </svg>
                      </button>
                      <button class="p-1 bg-white dark:bg-sidebar rounded shadow-sm hover:bg-gray-100 dark:hover:bg-sidebar-light" title="更多">
                        <svg class="w-4 h-4 text-text-secondary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 12h.01M12 12h.01M19 12h.01M6 12a1 1 0 11-2 0 1 1 0 012 0zm7 0a1 1 0 11-2 0 1 1 0 012 0zm7 0a1 1 0 11-2 0 1 1 0 012 0z" />
                        </svg>
                      </button>
                    </div>
                  </div>

                  <!-- 消息状态 -->
                  <div
                    v-if="message.senderId === userStore.user?.id"
                    class="message-status mt-1 justify-end"
                  >
                    <span v-if="message.status === 'SENDING'" class="text-text-muted">发送中...</span>
                    <span v-else-if="message.status === 'FAILED'" class="text-danger">发送失败</span>
                    <template v-else>
                      <!-- 已读标识 -->
                      <svg v-if="message.status === 'READ'" class="w-3.5 h-3.5 text-primary-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
                      </svg>
                      <svg v-else class="w-3.5 h-3.5 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
                      </svg>
                    </template>
                  </div>
                </div>
              </div>
            </template>
          </TransitionGroup>
        </div>

        <!-- 输入区域 -->
        <div class="bg-white dark:bg-sidebar-light border-t border-border dark:border-border-dark shrink-0">
          <!-- 工具栏 -->
          <div class="flex items-center px-4 py-2 border-b border-border dark:border-border-dark">
            <button class="toolbar-btn" title="表情">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M14.828 14.828a4 4 0 01-5.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
            </button>
            <button class="toolbar-btn" title="图片" @click="handleUploadImage">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
              </svg>
            </button>
            <button class="toolbar-btn" title="文件" @click="handleUploadFile">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15.172 7l-6.586 6.586a2 2 0 102.828 2.828l6.414-6.586a4 4 0 00-5.656-5.656l-6.415 6.585a6 6 0 108.486 8.486L20.5 13" />
              </svg>
            </button>
            <button class="toolbar-btn" title="代码片段">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4" />
              </svg>
            </button>
            <div class="flex-1"></div>
            <button class="toolbar-btn" title="截图">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12" />
              </svg>
            </button>
          </div>

          <!-- 输入框 -->
          <div class="p-3">
            <textarea
              ref="inputRef"
              v-model="inputMessage"
              class="w-full resize-none bg-transparent text-text-primary dark:text-text-primary-dark placeholder-text-muted focus:outline-none text-sm leading-relaxed"
              rows="3"
              placeholder="输入消息，按 Enter 发送，Shift+Enter 换行"
              @keydown="handleKeydown"
            ></textarea>

            <!-- 发送按钮区域 -->
            <div class="flex items-center justify-between mt-2">
              <div class="text-xs text-text-muted">
                {{ inputMessage.length }}/2000
              </div>
              <div class="flex items-center gap-2">
                <button
                  class="btn btn-primary px-5"
                  :disabled="!inputMessage.trim() || sending"
                  @click="sendMessage"
                >
                  <span v-if="sending">发送中...</span>
                  <span v-else>发送</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </template>

      <!-- 未选择会话 -->
      <div v-else class="flex-1 flex flex-col items-center justify-center">
        <div class="text-center">
          <div class="w-32 h-32 mx-auto mb-6 opacity-20">
            <svg fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
            </svg>
          </div>
          <h3 class="text-lg font-medium text-text-primary dark:text-text-primary-dark mb-2">选择一个会话开始聊天</h3>
          <p class="text-sm text-text-muted">或从联系人列表发起新的对话</p>
        </div>
      </div>
      </div>

      <!-- 群成员侧边栏 -->
      <div
        v-if="currentConversation?.type === 'GROUP' && showMemberPanel"
        class="w-60 bg-white dark:bg-sidebar-light border-l border-border dark:border-border-dark flex flex-col shrink-0"
      >
        <div class="h-14 px-4 flex items-center justify-between border-b border-border dark:border-border-dark shrink-0">
          <span class="font-medium text-text-primary dark:text-text-primary-dark text-sm">
            群成员 ({{ groupMembers.length }})
          </span>
          <button class="btn-icon" @click="showMemberPanel = false">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <!-- 群组操作按钮 -->
        <div class="px-4 py-3 border-b border-border dark:border-border-dark space-y-2">
          <!-- 邀请成员 - 所有成员可用 -->
          <button
            class="w-full flex items-center gap-2 px-3 py-2 text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark rounded-lg transition-colors"
            @click="openInviteModal"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
            </svg>
            邀请成员
          </button>
          <!-- 修改群名 - 管理员可用 -->
          <button
            v-if="isAdmin"
            class="w-full flex items-center gap-2 px-3 py-2 text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark rounded-lg transition-colors"
            @click="openEditGroupModal"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
            </svg>
            修改群名
          </button>
          <!-- 退出群组 - 非群主可用 -->
          <button
            v-if="myRole !== 'OWNER'"
            class="w-full flex items-center gap-2 px-3 py-2 text-sm text-warning hover:bg-warning/10 rounded-lg transition-colors"
            @click="handleLeaveGroup"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
            </svg>
            退出群组
          </button>
          <!-- 解散群组 - 管理员可用 -->
          <button
            v-if="isAdmin"
            class="w-full flex items-center gap-2 px-3 py-2 text-sm text-danger hover:bg-danger/10 rounded-lg transition-colors"
            @click="handleDissolveGroup"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
            </svg>
            解散群组
          </button>
        </div>

        <div class="flex-1 overflow-y-auto">
          <div
            v-for="member in groupMembers"
            :key="member.userId"
            class="flex items-center gap-3 px-4 py-2.5 hover:bg-bg-primary dark:hover:bg-bg-primary-dark cursor-pointer transition-colors"
            @click="showMemberMenu($event, member)"
          >
            <div class="relative shrink-0">
              <img
                v-if="member.avatar"
                :src="member.avatar"
                class="w-9 h-9 rounded-full object-cover"
              />
              <div v-else class="avatar w-9 h-9 text-xs">
                {{ member.nickname?.[0] || '?' }}
              </div>
              <span
                v-if="member.online"
                class="absolute bottom-0 right-0 w-2.5 h-2.5 bg-success rounded-full border-2 border-white dark:border-sidebar-light"
              ></span>
            </div>
            <div class="flex-1 min-w-0">
              <div class="flex items-center gap-1.5">
                <span class="text-sm text-text-primary dark:text-text-primary-dark truncate">
                  {{ member.nickname }}
                </span>
                <span v-if="member.role === 'OWNER'" class="text-xs text-warning px-1 py-0.5 bg-warning/10 rounded">
                  群主
                </span>
                <span v-else-if="member.role === 'ADMIN'" class="text-xs text-primary-500 px-1 py-0.5 bg-primary-500/10 rounded">
                  管理员
                </span>
              </div>
              <p v-if="member.groupNickname && member.groupNickname !== member.nickname" class="text-xs text-text-muted truncate">
                群昵称: {{ member.groupNickname }}
              </p>
            </div>
          </div>
          <div v-if="groupMembers.length === 0" class="text-center py-8 text-text-muted text-sm">
            暂无成员
          </div>
        </div>
      </div>

      <!-- 群成员操作菜单 -->
      <Teleport to="body">
        <div
          v-if="memberMenuVisible"
          class="fixed z-50"
          :style="{ left: memberMenuPosition.x + 'px', top: memberMenuPosition.y + 'px' }"
        >
          <div class="bg-white dark:bg-sidebar-light rounded-lg shadow-lg py-1 min-w-[120px] border border-border dark:border-border-dark">
            <button
              v-if="selectedMember?.userId !== userStore.user?.id"
              class="w-full px-4 py-2 text-left text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark"
              @click="startPrivateChat(selectedMember!)"
            >
              发送消息
            </button>
            <button
              v-if="selectedMember?.userId !== userStore.user?.id && !isFriend(selectedMember?.userId)"
              class="w-full px-4 py-2 text-left text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark"
              @click="addFriend(selectedMember!)"
            >
              添加好友
            </button>
            <button
              class="w-full px-4 py-2 text-left text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark"
              @click="viewProfile(selectedMember!)"
            >
              查看资料
            </button>
            <button
              v-if="selectedMember && canRemoveMember(selectedMember)"
              class="w-full px-4 py-2 text-left text-sm text-danger hover:bg-danger/10"
              @click="removeMember(selectedMember!)"
            >
              移出群组
            </button>
          </div>
        </div>
        <div v-if="memberMenuVisible" class="fixed inset-0 z-40" @click="memberMenuVisible = false"></div>
      </Teleport>

      <!-- 编辑群名弹窗 -->
      <Teleport to="body">
        <div v-if="showEditGroupModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50">
          <div class="bg-white dark:bg-sidebar-light rounded-lg shadow-xl w-80 p-5">
            <h3 class="text-lg font-medium text-text-primary dark:text-text-primary-dark mb-4">修改群名</h3>
            <input
              v-model="editGroupName"
              type="text"
              class="input w-full mb-4"
              placeholder="请输入群名"
              maxlength="30"
            />
            <div class="flex justify-end gap-2">
              <button class="btn btn-secondary" @click="showEditGroupModal = false">取消</button>
              <button class="btn btn-primary" @click="saveGroupName" :disabled="!editGroupName.trim()">保存</button>
            </div>
          </div>
        </div>
      </Teleport>

      <!-- 邀请成员弹窗 -->
      <Teleport to="body">
        <div v-if="showInviteModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50">
          <div class="bg-white dark:bg-sidebar-light rounded-lg shadow-xl w-80 p-5">
            <h3 class="text-lg font-medium text-text-primary dark:text-text-primary-dark mb-4">邀请成员</h3>
            <div class="max-h-60 overflow-y-auto space-y-2 mb-4">
              <div
                v-for="friend in availableFriendsToInvite"
                :key="friend.id"
                class="flex items-center gap-3 p-2 hover:bg-bg-primary dark:hover:bg-bg-primary-dark rounded-lg cursor-pointer"
                @click="selectedFriendsToInvite.includes(friend.id) ? selectedFriendsToInvite = selectedFriendsToInvite.filter(id => id !== friend.id) : selectedFriendsToInvite.push(friend.id)"
              >
                <input
                  type="checkbox"
                  :checked="selectedFriendsToInvite.includes(friend.id)"
                  class="w-4 h-4 rounded border-gray-300"
                />
                <img v-if="friend.avatar" :src="friend.avatar" class="w-8 h-8 rounded-full object-cover" />
                <div v-else class="avatar w-8 h-8 text-xs">{{ friend.nickname?.[0] || '?' }}</div>
                <span class="text-sm text-text-primary dark:text-text-primary-dark">{{ friend.nickname }}</span>
              </div>
              <div v-if="availableFriendsToInvite.length === 0" class="text-center text-text-muted text-sm py-4">
                没有可邀请的好友
              </div>
            </div>
            <div class="flex justify-end gap-2">
              <button class="btn btn-secondary" @click="showInviteModal = false">取消</button>
              <button
                class="btn btn-primary"
                @click="inviteMembers"
                :disabled="selectedFriendsToInvite.length === 0"
              >
                邀请 ({{ selectedFriendsToInvite.length }})
              </button>
            </div>
          </div>
        </div>
      </Teleport>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore, useConversationStore, useMessageStore } from '@im/shared/stores'
import { messageApi, conversationApi, groupApi, userApi } from '@im/shared/api'
import { getWebSocket } from '@im/shared/socket'
import type { Conversation, Message, WSMessage, GroupMember } from '@im/shared/types'
import MessageContent from '@/components/MessageContent.vue'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const conversationStore = useConversationStore()
const messageStore = useMessageStore()

const searchKeyword = ref('')
const inputMessage = ref('')
const messageListRef = ref<HTMLElement | null>(null)
const inputRef = ref<HTMLTextAreaElement | null>(null)
const sending = ref(false)
const showChatMenu = ref(false)
const hasMoreMessages = ref(true)

// 群成员侧边栏
const showMemberPanel = ref(true)
const groupMembers = ref<GroupMember[]>([])
const memberMenuVisible = ref(false)
const memberMenuPosition = ref({ x: 0, y: 0 })
const selectedMember = ref<GroupMember | null>(null)
const friendIds = ref<number[]>([])
const friends = ref<any[]>([])

// 群组管理
const isAdmin = ref(false)
const myRole = ref<string>('')
const showEditGroupModal = ref(false)
const showInviteModal = ref(false)
const editGroupName = ref('')
const selectedFriendsToInvite = ref<number[]>([])

const currentConversation = computed(() => conversationStore.currentConversation)
const messages = computed(() => {
  if (!currentConversation.value) return []
  return messageStore.getMessages(currentConversation.value.id)
})

const filteredConversations = computed(() => {
  const keyword = searchKeyword.value.toLowerCase()
  if (!keyword) return conversationStore.sortedConversations

  return conversationStore.sortedConversations.filter(conv =>
    conv.name.toLowerCase().includes(keyword)
  )
})

// 选择会话
const selectConversation = async (conversation: Conversation) => {
  conversationStore.setCurrentConversation(conversation)
  router.push(`/chat/${conversation.id}`)

  // 加载消息
  try {
    const msgList = await messageApi.getMessages(conversation.id, { limit: 50 })
    // 后端已按时间正序返回（旧消息在前，新消息在后）
    messageStore.setMessages(conversation.id, msgList)
    hasMoreMessages.value = msgList.length === 50
    scrollToBottom()

    // 标记会话已读
    if (msgList.length > 0) {
      const lastMsg = msgList[msgList.length - 1]
      await conversationApi.markAsRead(conversation.id, lastMsg.id)
      conversationStore.updateConversation(conversation.id, { unreadCount: 0 })
    }
  } catch (error) {
    console.error('Failed to load messages:', error)
  }
}

// 加载更多消息
const loadMoreMessages = async () => {
  if (!currentConversation.value || !hasMoreMessages.value) return

  const currentMessages = messages.value
  const oldestMessage = currentMessages[0]
  if (!oldestMessage) return

  try {
    const olderMessages = await messageApi.getMessages(currentConversation.value.id, {
      beforeMessageId: oldestMessage.id,
      limit: 50
    })

    if (olderMessages.length > 0) {
      // 后端已按时间正序返回，直接 prepend
      messageStore.prependMessages(currentConversation.value.id, olderMessages)
    }
    hasMoreMessages.value = olderMessages.length === 50
  } catch (error) {
    console.error('Failed to load more messages:', error)
  }
}

// 加载群成员
const loadGroupMembers = async (conversationId: number) => {
  try {
    const members = await conversationApi.getGroupMembers(conversationId)
    groupMembers.value = members
    checkMyRole()
  } catch (error) {
    console.error('Failed to load group members:', error)
    groupMembers.value = []
  }
}

// 加载好友列表用于判断是否是好友
const loadFriends = async () => {
  try {
    const friendList = await userApi.getFriends()
    friends.value = friendList
    friendIds.value = friendList.map((f: any) => f.id)
  } catch (error) {
    console.error('Failed to load friends:', error)
  }
}

// 判断是否是好友
const isFriend = (userId?: number) => {
  if (!userId) return false
  return friendIds.value.includes(userId)
}

// 显示成员菜单
const showMemberMenu = (event: MouseEvent, member: GroupMember) => {
  selectedMember.value = member
  memberMenuPosition.value = { x: event.clientX, y: event.clientY }
  memberMenuVisible.value = true
}

// 发起私聊
const startPrivateChat = async (member: GroupMember) => {
  memberMenuVisible.value = false
  try {
    const conversation = await conversationApi.createConversation({
      type: 'PRIVATE',
      targetUserId: member.userId
    })
    await conversationStore.fetchConversations()
    router.push(`/chat/${conversation.id}`)
  } catch (error: any) {
    alert(error.response?.data?.message || '创建私聊失败')
  }
}

// 添加好友
const addFriend = async (member: GroupMember) => {
  memberMenuVisible.value = false
  try {
    await userApi.sendFriendRequest(member.userId, '来自群聊的好友请求')
    alert('好友请求已发送')
    await loadFriends()
  } catch (error: any) {
    alert(error.response?.data?.message || '发送好友请求失败')
  }
}

// 查看资料
const viewProfile = (member: GroupMember) => {
  memberMenuVisible.value = false
  // TODO: 打开用户资料弹窗
  alert(`查看 ${member.nickname} 的资料`)
}

// 检查当前用户角色
const checkMyRole = () => {
  if (!currentConversation.value) return
  const me = groupMembers.value.find(m => m.userId === userStore.user?.id)
  myRole.value = me?.role || 'MEMBER'
  isAdmin.value = myRole.value === 'OWNER' || myRole.value === 'ADMIN'
}

// 判断是否可以移除成员
const canRemoveMember = (member: GroupMember) => {
  if (!isAdmin.value) return false
  if (member.userId === userStore.user?.id) return false
  // 管理员不能移除群主
  if (member.role === 'OWNER') return false
  // 管理员不能移除其他管理员，只有群主可以
  if (member.role === 'ADMIN' && myRole.value !== 'OWNER') return false
  return true
}

// 打开编辑群名弹窗
const openEditGroupModal = () => {
  editGroupName.value = currentConversation.value?.name || ''
  showEditGroupModal.value = true
}

// 保存群名
const saveGroupName = async () => {
  if (!currentConversation.value || !editGroupName.value.trim()) return
  try {
    await conversationApi.updateGroup(currentConversation.value.id, { name: editGroupName.value.trim() })
    conversationStore.updateConversation(currentConversation.value.id, { name: editGroupName.value.trim() })
    showEditGroupModal.value = false
    alert('群名修改成功')
  } catch (error: any) {
    alert(error.response?.data?.message || '修改群名失败')
  }
}

// 打开邀请成员弹窗
const openInviteModal = () => {
  selectedFriendsToInvite.value = []
  showInviteModal.value = true
}

// 获取可邀请的好友（排除已在群中的）
const availableFriendsToInvite = computed(() => {
  const memberUserIds = groupMembers.value.map(m => m.userId)
  return friends.value.filter(f => !memberUserIds.includes(f.id))
})

// 邀请成员
const inviteMembers = async () => {
  if (!currentConversation.value || selectedFriendsToInvite.value.length === 0) return
  try {
    await conversationApi.addGroupMembers(currentConversation.value.id, selectedFriendsToInvite.value)
    showInviteModal.value = false
    alert('邀请成功')
    await loadGroupMembers(currentConversation.value.id)
  } catch (error: any) {
    alert(error.response?.data?.message || '邀请失败')
  }
}

// 移除成员
const removeMember = async (member: GroupMember) => {
  memberMenuVisible.value = false
  if (!currentConversation.value) return
  if (!confirm(`确定要将 ${member.nickname} 移出群组吗？`)) return
  try {
    await conversationApi.removeGroupMember(currentConversation.value.id, member.userId)
    alert('已移除成员')
    await loadGroupMembers(currentConversation.value.id)
  } catch (error: any) {
    alert(error.response?.data?.message || '移除失败')
  }
}

// 退出群组
const handleLeaveGroup = async () => {
  if (!currentConversation.value) return
  if (!confirm('确定要退出该群组吗？')) return
  const convId = currentConversation.value.id
  try {
    await conversationApi.leaveGroup(convId)
    alert('已退出群组')
    conversationStore.removeConversation(convId)
    router.push('/chat')
  } catch (error: any) {
    alert(error.response?.data?.message || '退出失败')
  }
}

// 解散群组
const handleDissolveGroup = async () => {
  if (!currentConversation.value) return
  if (!confirm('确定要解散该群组吗？此操作不可恢复！')) return
  const convId = currentConversation.value.id
  try {
    await conversationApi.dissolveGroup(convId)
    alert('群组已解散')
    conversationStore.removeConversation(convId)
    router.push('/chat')
  } catch (error: any) {
    alert(error.response?.data?.message || '解散失败')
  }
}

// 发送消息
const sendMessage = async () => {
  if (!inputMessage.value.trim() || !currentConversation.value || sending.value) return

  const content = inputMessage.value.trim()
  inputMessage.value = ''
  sending.value = true

  try {
    const message = await messageApi.sendMessage({
      conversationId: currentConversation.value.id,
      type: 'TEXT',
      content,
    })

    messageStore.addMessage(currentConversation.value.id, { ...message, isNew: true })
    scrollToBottom()
  } catch (error) {
    console.error('Failed to send message:', error)
    inputMessage.value = content
  } finally {
    sending.value = false
  }
}

// 处理键盘事件
const handleKeydown = (e: KeyboardEvent) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

// 判断是否显示时间分割线
const shouldShowTimeDivider = (message: Message, index: number) => {
  if (index === 0) return true
  const prevMessage = messages.value[index - 1]
  if (!prevMessage) return false

  const curr = dayjs(message.sendTime)
  const prev = dayjs(prevMessage.sendTime)
  return curr.diff(prev, 'minute') > 5
}

// 格式化会话时间
const formatTime = (time: string) => {
  if (!time) return ''
  const date = dayjs(time)
  const today = dayjs().startOf('day')

  if (date.isSame(today, 'day')) {
    return date.format('HH:mm')
  } else if (date.isSame(today.subtract(1, 'day'), 'day')) {
    return '昨天'
  } else if (date.isAfter(today.subtract(7, 'day'))) {
    const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
    return weekdays[date.day()]
  } else {
    return date.format('MM/DD')
  }
}

// 格式化消息时间
const formatMessageTime = (time: string) => {
  if (!time) return ''
  const date = dayjs(time)
  const today = dayjs().startOf('day')

  if (date.isSame(today, 'day')) {
    return date.format('HH:mm')
  } else if (date.isSame(today.subtract(1, 'day'), 'day')) {
    return `昨天 ${date.format('HH:mm')}`
  } else if (date.isAfter(today.startOf('year'))) {
    return date.format('MM月DD日 HH:mm')
  } else {
    return date.format('YYYY年MM月DD日 HH:mm')
  }
}

// 格式化最后一条消息
const formatLastMessage = (message: any) => {
  if (!message) return '暂无消息'
  if (message.type === 'TEXT') return message.content
  if (message.type === 'IMAGE') return '[图片]'
  if (message.type === 'FILE') return '[文件]'
  if (message.type === 'CODE') return '[代码]'
  if (message.type === 'REVOKED') return '[消息已撤回]'
  return '[未知消息]'
}

// 上传图片
const handleUploadImage = () => {
  // TODO: 实现图片上传
}

// 上传文件
const handleUploadFile = () => {
  // TODO: 实现文件上传
}

// 右键菜单
const showContextMenu = (e: MouseEvent, conversation: Conversation) => {
  // TODO: 实现右键菜单
}

// 监听路由变化
watch(() => route.params.conversationId, async (id) => {
  if (id) {
    const conv = conversationStore.conversations.find(c => c.id === Number(id))
    if (conv) {
      await selectConversation(conv)
    }
  }
}, { immediate: true })

// 监听当前会话变化，加载群成员
watch(currentConversation, async (conv) => {
  if (conv?.type === 'GROUP') {
    await loadGroupMembers(conv.id)
  } else {
    groupMembers.value = []
  }
}, { immediate: true })

// WebSocket 消息处理函数 - 仅处理当前会话的显示和已读
const handleWebSocketMessage = (wsMessage: WSMessage) => {
  console.log('[Chat] Received MESSAGE:', wsMessage)
  // 后端推送的格式是 { data: { message, targetUserIds, conversationId } }
  const messageData = wsMessage.data as { message: Message; targetUserIds: string[]; conversationId: string }
  const message = messageData.message

  if (message) {
    const convId = String(message.conversationId)
    const senderId = String(message.senderId)
    const currentUserId = String(userStore.user?.id)
    const currentConvId = String(currentConversation.value?.id)

    const isCurrentConversation = currentConvId === convId
    const isOwnMessage = senderId === currentUserId

    // 只处理当前会话的消息
    if (isCurrentConversation) {
      scrollToBottom()
      // 当前会话打开时，自动标记已读（非自己发的消息）
      if (!isOwnMessage) {
        conversationApi.markAsRead(convId, message.id).catch(console.error)
        // 清除未读数
        conversationStore.updateConversation(convId, { unreadCount: 0 })
      }
    }
  }
}

// WebSocket 群组事件处理函数
const handleGroupEvent = (wsMessage: WSMessage) => {
  console.log('[Chat] Received GROUP_EVENT:', wsMessage)
  const eventData = wsMessage.data as {
    eventType: string
    conversationId: number
    data: any
    targetUserIds: number[]
  }

  const { eventType, conversationId, data } = eventData
  const currentConvId = currentConversation.value?.id

  switch (eventType) {
    case 'GROUP_UPDATED':
      // 群组信息更新 - 更新会话名称等
      if (data.group) {
        conversationStore.updateConversation(conversationId, {
          name: data.group.name,
          avatar: data.group.avatar
        })
      }
      break

    case 'GROUP_MEMBER_ADDED':
      // 检查自己是否是被添加的成员（使用字符串比较避免精度问题）
      const myId = String(userStore.user?.id)
      const addedUserIds = data.addedMembers?.map((m: any) => String(m.userId)) || []
      if (addedUserIds.includes(myId)) {
        // 自己被添加到群组 - 刷新会话列表以获取新群组
        console.log('[Chat] 您已被邀请加入群组')
        conversationStore.fetchConversations()
      } else {
        // 其他成员加入 - 刷新成员列表
        if (currentConvId === conversationId) {
          loadGroupMembers(conversationId)
        }
        // 刷新会话信息以更新群头像
        conversationStore.refreshConversation(conversationId)
      }
      break

    case 'GROUP_MEMBER_REMOVED':
      // 成员被移除（使用字符串比较避免精度问题）
      if (String(data.removedUserId) === String(userStore.user?.id)) {
        // 自己被移除 - 立即移除会话并跳转
        alert('您已被移出群组')
        conversationStore.removeConversation(conversationId)
        if (currentConvId === conversationId) {
          router.push('/chat')
        }
      } else {
        // 其他成员被移除 - 刷新成员列表和群头像
        if (currentConvId === conversationId) {
          loadGroupMembers(conversationId)
        }
        conversationStore.refreshConversation(conversationId)
      }
      break

    case 'GROUP_MEMBER_LEFT':
      // 成员主动退出（使用字符串比较避免精度问题）
      if (String(data.leftUserId) === String(userStore.user?.id)) {
        // 自己退出 - 这种情况一般不会收到推送，因为是自己操作的
      } else {
        // 其他成员退出 - 刷新成员列表和群头像
        if (currentConvId === conversationId) {
          loadGroupMembers(conversationId)
        }
        conversationStore.refreshConversation(conversationId)
      }
      break

    case 'GROUP_DISSOLVED':
      // 群组解散 - 立即移除会话
      alert(`群组「${data.groupName}」已被解散`)
      conversationStore.removeConversation(conversationId)
      if (currentConvId === conversationId) {
        router.push('/chat')
      }
      break
  }
}

// 注册 WebSocket 消息处理器
let unsubscribe: (() => void) | null = null
let unsubscribeGroup: (() => void) | null = null

const registerMessageHandler = () => {
  const ws = getWebSocket()
  console.log('[Chat] Registering MESSAGE handler, ws:', !!ws)
  if (ws) {
    unsubscribe = ws.on('MESSAGE', handleWebSocketMessage)
    unsubscribeGroup = ws.on('GROUP_EVENT', handleGroupEvent)
    return true
  }
  return false
}

// 监听 WebSocket 消息 - 使用延时确保父组件已初始化 WebSocket
onMounted(() => {
  // 加载好友列表（用于判断群成员是否是好友）
  loadFriends()

  // 尝试立即注册
  if (!registerMessageHandler()) {
    // 如果 WebSocket 还没准备好，延时重试
    const timer = setInterval(() => {
      if (registerMessageHandler()) {
        clearInterval(timer)
      }
    }, 100)
    // 最多等待 5 秒
    setTimeout(() => clearInterval(timer), 5000)
  }
})

// 组件卸载时取消订阅
onUnmounted(() => {
  if (unsubscribe) {
    unsubscribe()
    unsubscribe = null
  }
  if (unsubscribeGroup) {
    unsubscribeGroup()
    unsubscribeGroup = null
  }
})
</script>

<style scoped>
/* 列表动画 */
.list-enter-active,
.list-leave-active {
  transition: all 0.3s ease;
}

.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

/* 消息动画 */
.message-enter-active,
.message-leave-active {
  transition: all 0.3s ease;
}

.message-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.message-leave-to {
  opacity: 0;
}
</style>
