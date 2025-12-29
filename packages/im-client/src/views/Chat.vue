<template>
  <div class="flex w-full h-full">
    <!-- 会话列表面板 -->
    <div :class="['bg-bg-secondary dark:bg-sidebar-light flex flex-col shrink-0 border-r border-border dark:border-border-dark', isMinimal ? 'w-56' : isCompact ? 'w-64' : 'w-[280px]']">
      <!-- 搜索框 -->
      <div class="px-3 py-3 relative">
        <div class="relative">
          <input
            v-model="searchKeyword"
            type="text"
            class="input input-search pr-8 h-9 text-sm"
            placeholder="搜索聊天记录"
            @focus="showSearchDropdown = true"
          />
          <svg class="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-text-muted pointer-events-none" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
          <!-- 清除按钮 -->
          <button
            v-if="searchKeyword"
            class="absolute right-2 top-1/2 -translate-y-1/2 p-1 text-text-muted hover:text-text-secondary transition-colors"
            @click="clearSearch"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <!-- 搜索结果下拉框 -->
        <Transition name="fade">
          <div
            v-if="showSearchDropdown && searchKeyword.trim()"
            class="absolute left-3 right-3 top-full mt-1 bg-white dark:bg-sidebar rounded-xl shadow-xl border border-border dark:border-border-dark z-50 max-h-[400px] overflow-hidden flex flex-col"
            @click.stop
          >
            <!-- 搜索中 -->
            <div v-if="isSearching" class="p-4 flex items-center justify-center gap-2 text-text-muted">
              <div class="w-4 h-4 border-2 border-primary-500 border-t-transparent rounded-full animate-spin"></div>
              <span class="text-sm">搜索中...</span>
            </div>

            <!-- 搜索结果列表 -->
            <div v-else-if="searchResultsList.length > 0" class="overflow-y-auto">
              <div
                v-for="result in searchResultsList"
                :key="result.conversationId"
                class="px-4 py-3 hover:bg-panel dark:hover:bg-sidebar-light cursor-pointer border-b border-border/50 dark:border-border-dark/50 last:border-b-0"
                @mousedown.prevent.stop="goToSearchResult(result)"
              >
                <div class="flex items-center gap-3">
                  <Avatar
                    :src="result.avatar"
                    :name="result.name"
                    size="sm"
                  />
                  <div class="flex-1 min-w-0">
                    <div class="flex items-center justify-between gap-2">
                      <span class="text-sm font-medium text-text-primary dark:text-text-primary-dark truncate">{{ result.name }}</span>
                      <span v-if="result.count > 0" class="text-xs text-primary-500 shrink-0">{{ result.count }}条匹配</span>
                      <span v-else class="text-xs text-text-muted shrink-0">{{ result.preview }}</span>
                    </div>
                    <p v-if="result.count > 0" class="text-xs text-text-secondary truncate mt-0.5">{{ result.preview }}</p>
                  </div>
                </div>
              </div>
            </div>

            <!-- 无结果 -->
            <div v-else class="p-6 text-center text-text-muted">
              <svg class="w-10 h-10 mx-auto mb-2 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
              </svg>
              <p class="text-sm">未找到相关会话或消息</p>
            </div>

            <!-- 关闭提示 -->
            <div class="px-4 py-2 bg-panel/50 dark:bg-sidebar-light/50 border-t border-border dark:border-border-dark text-xs text-text-muted text-center">
              按 ESC 关闭
            </div>
          </div>
        </Transition>
      </div>

      <!-- 点击外部关闭搜索下拉框的遮罩 -->
      <div
        v-if="showSearchDropdown && searchKeyword.trim()"
        class="fixed inset-0 z-40"
        @click="showSearchDropdown = false"
      ></div>

      <!-- 会话列表 -->
      <div class="flex-1 overflow-y-auto relative z-30">
        <!-- 会话数量较少时使用动画，较多时禁用以提升性能 -->
        <component :is="conversationStore.sortedConversations.length < 50 ? 'TransitionGroup' : 'div'" name="list" tag="div">
          <div
            v-for="conversation in conversationStore.sortedConversations"
            :key="conversation.id"
            :class="['conversation-item', { 'conversation-item-active': currentConversation?.id === conversation.id, 'conversation-item-compact': isCompact, 'conversation-item-minimal': isMinimal }]"
            @click="selectConversation(conversation)"
            @contextmenu.prevent="showContextMenu($event, conversation)"
          >
            <!-- 头像 -->
            <div class="relative shrink-0">
              <!-- 群聊使用组合头像 -->
              <GroupAvatar
                v-if="conversation.type === 'GROUP' && conversation.memberAvatars?.length"
                :avatars="conversation.memberAvatars"
                :name="conversation.name"
                :size="isMinimal ? 'sm' : isCompact ? 'md' : 'lg'"
              />
              <!-- 私聊或无成员头像时使用普通头像 -->
              <Avatar
                v-else
                :src="conversation.avatar"
                :name="conversation.name"
                :size="isMinimal ? 'sm' : isCompact ? 'md' : 'lg'"
              />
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
            <div class="flex-1 min-w-0 ml-3 overflow-hidden">
              <div class="flex items-center justify-between gap-2">
                <span class="font-medium text-text-primary dark:text-text-primary-dark truncate text-sm flex-1 min-w-0">
                  {{ conversation.name }}
                </span>
                <span class="text-xs text-text-muted shrink-0 whitespace-nowrap">
                  {{ formatTime(conversation.lastMessageTime) }}
                </span>
              </div>
              <div class="flex items-center mt-1">
                <!-- 消息预览 -->
                <p class="text-xs text-text-secondary truncate flex-1 min-w-0">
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
        </component>

        <!-- 空状态 -->
        <div v-if="conversationStore.sortedConversations.length === 0" class="flex flex-col items-center justify-center h-64 text-text-muted">
          <svg class="w-16 h-16 mb-4 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
          </svg>
          <p class="text-sm">暂无会话</p>
        </div>
      </div>
    </div>

    <!-- 聊天区域 -->
    <div class="flex-1 flex chat-bg min-w-0">
      <!-- 聊天主区域 -->
      <div class="flex-1 flex flex-col min-w-0">
      <template v-if="currentConversation">
        <!-- 聊天头部 -->
        <header class="bg-white/80 dark:bg-sidebar-light/80 backdrop-blur-sm border-b border-border dark:border-border-dark shrink-0">
          <div class="h-[56px] px-5 flex items-center justify-between">
            <div class="flex items-center gap-3">
              <h2 class="text-[15px] font-semibold text-text-primary dark:text-text-primary-dark">
                {{ currentConversation.name }}
              </h2>
              <span v-if="currentConversation.type === 'GROUP'" class="text-xs text-text-muted bg-bg-tertiary dark:bg-sidebar px-2 py-0.5 rounded-full font-medium">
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
              <div class="relative">
                <button class="btn-icon" title="更多" @click="showChatMenu = !showChatMenu">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 5v.01M12 12v.01M12 19v.01M12 6a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2z" />
                  </svg>
                </button>
                <!-- 更多操作下拉菜单 -->
                <div
                  v-if="showChatMenu"
                  class="absolute right-0 top-full mt-1 z-50 bg-white dark:bg-sidebar-light rounded-lg shadow-lg py-1 min-w-[140px] border border-border dark:border-border-dark"
                >
                  <!-- 群聊专属操作 -->
                  <template v-if="currentConversation?.type === 'GROUP'">
                    <!-- 群公告 -->
                    <button
                      class="w-full px-4 py-2 text-left text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark flex items-center gap-2"
                      @click="showChatMenu = false; openAnnouncementModal()"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5.882V19.24a1.76 1.76 0 01-3.417.592l-2.147-6.15M18 13a3 3 0 100-6M5.436 13.683A4.001 4.001 0 017 6h1.832c4.1 0 7.625-1.234 9.168-3v14c-1.543-1.766-5.067-3-9.168-3H7a3.988 3.988 0 01-1.564-.317z" />
                      </svg>
                      群公告
                    </button>
                    <!-- 邀请成员 -->
                    <button
                      class="w-full px-4 py-2 text-left text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark flex items-center gap-2"
                      @click="showChatMenu = false; openInviteModal()"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
                      </svg>
                      邀请成员
                    </button>
                    <!-- 修改群名 - 管理员可用 -->
                    <button
                      v-if="isAdmin"
                      class="w-full px-4 py-2 text-left text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark flex items-center gap-2"
                      @click="showChatMenu = false; openEditGroupModal()"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                      </svg>
                      修改群名
                    </button>
                    <div class="h-px bg-border dark:bg-border-dark my-1"></div>
                    <!-- 退出群组 - 非群主可用 -->
                    <button
                      v-if="myRole !== 'OWNER'"
                      class="w-full px-4 py-2 text-left text-sm text-warning hover:bg-warning/10 flex items-center gap-2"
                      @click="showChatMenu = false; handleLeaveGroup()"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
                      </svg>
                      退出群组
                    </button>
                    <!-- 解散群组 - 管理员可用 -->
                    <button
                      v-if="isAdmin"
                      class="w-full px-4 py-2 text-left text-sm text-danger hover:bg-danger/10 flex items-center gap-2"
                      @click="showChatMenu = false; handleDissolveGroup()"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                      </svg>
                      解散群组
                    </button>
                  </template>
                </div>
                <div v-if="showChatMenu" class="fixed inset-0 z-40" @click="showChatMenu = false"></div>
              </div>
            </div>
          </div>
        </header>

        <!-- 消息列表 -->
        <div ref="messageListRef" class="flex-1 overflow-y-auto px-5 py-4" @scroll="handleScroll">
          <!-- 加载更多 -->
          <div v-if="hasMoreMessages" class="text-center mb-4">
            <button
              class="text-xs text-primary-500 hover:text-primary-600 px-3 py-1 rounded-full bg-white dark:bg-sidebar-light shadow-sm"
              @click="loadMoreMessages"
            >
              加载更多消息
            </button>
          </div>

          <!-- 虚拟滚动模式：消息数量超过200时启用 -->
          <DynamicScroller
            v-if="messages.length >= 200"
            :items="messagesWithDividers"
            :min-item-size="60"
            key-field="id"
            class="message-virtual-scroller"
          >
            <template #default="{ item, index, active }">
              <DynamicScrollerItem
                :item="item"
                :active="active"
                :size-dependencies="[item.content, item.type]"
                :data-index="index"
              >
                <!-- 时间分割线 -->
                <div v-if="item._isDivider" class="flex items-center justify-center my-4">
                  <span class="text-xs text-text-muted bg-chat dark:bg-chat-dark px-3 py-1 rounded-full">
                    {{ item._dividerText }}
                  </span>
                </div>
                <!-- 消息项 -->
                <div
                  v-else
                  class="flex items-start gap-2 mb-4"
                  :class="{
                    'message-highlight': String(highlightedMessageId) === String(item.id),
                    'cursor-pointer hover:bg-gray-50 dark:hover:bg-gray-800/30 -mx-2 px-2 py-1 rounded-lg': isMultiSelectMode
                  }"
                  :data-message-id="item.id"
                  @click="isMultiSelectMode && toggleMessageSelection(item)"
                >
                  <!-- 多选复选框 - 始终在最左侧 -->
                  <div v-if="isMultiSelectMode" class="flex items-center shrink-0 pt-2">
                    <div
                      class="w-5 h-5 border-2 rounded-full flex items-center justify-center cursor-pointer transition-all"
                      :class="isMessageSelected(item) ? 'bg-[#07c160] border-[#07c160]' : 'border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-700'"
                    >
                      <svg v-if="isMessageSelected(item)" class="w-3 h-3 text-white" fill="currentColor" viewBox="0 0 24 24">
                        <path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41L9 16.17z"/>
                      </svg>
                    </div>
                  </div>

                  <!-- 消息内容区域 - 保持原有对齐方式 -->
                  <div
                    class="flex gap-3 flex-1 min-w-0"
                    :class="{ 'flex-row-reverse': item.senderId === userStore.user?.id }"
                  >
                    <div class="shrink-0">
                      <Avatar
                        :src="item.senderId === userStore.user?.id ? userStore.user?.avatar : item.senderAvatar"
                        :name="item.senderId === userStore.user?.id ? userStore.user?.nickname : item.senderName"
                        size="md"
                      />
                    </div>
                    <div class="max-w-[65%]">
                      <div
                        v-if="item.senderId !== userStore.user?.id && currentConversation?.type === 'GROUP'"
                        class="text-xs text-text-muted mb-1"
                      >
                        {{ item.senderName }}
                      </div>
                    <div
                      class="message-bubble group"
                      :class="item.senderId === userStore.user?.id ? 'message-bubble-self' : 'message-bubble-other'"
                      @contextmenu.prevent="showMessageMenu($event, item)"
                    >
                      <MessageContent :message="item" :key="item.id + '-' + item.type" />
                    </div>
                    <div
                      v-if="item.senderId === userStore.user?.id && item.status === 'FAILED'"
                      class="message-status mt-1 justify-end"
                    >
                      <span class="text-xs text-danger">发送失败</span>
                    </div>
                      <!-- 已读状态：仅显示自己发送的消息 -->
                      <div
                        v-if="item.senderId === userStore.user?.id && item.status !== 'FAILED'"
                        class="flex justify-end mt-1"
                      >
                        <MessageReadStatus
                          :message-id="item.id"
                          :is-private="currentConversation?.type === 'PRIVATE'"
                          :read-count="item.readCount"
                          :total-count="currentConversation?.type === 'PRIVATE' ? 1 : (currentConversation?.memberCount || 0)"
                          :is-read="item.isRead"
                        />
                      </div>
                    </div>
                  </div>
                </div>
              </DynamicScrollerItem>
            </template>
          </DynamicScroller>

          <!-- 普通渲染模式：消息数量较少时 -->
          <component v-else :is="messages.length < 100 ? 'TransitionGroup' : 'div'" name="message" tag="div" class="space-y-4">
            <template v-for="(message, index) in messages" :key="message._renderKey || message.id">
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
                class="flex items-start gap-2 transition-all duration-300"
                :class="{
                  'animate-slide-up': message.isNew,
                  'message-highlight': String(highlightedMessageId) === String(message.id),
                  'cursor-pointer hover:bg-gray-50 dark:hover:bg-gray-800/30 -mx-2 px-2 py-1 rounded-lg': isMultiSelectMode
                }"
                :data-message-id="message.id"
                @click="isMultiSelectMode && toggleMessageSelection(message)"
              >
                <!-- 多选复选框 - 始终在最左侧 -->
                <div v-if="isMultiSelectMode" class="flex items-center shrink-0 pt-2">
                  <div
                    class="w-5 h-5 border-2 rounded-full flex items-center justify-center cursor-pointer transition-all"
                    :class="isMessageSelected(message) ? 'bg-[#07c160] border-[#07c160]' : 'border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-700'"
                  >
                    <svg v-if="isMessageSelected(message)" class="w-3 h-3 text-white" fill="currentColor" viewBox="0 0 24 24">
                      <path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41L9 16.17z"/>
                    </svg>
                  </div>
                </div>

                <!-- 消息内容区域 - 保持原有对齐方式 -->
                <div
                  class="flex gap-3 flex-1 min-w-0"
                  :class="{ 'flex-row-reverse': message.senderId === userStore.user?.id }"
                >
                  <!-- 头像 -->
                  <div class="shrink-0">
                    <Avatar
                      :src="message.senderId === userStore.user?.id ? userStore.user?.avatar : message.senderAvatar"
                      :name="message.senderId === userStore.user?.id ? userStore.user?.nickname : message.senderName"
                      size="md"
                    />
                  </div>

                  <!-- 消息内容 -->
                  <div class="max-w-[65%]">
                    <!-- 发送者名称（群聊显示他人名字） -->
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
                    @contextmenu.prevent="showMessageMenu($event, message)"
                  >
                    <MessageContent :message="message" :key="message.id + '-' + message.type" />

                    <!-- 消息操作菜单 -->
                    <div
                      class="absolute top-1/2 -translate-y-1/2 opacity-0 group-hover:opacity-100 transition-opacity flex items-center gap-1"
                      :class="message.senderId === userStore.user?.id ? 'right-full mr-2' : 'left-full ml-2'"
                    >
                      <button
                        class="p-1 bg-white dark:bg-sidebar rounded shadow-sm hover:bg-gray-100 dark:hover:bg-sidebar-light"
                        title="回复"
                        @click="setReplyMessage(message)"
                      >
                        <svg class="w-4 h-4 text-text-secondary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 10h10a8 8 0 018 8v2M3 10l6 6m-6-6l6-6" />
                        </svg>
                      </button>
                      <button
                        class="p-1 bg-white dark:bg-sidebar rounded shadow-sm hover:bg-gray-100 dark:hover:bg-sidebar-light relative"
                        title="更多"
                        @click.stop="showMessageMenu($event, message)"
                      >
                        <svg class="w-4 h-4 text-text-secondary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 12h.01M12 12h.01M19 12h.01M6 12a1 1 0 11-2 0 1 1 0 012 0zm7 0a1 1 0 11-2 0 1 1 0 012 0zm7 0a1 1 0 11-2 0 1 1 0 012 0z" />
                        </svg>
                      </button>
                    </div>
                  </div>

                    <!-- 消息状态（仅显示失败） -->
                    <div
                      v-if="message.senderId === userStore.user?.id && message.status === 'FAILED'"
                      class="message-status mt-1 justify-end"
                    >
                      <span class="text-xs text-danger">发送失败</span>
                    </div>
                    <!-- 已读状态：仅显示自己发送的消息 -->
                    <div
                      v-if="message.senderId === userStore.user?.id && message.status !== 'FAILED'"
                      class="flex justify-end mt-1"
                    >
                      <MessageReadStatus
                        :message-id="message.id"
                        :is-private="currentConversation?.type === 'PRIVATE'"
                        :read-count="message.readCount"
                        :total-count="currentConversation?.type === 'PRIVATE' ? 1 : (currentConversation?.memberCount || 0)"
                        :is-read="message.isRead"
                      />
                    </div>
                  </div>
                </div>
              </div>
            </template>
          </component>
        </div>

        <!-- 多选工具栏 -->
        <div
          v-if="isMultiSelectMode"
          class="multi-select-toolbar bg-white dark:bg-sidebar-light border-t border-border dark:border-border-dark shrink-0"
        >
          <div class="flex items-center justify-between px-4 py-3">
            <div class="flex items-center gap-3">
              <button
                class="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors"
                title="取消"
                @click="exitMultiSelectMode"
              >
                <svg class="w-5 h-5 text-text-secondary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
              <span class="text-sm text-text-secondary">
                {{ selectedMessages.length > 0 ? `已选择 ${selectedMessages.length} 条消息` : '请选择消息' }}
              </span>
            </div>
            <div class="flex items-center gap-2">
              <button
                class="flex items-center gap-2 px-4 py-2 bg-primary-500 text-white rounded-lg hover:bg-primary-600 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                :disabled="selectedMessages.length === 0"
                @click="forwardSelectedMessages"
              >
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 10h10a8 8 0 018 8v2M3 10l6 6m-6-6l6-6" transform="scale(-1, 1) translate(-24, 0)" />
                </svg>
                转发
              </button>
            </div>
          </div>
        </div>

        <!-- 输入区域 -->
        <div v-else class="bg-white dark:bg-sidebar-light border-t border-border dark:border-border-dark shrink-0">
          <!-- 工具栏 -->
          <div class="flex items-center px-4 py-2 border-b border-border dark:border-border-dark relative">
            <!-- 表情按钮 -->
            <div class="relative">
              <button class="toolbar-btn" :class="{ 'text-primary-500': showEmojiPicker }" title="表情" @click="showEmojiPicker = !showEmojiPicker">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M14.828 14.828a4 4 0 01-5.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </button>
              <!-- 表情选择器 -->
              <div v-if="showEmojiPicker" class="absolute bottom-full left-0 mb-2 z-50">
                <EmojiPicker @select="handleEmojiSelect" />
              </div>
            </div>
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
            <button
              v-if="currentConversation?.type === 'GROUP'"
              class="toolbar-btn"
              title="@提醒"
              @click="triggerMention"
            >
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M16 12a4 4 0 10-8 0 4 4 0 008 0zm0 0v1.5a2.5 2.5 0 005 0V12a9 9 0 10-9 9m4.5-1.206a8.959 8.959 0 01-4.5 1.207" />
              </svg>
            </button>
            <button class="toolbar-btn" title="代码片段" @click="openCodeModal">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4" />
              </svg>
            </button>
            <div class="flex-1"></div>
            <button class="toolbar-btn" title="查看历史消息" @click="openHistoryModal">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
            </button>
          </div>

          <!-- 隐藏的文件输入 -->
          <input
            ref="imageInputRef"
            type="file"
            accept="image/*"
            class="hidden"
            @change="handleImageChange"
          />
          <input
            ref="fileInputRef"
            type="file"
            class="hidden"
            @change="handleFileChange"
          />

          <!-- 回复指示器 -->
          <div
            v-if="replyToMessage"
            class="px-3 py-2 border-b border-border dark:border-border-dark bg-bg-primary dark:bg-bg-primary-dark flex items-center justify-between"
          >
            <div class="flex items-center gap-2 min-w-0 flex-1">
              <svg class="w-4 h-4 text-primary-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 10h10a8 8 0 018 8v2M3 10l6 6m-6-6l6-6" />
              </svg>
              <span class="text-xs text-text-muted shrink-0">回复</span>
              <span class="text-xs text-primary-500 font-medium shrink-0">{{ replyToMessage.senderName }}</span>
              <span class="text-xs text-text-secondary truncate min-w-0">
                {{ replyToMessage.type === 'TEXT' ? replyToMessage.content : replyToMessage.type === 'IMAGE' ? '[图片]' : replyToMessage.type === 'FILE' ? '[文件]' : '[消息]' }}
              </span>
            </div>
            <button
              class="p-1 text-text-muted hover:text-text-secondary shrink-0"
              @click="cancelReply"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          <!-- 输入框 -->
          <div class="p-3 relative">
            <!-- @提醒选择器 -->
            <div
              v-if="showMentionPicker && filteredMentionMembers.length > 0"
              class="absolute bottom-full left-0 mb-2 w-64 bg-white dark:bg-sidebar-light rounded-lg shadow-lg border border-border dark:border-border-dark overflow-hidden z-50"
            >
              <div class="max-h-48 overflow-y-auto">
                <div
                  v-for="member in filteredMentionMembers.slice(0, 8)"
                  :key="member.userId"
                  class="flex items-center gap-2 px-3 py-2 hover:bg-bg-primary dark:hover:bg-bg-primary-dark cursor-pointer"
                  @click="selectMention(member)"
                >
                  <Avatar :src="member.avatar" :name="member.nickname" size="xs" />
                  <span class="text-sm text-text-primary dark:text-text-primary-dark truncate">
                    {{ member.groupNickname || member.nickname }}
                  </span>
                </div>
              </div>
            </div>

            <textarea
              ref="inputRef"
              v-model="inputMessage"
              class="w-full resize-none bg-transparent text-text-primary dark:text-text-primary-dark placeholder-text-muted focus:outline-none text-sm leading-relaxed"
              rows="3"
              placeholder="输入消息，按 Enter 发送，Shift+Enter 换行"
              @keydown="handleKeydown"
              @input="handleInputForMention"
            ></textarea>

            <!-- 发送按钮区域 -->
            <div class="flex items-center justify-between mt-2">
              <div class="text-xs text-text-muted">
                <span v-if="uploading" class="text-primary-500">上传中...</span>
                <span v-else>{{ inputMessage.length }}/2000</span>
              </div>
              <div class="flex items-center gap-2">
                <button
                  class="btn btn-primary px-5"
                  :disabled="!inputMessage.trim() || sending || uploading"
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
        <!-- 群公告 -->
        <div
          v-if="latestAnnouncement"
          class="px-3 py-2.5 bg-amber-50 dark:bg-amber-900/20 border-b border-amber-200 dark:border-amber-800/30 cursor-pointer hover:bg-amber-100 dark:hover:bg-amber-900/30 transition-colors"
          @click="openAnnouncementModal"
        >
          <div class="flex items-center gap-1.5 mb-1">
            <svg class="w-3.5 h-3.5 text-amber-600 dark:text-amber-400 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5.882V19.24a1.76 1.76 0 01-3.417.592l-2.147-6.15M18 13a3 3 0 100-6M5.436 13.683A4.001 4.001 0 017 6h1.832c4.1 0 7.625-1.234 9.168-3v14c-1.543-1.766-5.067-3-9.168-3H7a3.988 3.988 0 01-1.564-.317z" />
            </svg>
            <span class="text-xs text-amber-700 dark:text-amber-300 font-medium">群公告</span>
          </div>
          <p class="text-xs text-amber-600 dark:text-amber-400 line-clamp-2">{{ latestAnnouncement.content }}</p>
        </div>

        <!-- 标签页切换 -->
        <div class="h-11 px-3 flex items-center justify-between border-b border-border dark:border-border-dark shrink-0">
          <div class="flex items-center">
            <button
              :class="['relative px-3 py-2 text-sm transition-colors', sidebarTab === 'members' ? 'text-primary-500 font-medium' : 'text-text-secondary hover:text-text-primary']"
              @click="sidebarTab = 'members'"
            >
              成员
              <span v-if="sidebarTab === 'members'" class="absolute bottom-0 left-1/2 -translate-x-1/2 w-5 h-0.5 bg-primary-500 rounded-full"></span>
            </button>
            <button
              :class="['relative px-3 py-2 text-sm transition-colors', sidebarTab === 'files' ? 'text-primary-500 font-medium' : 'text-text-secondary hover:text-text-primary']"
              @click="sidebarTab = 'files'; loadGroupFiles()"
            >
              文件
              <span v-if="sidebarTab === 'files'" class="absolute bottom-0 left-1/2 -translate-x-1/2 w-5 h-0.5 bg-primary-500 rounded-full"></span>
            </button>
          </div>
          <button class="p-1 rounded hover:bg-bg-primary dark:hover:bg-bg-primary-dark text-text-muted hover:text-text-primary transition-colors" @click="showMemberPanel = false">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <!-- 成员列表 -->
        <div v-show="sidebarTab === 'members'" class="flex-1 overflow-y-auto">
          <div
            v-for="member in groupMembers"
            :key="member.userId"
            class="flex items-center gap-3 px-4 py-2.5 hover:bg-bg-primary dark:hover:bg-bg-primary-dark cursor-pointer transition-colors"
            @click="showMemberMenu($event, member)"
          >
            <div class="relative shrink-0">
              <Avatar :src="member.avatar" :name="member.nickname" size="md" />
              <span
                v-if="member.online"
                class="absolute bottom-0 right-0 w-2.5 h-2.5 bg-success rounded-full border-2 border-white dark:border-sidebar-light"
              ></span>
            </div>
            <div class="flex-1 min-w-0 overflow-hidden">
              <div class="flex items-center gap-1.5">
                <span class="text-sm text-text-primary dark:text-text-primary-dark truncate flex-1 min-w-0">
                  {{ member.nickname }}
                </span>
                <span v-if="member.role === 'OWNER'" class="text-xs text-warning px-1 py-0.5 bg-warning/10 rounded shrink-0 whitespace-nowrap">
                  群主
                </span>
                <span v-else-if="member.role === 'ADMIN'" class="text-xs text-primary-500 px-1 py-0.5 bg-primary-500/10 rounded shrink-0 whitespace-nowrap">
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

        <!-- 文件列表 -->
        <div v-show="sidebarTab === 'files'" class="flex-1 flex flex-col overflow-hidden">
          <!-- 文件列表区域 -->
          <div class="flex-1 overflow-y-auto">
            <!-- 加载中 -->
            <div v-if="loadingGroupFiles" class="flex items-center justify-center py-8">
              <div class="w-5 h-5 border-2 border-primary-500 border-t-transparent rounded-full animate-spin"></div>
            </div>

            <!-- 文件列表 -->
            <template v-else-if="groupFiles.length > 0">
              <div
                v-for="(file, index) in groupFiles"
                :key="file.id"
                class="group px-3 py-3 hover:bg-bg-primary dark:hover:bg-bg-primary-dark transition-colors"
              >
                <div class="flex items-center gap-3">
                  <!-- 文件图标 -->
                  <div class="w-10 h-10 rounded-lg flex items-center justify-center shrink-0 shadow-sm" :class="getFileIconBg(file.fileType)" v-html="getFileIconSvg(file.fileType)">
                  </div>
                  <!-- 文件信息 -->
                  <div class="flex-1 min-w-0">
                    <p class="text-sm text-text-primary dark:text-text-primary-dark truncate font-medium" :title="file.fileName">
                      {{ file.fileName }}
                    </p>
                    <div class="flex items-center gap-1.5 mt-0.5 text-xs text-text-muted">
                      <span>{{ formatFileSize(file.fileSize) }}</span>
                      <span class="w-0.5 h-0.5 rounded-full bg-text-muted"></span>
                      <span class="truncate">{{ file.uploaderName || '未知' }}</span>
                    </div>
                  </div>
                  <!-- 操作按钮 -->
                  <div class="flex items-center gap-1 shrink-0">
                    <button
                      class="p-1.5 rounded-md text-text-muted hover:text-primary-500 hover:bg-primary-500/10 transition-colors"
                      title="下载"
                      @click="downloadGroupFile(file)"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
                      </svg>
                    </button>
                    <button
                      v-if="canDeleteGroupFile(file)"
                      class="p-1.5 rounded-md text-text-muted hover:text-danger hover:bg-danger/10 transition-colors"
                      title="删除"
                      @click="deleteGroupFile(file)"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                      </svg>
                    </button>
                  </div>
                </div>
                <!-- 分割线 -->
                <div v-if="index < groupFiles.length - 1" class="mt-3 border-b border-border/50 dark:border-border-dark/50"></div>
              </div>
            </template>

            <!-- 空状态 -->
            <div v-else class="flex flex-col items-center justify-center py-12 text-text-muted">
              <svg class="w-14 h-14 mb-3 opacity-40" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z" />
              </svg>
              <p class="text-sm">暂无共享文件</p>
              <p class="text-xs mt-1 opacity-70">点击下方按钮上传</p>
            </div>
          </div>

          <!-- 上传按钮 -->
          <div class="px-3 py-2.5 border-t border-border dark:border-border-dark shrink-0 bg-white/50 dark:bg-sidebar-light/50">
            <label class="flex items-center justify-center gap-2 px-3 py-2 bg-primary-500 hover:bg-primary-600 text-white text-sm font-medium rounded-lg cursor-pointer transition-colors shadow-sm">
              <svg v-if="uploadingGroupFile" class="w-4 h-4 animate-spin" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" fill="none" />
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
              </svg>
              <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12" />
              </svg>
              <span>{{ uploadingGroupFile ? '上传中...' : '上传文件' }}</span>
              <input
                type="file"
                class="hidden"
                :disabled="uploadingGroupFile"
                @change="handleGroupFileUpload"
              />
            </label>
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

      <!-- 用户资料弹窗 -->
      <Teleport to="body">
        <Transition name="fade">
          <div
            v-if="showProfileModal && profileMember"
            class="fixed inset-0 z-50 flex items-center justify-center bg-black/50"
            @click.self="closeProfileModal"
          >
            <div class="bg-white dark:bg-sidebar rounded-xl shadow-2xl w-80 overflow-hidden">
              <!-- 头部背景 -->
              <div class="h-20 bg-gradient-to-r from-primary-500 to-primary-400 relative">
                <button
                  class="absolute top-3 right-3 p-1.5 rounded-full bg-black/20 hover:bg-black/30 transition-colors"
                  @click="closeProfileModal"
                >
                  <svg class="w-4 h-4 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                  </svg>
                </button>
              </div>

              <!-- 头像和基本信息 -->
              <div class="px-5 pb-5">
                <div class="flex justify-center -mt-10 mb-3">
                  <Avatar
                    :src="profileMember.avatar"
                    :name="profileMember.nickname"
                    size="lg"
                    class="ring-4 ring-white dark:ring-sidebar"
                  />
                </div>

                <div class="text-center mb-4">
                  <h3 class="text-lg font-semibold text-text-primary dark:text-text-primary-dark">
                    {{ profileMember.nickname }}
                  </h3>
                  <p v-if="profileMember.role === 'OWNER'" class="text-xs text-primary-500 mt-1">群主</p>
                  <p v-else-if="profileMember.role === 'ADMIN'" class="text-xs text-orange-500 mt-1">管理员</p>
                </div>

                <!-- 信息列表 -->
                <div class="space-y-3 mb-5">
                  <div class="flex items-center gap-3 text-sm">
                    <svg class="w-4 h-4 text-text-muted shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                    </svg>
                    <span class="text-text-secondary dark:text-text-secondary-dark">ID: {{ profileMember.userId }}</span>
                  </div>
                  <div v-if="profileMember.joinTime" class="flex items-center gap-3 text-sm">
                    <svg class="w-4 h-4 text-text-muted shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                    </svg>
                    <span class="text-text-secondary dark:text-text-secondary-dark">
                      加入时间: {{ new Date(profileMember.joinTime).toLocaleDateString() }}
                    </span>
                  </div>
                </div>

                <!-- 操作按钮 -->
                <div v-if="profileMember.userId !== userStore.user?.id" class="flex gap-2">
                  <button
                    class="flex-1 btn btn-primary flex items-center justify-center gap-2"
                    @click="startPrivateChatFromProfile"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                    </svg>
                    发消息
                  </button>
                  <button
                    v-if="!isFriend(profileMember.userId)"
                    class="flex-1 btn btn-secondary flex items-center justify-center gap-2"
                    @click="addFriendFromProfile"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
                    </svg>
                    加好友
                  </button>
                  <div
                    v-else
                    class="flex-1 btn btn-secondary flex items-center justify-center gap-2 opacity-60 cursor-default"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
                    </svg>
                    已是好友
                  </div>
                </div>
                <div v-else class="text-center text-sm text-text-muted">
                  这是你自己
                </div>
              </div>
            </div>
          </div>
        </Transition>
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
                  class="w-4 h-4 rounded border-gray-300 shrink-0"
                />
                <Avatar :src="friend.avatar" :name="friend.nickname" size="sm" class="shrink-0" />
                <span class="text-sm text-text-primary dark:text-text-primary-dark truncate flex-1 min-w-0">{{ friend.nickname }}</span>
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

      <!-- 群公告弹窗 -->
      <Teleport to="body">
        <div v-if="showAnnouncementModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50">
          <div class="bg-white dark:bg-sidebar-light rounded-lg shadow-xl w-96 max-h-[80vh] flex flex-col">
            <div class="px-5 py-4 border-b border-border dark:border-border-dark flex items-center justify-between shrink-0">
              <h3 class="text-lg font-medium text-text-primary dark:text-text-primary-dark">群公告</h3>
              <button class="p-1 text-text-muted hover:text-text-secondary" @click="showAnnouncementModal = false">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            </div>

            <!-- 发布公告（管理员可用） -->
            <div v-if="isAdmin" class="px-5 py-3 border-b border-border dark:border-border-dark shrink-0">
              <textarea
                v-model="newAnnouncementContent"
                class="w-full px-3 py-2 text-sm bg-bg-primary dark:bg-bg-primary-dark border border-border dark:border-border-dark rounded-lg resize-none focus:outline-none focus:ring-1 focus:ring-primary-500"
                rows="2"
                placeholder="发布新公告..."
              ></textarea>
              <div class="flex justify-end mt-2">
                <button
                  class="btn btn-primary btn-sm"
                  :disabled="!newAnnouncementContent.trim()"
                  @click="createAnnouncement"
                >
                  发布
                </button>
              </div>
            </div>

            <!-- 公告列表 -->
            <div class="flex-1 overflow-y-auto">
              <div v-if="loadingAnnouncements" class="flex items-center justify-center py-8">
                <svg class="w-6 h-6 animate-spin text-primary-500" viewBox="0 0 24 24">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" fill="none" />
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
                </svg>
              </div>
              <div v-else-if="announcements.length === 0" class="text-center py-8 text-text-muted text-sm">
                暂无公告
              </div>
              <div v-else class="divide-y divide-border dark:divide-border-dark">
                <div
                  v-for="announcement in announcements"
                  :key="announcement.id"
                  class="px-5 py-3 hover:bg-bg-primary dark:hover:bg-bg-primary-dark"
                >
                  <div class="flex items-start justify-between gap-2">
                    <p class="text-sm text-text-primary dark:text-text-primary-dark whitespace-pre-wrap break-words flex-1">
                      {{ announcement.content }}
                    </p>
                    <button
                      v-if="isAdmin"
                      class="p-1 text-text-muted hover:text-danger shrink-0"
                      @click="deleteAnnouncement(announcement.id)"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                      </svg>
                    </button>
                  </div>
                  <div class="mt-1 text-xs text-text-muted">
                    {{ new Date(announcement.createdAt).toLocaleString() }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </Teleport>

      <!-- 消息操作菜单 -->
      <Teleport to="body">
        <div
          v-if="messageMenuVisible"
          class="fixed z-50"
          :style="{ left: messageMenuPosition.x + 'px', top: messageMenuPosition.y + 'px' }"
        >
          <div class="bg-white dark:bg-sidebar-light rounded-lg shadow-lg py-1 min-w-[100px] border border-border dark:border-border-dark">
            <!-- 复制 -->
            <button
              v-if="selectedMessage?.type === 'TEXT'"
              class="w-full px-4 py-2 text-left text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark flex items-center gap-2"
              @click="copyMessage"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" />
              </svg>
              复制
            </button>
            <!-- 撤回（仅自己的消息且2分钟内） -->
            <button
              v-if="canRevokeMessage(selectedMessage)"
              class="w-full px-4 py-2 text-left text-sm text-warning hover:bg-warning/10 flex items-center gap-2"
              @click="revokeMessage"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 10h10a8 8 0 018 8v2M3 10l6 6m-6-6l6-6" />
              </svg>
              撤回
            </button>
            <!-- 转发 -->
            <button
              v-if="selectedMessage?.type !== 'REVOKED'"
              class="w-full px-4 py-2 text-left text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark flex items-center gap-2"
              @click="openForwardDialog([selectedMessage!])"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 10h10a8 8 0 018 8v2M3 10l6 6m-6-6l6-6" transform="scale(-1, 1) translate(-24, 0)" />
              </svg>
              转发
            </button>
            <!-- 多选 -->
            <button
              class="w-full px-4 py-2 text-left text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark flex items-center gap-2"
              @click="enterMultiSelectMode"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4" />
              </svg>
              多选
            </button>
            <div class="h-px bg-border dark:bg-border-dark my-1"></div>
            <!-- 删除 -->
            <button
              class="w-full px-4 py-2 text-left text-sm text-danger hover:bg-danger/10 flex items-center gap-2"
              @click="deleteMessage"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
              </svg>
              删除
            </button>
          </div>
        </div>
        <div v-if="messageMenuVisible" class="fixed inset-0 z-40" @click="messageMenuVisible = false"></div>
      </Teleport>

      <!-- 转发弹窗 -->
      <ForwardDialog
        v-model:visible="showForwardDialog"
        :messages="forwardMessages"
        @success="handleForwardSuccess"
      />

      <!-- 会话右键菜单 -->
      <Teleport to="body">
        <div
          v-if="conversationMenuVisible"
          class="fixed z-50"
          :style="{ left: conversationMenuPosition.x + 'px', top: conversationMenuPosition.y + 'px' }"
        >
          <div class="bg-white dark:bg-sidebar-light rounded-lg shadow-lg py-1 min-w-[120px] border border-border dark:border-border-dark">
            <!-- 置顶/取消置顶 -->
            <button
              class="w-full px-4 py-2 text-left text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark flex items-center gap-2"
              @click="togglePinConversation"
            >
              <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                <path v-if="selectedConversation?.isPinned" d="M5 5a2 2 0 012-2h6a2 2 0 012 2v2a2 2 0 01-2 2H7a2 2 0 01-2-2V5z" />
                <path v-else d="M5 5a2 2 0 012-2h6a2 2 0 012 2v2a2 2 0 01-2 2H7a2 2 0 01-2-2V5z" />
              </svg>
              {{ selectedConversation?.isPinned ? '取消置顶' : '置顶' }}
            </button>
            <!-- 免打扰/取消免打扰 -->
            <button
              class="w-full px-4 py-2 text-left text-sm text-text-primary dark:text-text-primary-dark hover:bg-bg-primary dark:hover:bg-bg-primary-dark flex items-center gap-2"
              @click="toggleMuteConversation"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path v-if="selectedConversation?.isMuted" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15.536 8.464a5 5 0 010 7.072m2.828-9.9a9 9 0 010 12.728M5.586 15H4a1 1 0 01-1-1v-4a1 1 0 011-1h1.586l4.707-4.707C10.923 3.663 12 4.109 12 5v14c0 .891-1.077 1.337-1.707.707L5.586 15z" />
                <path v-else stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5.586 15H4a1 1 0 01-1-1v-4a1 1 0 011-1h1.586l4.707-4.707C10.923 3.663 12 4.109 12 5v14c0 .891-1.077 1.337-1.707.707L5.586 15z M17 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2" />
              </svg>
              {{ selectedConversation?.isMuted ? '取消免打扰' : '免打扰' }}
            </button>
            <!-- 删除会话 -->
            <button
              class="w-full px-4 py-2 text-left text-sm text-danger hover:bg-danger/10 flex items-center gap-2"
              @click="deleteConversation"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
              </svg>
              删除会话
            </button>
          </div>
        </div>
        <div v-if="conversationMenuVisible" class="fixed inset-0 z-40" @click="conversationMenuVisible = false"></div>
      </Teleport>

      <!-- 历史消息弹窗 -->
      <Teleport to="body">
        <Transition name="fade">
          <div v-if="showHistoryModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50" @click.self="showHistoryModal = false">
            <div class="bg-white dark:bg-sidebar rounded-xl shadow-2xl w-[600px] max-w-[90vw] h-[70vh] flex flex-col overflow-hidden">
              <!-- 弹窗头部 -->
              <div class="px-5 py-4 border-b border-border dark:border-border-dark flex items-center justify-between shrink-0">
                <h3 class="font-semibold text-text-primary dark:text-text-primary-dark">
                  "{{ currentConversation?.name }}"的聊天记录
                </h3>
                <button
                  class="p-1.5 text-text-muted hover:text-text-secondary rounded-lg hover:bg-panel dark:hover:bg-sidebar-light"
                  @click="showHistoryModal = false"
                >
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                  </svg>
                </button>
              </div>

              <!-- 搜索框 -->
              <div class="px-5 py-3 border-b border-border dark:border-border-dark shrink-0">
                <div class="relative">
                  <input
                    v-model="historySearchKeyword"
                    type="text"
                    class="input input-search text-sm"
                    placeholder="搜索"
                    @input="handleHistorySearch"
                  />
                  <svg class="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                  </svg>
                </div>
              </div>

              <!-- 筛选标签 -->
              <div class="px-5 py-2 border-b border-border dark:border-border-dark flex items-center gap-4 shrink-0 overflow-x-auto">
                <button
                  v-for="tab in historyFilterTabs"
                  :key="tab.value"
                  class="text-sm whitespace-nowrap px-1 py-1 transition-colors"
                  :class="historyFilterType === tab.value
                    ? 'text-primary-500 font-medium'
                    : 'text-text-secondary hover:text-text-primary dark:text-text-secondary-dark dark:hover:text-text-primary-dark'"
                  @click="historyFilterType = tab.value; loadHistoryMessages()"
                >
                  {{ tab.label }}
                </button>
              </div>

              <!-- 消息列表 -->
              <div
                ref="historyListRef"
                class="flex-1 overflow-y-auto"
                @scroll="handleHistoryScroll"
              >
                <!-- 加载中 -->
                <div v-if="historyLoading && historyMessages.length === 0" class="flex items-center justify-center py-12">
                  <div class="w-6 h-6 border-2 border-primary-500 border-t-transparent rounded-full animate-spin"></div>
                </div>

                <!-- 消息列表 -->
                <div v-else-if="historyMessages.length > 0" class="divide-y divide-border/50 dark:divide-border-dark/50">
                  <div
                    v-for="msg in historyMessages"
                    :key="msg.id"
                    class="px-5 py-4 hover:bg-panel/50 dark:hover:bg-sidebar-light/50"
                  >
                    <div class="flex items-start gap-3">
                      <!-- 头像 -->
                      <Avatar
                        :src="msg.senderAvatar"
                        :name="msg.senderName"
                        size="md"
                        class="shrink-0"
                      />
                      <!-- 内容 -->
                      <div class="flex-1 min-w-0">
                        <div class="flex items-center justify-between gap-2 mb-1">
                          <span class="text-sm font-medium text-text-primary dark:text-text-primary-dark">{{ msg.senderName }}</span>
                          <span class="text-xs text-text-muted shrink-0">{{ formatSearchTime(msg.sendTime) }}</span>
                        </div>
                        <!-- 消息内容 -->
                        <div class="text-sm text-text-secondary dark:text-text-secondary-dark">
                          <template v-if="msg.type === 'TEXT'">
                            <p class="whitespace-pre-wrap break-words" v-html="msg.highlightContent || msg.content"></p>
                          </template>
                          <template v-else-if="msg.type === 'IMAGE'">
                            <img :src="msg.content" class="max-w-[200px] max-h-[150px] rounded-lg object-cover" />
                          </template>
                          <template v-else-if="msg.type === 'FILE'">
                            <div class="flex items-center gap-2 text-text-muted">
                              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                              </svg>
                              <span>[文件]</span>
                            </div>
                          </template>
                          <template v-else-if="msg.type === 'CODE'">
                            <div
                              class="inline-flex items-center gap-2 px-3 py-2 bg-[#1e1e1e] text-gray-300 rounded-lg cursor-pointer hover:bg-[#2d2d2d] transition-colors"
                              @click.stop="viewHistoryCode(msg.content)"
                            >
                              <svg class="w-5 h-5 text-primary-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4" />
                              </svg>
                              <span class="text-sm">点击查看代码片段</span>
                              <svg class="w-4 h-4 text-gray-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                              </svg>
                            </div>
                          </template>
                          <template v-else-if="msg.type === 'FORWARD'">
                            <div
                              class="inline-flex items-center gap-2 px-3 py-2 bg-panel dark:bg-sidebar-light rounded-lg cursor-pointer hover:bg-panel-hover dark:hover:bg-sidebar transition-colors border border-border dark:border-border-dark"
                              @click.stop="viewHistoryForward(msg.content)"
                            >
                              <svg class="w-5 h-5 text-primary-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                              </svg>
                              <span class="text-sm">{{ getForwardTitle(msg.content) }}</span>
                              <svg class="w-4 h-4 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                              </svg>
                            </div>
                          </template>
                          <template v-else>
                            <span class="text-text-muted">[{{ msg.type }}]</span>
                          </template>
                        </div>
                      </div>
                      <!-- 定位按钮 -->
                      <button
                        class="text-xs text-primary-500 hover:text-primary-600 whitespace-nowrap shrink-0"
                        @click="locateMessage(msg.id)"
                      >
                        定位到聊天位置
                      </button>
                    </div>
                  </div>
                </div>

                <!-- 空状态 -->
                <div v-else class="flex flex-col items-center justify-center py-12 text-text-muted">
                  <svg class="w-16 h-16 mb-4 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                  </svg>
                  <p class="text-sm">{{ historySearchKeyword ? '未找到匹配的消息' : '暂无消息记录' }}</p>
                </div>

                <!-- 加载更多 -->
                <div v-if="historyHasMore && historyMessages.length > 0" class="py-4 text-center">
                  <button
                    v-if="!historyLoading"
                    class="text-sm text-primary-500 hover:text-primary-600"
                    @click="loadMoreHistory"
                  >
                    加载更多
                  </button>
                  <div v-else class="flex items-center justify-center gap-2 text-text-muted text-sm">
                    <div class="w-4 h-4 border-2 border-primary-500 border-t-transparent rounded-full animate-spin"></div>
                    加载中...
                  </div>
                </div>
              </div>
            </div>
          </div>
        </Transition>
      </Teleport>

      <!-- 历史代码预览弹窗 -->
      <Teleport to="body">
        <Transition name="fade">
          <div
            v-if="historyCodePreview.show"
            class="fixed inset-0 z-[60] flex items-center justify-center bg-black/70"
            @click.self="closeHistoryCodePreview"
          >
            <div class="bg-[#1e1e1e] rounded-xl shadow-2xl w-[900px] max-w-[95vw] max-h-[90vh] flex flex-col overflow-hidden" @click.stop>
              <!-- 弹窗头部 -->
              <div class="flex items-center justify-between px-5 py-3 border-b border-[#333] shrink-0">
                <div class="flex items-center gap-3">
                  <div class="flex gap-1.5">
                    <span class="w-3 h-3 rounded-full bg-[#ff5f56]"></span>
                    <span class="w-3 h-3 rounded-full bg-[#ffbd2e]"></span>
                    <span class="w-3 h-3 rounded-full bg-[#27ca40]"></span>
                  </div>
                  <span class="text-sm text-gray-300">
                    {{ historyCodePreview.title || historyCodeLanguageName }}
                  </span>
                  <span class="text-xs text-gray-500">{{ historyCodeLineCount }} 行</span>
                </div>
                <div class="flex items-center gap-3">
                  <button
                    class="text-sm text-gray-400 hover:text-gray-200 flex items-center gap-1.5 transition-colors"
                    @click="copyHistoryCode"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" />
                    </svg>
                    复制代码
                  </button>
                  <button
                    class="p-1.5 text-gray-400 hover:text-gray-200 rounded-lg hover:bg-[#333] transition-colors"
                    @click="closeHistoryCodePreview"
                  >
                    <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                    </svg>
                  </button>
                </div>
              </div>
              <!-- 代码内容 -->
              <div class="flex-1 overflow-auto bg-[#1e1e1e]">
                <pre class="p-5 text-sm bg-[#1e1e1e] text-gray-100"><code class="hljs font-mono leading-relaxed" v-html="historyCodeHighlighted"></code></pre>
              </div>
            </div>
          </div>
        </Transition>
      </Teleport>

      <!-- 历史转发消息预览弹窗 -->
      <Teleport to="body">
        <Transition name="fade">
          <div
            v-if="historyForwardPreview.show"
            class="fixed inset-0 z-[60] flex items-center justify-center bg-black/50"
            @click.self="closeHistoryForwardPreview"
          >
            <div class="bg-white dark:bg-sidebar rounded-xl shadow-2xl w-[400px] max-w-[95vw] max-h-[70vh] flex flex-col overflow-hidden" @click.stop>
              <!-- 弹窗头部 -->
              <div class="flex items-center justify-between px-5 py-4 border-b border-border dark:border-border-dark shrink-0">
                <h3 class="font-semibold text-text-primary dark:text-text-primary-dark flex items-center gap-2">
                  <svg class="w-5 h-5 text-primary-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                  </svg>
                  {{ historyForwardPreview.title }}
                </h3>
                <button
                  class="p-1.5 text-text-muted hover:text-text-secondary rounded-lg hover:bg-panel dark:hover:bg-sidebar-light transition-colors"
                  @click="closeHistoryForwardPreview"
                >
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                  </svg>
                </button>
              </div>
              <!-- 消息列表 -->
              <div class="flex-1 overflow-y-auto p-5 space-y-4">
                <div
                  v-for="(msg, index) in historyForwardPreview.messages"
                  :key="index"
                  class="space-y-1"
                >
                  <div class="flex items-center gap-2">
                    <span class="text-sm font-medium text-text-primary dark:text-text-primary-dark">{{ msg.senderName }}</span>
                    <span class="text-xs text-text-muted">{{ formatForwardTime(msg.sendTime) }}</span>
                  </div>
                  <div class="text-sm text-text-secondary dark:text-text-secondary-dark">
                    <template v-if="msg.type === 'IMAGE'">
                      <img :src="msg.content" class="max-w-[200px] max-h-[150px] rounded-lg object-cover" />
                    </template>
                    <template v-else-if="msg.type === 'FILE'">
                      <div class="flex items-center gap-2 px-3 py-2 bg-panel dark:bg-sidebar-light rounded-lg">
                        <svg class="w-5 h-5 text-primary-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                        </svg>
                        <span>{{ msg.content }}</span>
                      </div>
                    </template>
                    <template v-else-if="msg.type === 'CODE'">
                      <div class="px-3 py-2 bg-[#1e1e1e] rounded-lg">
                        <pre class="text-xs text-gray-300 whitespace-pre-wrap">{{ msg.content?.substring(0, 200) }}{{ msg.content?.length > 200 ? '...' : '' }}</pre>
                      </div>
                    </template>
                    <template v-else>
                      <p class="whitespace-pre-wrap break-words">{{ msg.content }}</p>
                    </template>
                  </div>
                </div>
                <div v-if="historyForwardPreview.messages.length === 0" class="text-center text-text-muted py-8">
                  暂无消息
                </div>
              </div>
            </div>
          </div>
        </Transition>
      </Teleport>

      <!-- 代码片段弹窗 -->
      <Teleport to="body">
        <Transition name="fade">
          <div v-if="showCodeModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50" @click.self="closeCodeModal">
            <div class="bg-white dark:bg-sidebar rounded-xl shadow-2xl w-[700px] max-w-[90vw] max-h-[85vh] flex flex-col overflow-hidden" @click.stop>
              <!-- 弹窗头部 -->
              <div class="px-5 py-4 border-b border-border dark:border-border-dark flex items-center justify-between shrink-0">
                <h3 class="font-semibold text-text-primary dark:text-text-primary-dark flex items-center gap-2">
                  <svg class="w-5 h-5 text-primary-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4" />
                  </svg>
                  发送代码片段
                </h3>
                <button
                  class="p-1.5 text-text-muted hover:text-text-secondary rounded-lg hover:bg-panel dark:hover:bg-sidebar-light"
                  @click="closeCodeModal"
                >
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                  </svg>
                </button>
              </div>

              <!-- 代码编辑区 -->
              <div class="flex-1 overflow-hidden flex flex-col p-5 gap-4">
                <!-- 语言和标题 -->
                <div class="flex gap-4">
                  <div class="w-48">
                    <label class="block text-sm font-medium text-text-primary dark:text-text-primary-dark mb-1.5">编程语言</label>
                    <div class="relative">
                      <select
                        v-model="codeLanguage"
                        class="w-full h-10 px-3 pr-8 text-sm bg-white dark:bg-sidebar-light border border-border dark:border-border-dark rounded-lg text-text-primary dark:text-text-primary-dark focus:outline-none focus:ring-2 focus:ring-primary-500/50 focus:border-primary-500 appearance-none cursor-pointer"
                      >
                        <option
                          v-for="lang in supportedLanguages"
                          :key="lang.value"
                          :value="lang.value"
                          class="py-2"
                        >
                          {{ lang.label }}
                        </option>
                      </select>
                      <svg class="absolute right-2.5 top-1/2 -translate-y-1/2 w-4 h-4 text-text-muted pointer-events-none" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                      </svg>
                    </div>
                  </div>
                  <div class="flex-1">
                    <label class="block text-sm font-medium text-text-primary dark:text-text-primary-dark mb-1.5">标题（可选）</label>
                    <input
                      v-model="codeTitle"
                      type="text"
                      class="input text-sm"
                      placeholder="例如：快速排序算法"
                    />
                  </div>
                </div>

                <!-- 代码输入框 -->
                <div class="flex-1 flex flex-col min-h-0">
                  <label class="block text-sm font-medium text-text-primary dark:text-text-primary-dark mb-1.5">代码内容</label>
                  <textarea
                    v-model="codeContent"
                    class="flex-1 input text-sm font-mono resize-none min-h-[200px]"
                    placeholder="在此粘贴或输入代码..."
                    spellcheck="false"
                  ></textarea>
                </div>

                <!-- 提示 -->
                <p class="text-xs text-text-muted">
                  提示：选择"自动识别"将根据代码内容自动检测编程语言
                </p>
              </div>

              <!-- 底部按钮 -->
              <div class="px-5 py-4 border-t border-border dark:border-border-dark flex items-center justify-end gap-3 shrink-0 bg-panel/50 dark:bg-sidebar-light/50">
                <button
                  class="btn btn-secondary"
                  @click="closeCodeModal"
                >
                  取消
                </button>
                <button
                  type="button"
                  class="btn btn-primary"
                  :disabled="!codeContent.trim() || sendingCode"
                  @mousedown.stop
                  @click.stop="sendCodeMessage"
                >
                  <svg v-if="sendingCode" class="w-4 h-4 mr-1.5 animate-spin" viewBox="0 0 24 24">
                    <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" fill="none" />
                    <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
                  </svg>
                  {{ sendingCode ? '发送中...' : '发送' }}
                </button>
              </div>
            </div>
          </div>
        </Transition>
      </Teleport>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { storeToRefs } from 'pinia'
import { useUserStore, useConversationStore, useMessageStore } from '@im/shared/stores'
import { messageApi, conversationApi, groupApi, userApi, fileApi } from '@im/shared/api'
import { saveMessages, searchMessagesByConversation, searchLocalMessages, getMessagesAroundTarget, type LocalMessage, type LocalMessageWithStrId } from '@im/shared/db'
import { getWebSocket } from '@im/shared/socket'
import type { Conversation, Message, WSMessage, GroupMember, GroupFile } from '@im/shared/types'
import { detectLanguage, highlightCode, getLanguageName } from '@im/shared/utils'
import MessageContent from '@/components/MessageContent.vue'
import EmojiPicker from '@/components/EmojiPicker.vue'
import Avatar from '@/components/Avatar.vue'
import GroupAvatar from '@/components/GroupAvatar.vue'
import MessageReadStatus from '@/components/MessageReadStatus.vue'
import ForwardDialog from '@/components/ForwardDialog.vue'
import { useToast } from '@/composables/useToast'
import { useConfirm } from '@/composables/useConfirm'
import { useUserSettings } from '@/composables/useUserSettings'
import { save } from '@tauri-apps/plugin-dialog'
import { writeFile } from '@tauri-apps/plugin-fs'
import dayjs from 'dayjs'

const toast = useToast()
const { confirm } = useConfirm()
const { displayMode, isCompact, isMinimal } = useUserSettings()

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const conversationStore = useConversationStore()
const messageStore = useMessageStore()

// 使用 storeToRefs 确保 shallowRef 的响应式追踪正常工作
const { messagesMap } = storeToRefs(messageStore)

const searchKeyword = ref('')
const searchTimer = ref<number | null>(null)
const messageSearchResults = ref<Map<string, { count: number; preview: string; latestTime: string }>>(new Map())
const isSearching = ref(false)
const showSearchDropdown = ref(false)
const inputMessage = ref('')
const messageListRef = ref<HTMLElement | null>(null)
const inputRef = ref<HTMLTextAreaElement | null>(null)
const imageInputRef = ref<HTMLInputElement | null>(null)
const fileInputRef = ref<HTMLInputElement | null>(null)
const sending = ref(false)
const showChatMenu = ref(false)
const showEmojiPicker = ref(false)
const uploading = ref(false)
const hasMoreMessages = ref(true)

// 群成员侧边栏
const showMemberPanel = ref(true)
const groupMembers = ref<GroupMember[]>([])
const memberMenuVisible = ref(false)
const memberMenuPosition = ref({ x: 0, y: 0 })
const selectedMember = ref<GroupMember | null>(null)
const friendIds = ref<number[]>([])
const friends = ref<any[]>([])

// 用户资料弹窗
const showProfileModal = ref(false)
const profileMember = ref<GroupMember | null>(null)

// 群侧边栏标签页：members-成员, files-文件
const sidebarTab = ref<'members' | 'files'>('members')
const groupFiles = ref<GroupFile[]>([])
const loadingGroupFiles = ref(false)
const uploadingGroupFile = ref(false)

// 群组管理
const isAdmin = ref(false)
const myRole = ref<string>('')
const showEditGroupModal = ref(false)
const showInviteModal = ref(false)
const editGroupName = ref('')
const selectedFriendsToInvite = ref<number[]>([])

// 消息操作菜单
const messageMenuVisible = ref(false)
const messageMenuPosition = ref({ x: 0, y: 0 })
const selectedMessage = ref<Message | null>(null)

// 多选模式
const isMultiSelectMode = ref(false)
const selectedMessages = ref<Message[]>([])

// 转发弹窗
const showForwardDialog = ref(false)
const forwardMessages = ref<Message[]>([])

// @提醒功能
const showMentionPicker = ref(false)
const mentionSearchKeyword = ref('')
const mentionedUsers = ref<{ id: number; nickname: string }[]>([])
const mentionPosition = ref({ x: 0, y: 0 })

// 会话右键菜单
const conversationMenuVisible = ref(false)
const conversationMenuPosition = ref({ x: 0, y: 0 })
const selectedConversation = ref<Conversation | null>(null)

// 消息回复
const replyToMessage = ref<Message | null>(null)

// 历史消息弹窗
const showHistoryModal = ref(false)
const historySearchKeyword = ref('')
const historyMessages = ref<any[]>([])
const historyLoading = ref(false)
const historyHasMore = ref(true)
const historyPage = ref(0)
const historyFilterType = ref('')
const historyListRef = ref<HTMLElement | null>(null)
const highlightedMessageId = ref<number | string | null>(null)
const historySearchTimer = ref<number | null>(null)
// 历史记录中的代码预览
const historyCodePreview = ref<{ show: boolean; content: string; language: string; title?: string }>({
  show: false,
  content: '',
  language: '',
  title: undefined
})

// 筛选标签
const historyFilterTabs = [
  { label: '全部', value: '' },
  { label: '图片', value: 'IMAGE' },
  { label: '文件', value: 'FILE' },
  { label: '代码', value: 'CODE' },
]

// 群公告
const showAnnouncementModal = ref(false)
const announcements = ref<any[]>([])
const newAnnouncementContent = ref('')
const loadingAnnouncements = ref(false)

// 代码片段
const showCodeModal = ref(false)
const codeContent = ref('')
const codeLanguage = ref('auto')
const codeTitle = ref('')
const sendingCode = ref(false)

// 支持的编程语言列表
const supportedLanguages = [
  { value: 'auto', label: '自动识别' },
  { value: 'javascript', label: 'JavaScript' },
  { value: 'typescript', label: 'TypeScript' },
  { value: 'python', label: 'Python' },
  { value: 'java', label: 'Java' },
  { value: 'go', label: 'Go' },
  { value: 'rust', label: 'Rust' },
  { value: 'c', label: 'C' },
  { value: 'cpp', label: 'C++' },
  { value: 'csharp', label: 'C#' },
  { value: 'php', label: 'PHP' },
  { value: 'ruby', label: 'Ruby' },
  { value: 'swift', label: 'Swift' },
  { value: 'kotlin', label: 'Kotlin' },
  { value: 'sql', label: 'SQL' },
  { value: 'bash', label: 'Bash/Shell' },
  { value: 'html', label: 'HTML' },
  { value: 'css', label: 'CSS' },
  { value: 'json', label: 'JSON' },
  { value: 'yaml', label: 'YAML' },
  { value: 'xml', label: 'XML' },
  { value: 'markdown', label: 'Markdown' },
  { value: 'dockerfile', label: 'Dockerfile' },
]

// 最新公告（用于头部显示）
const latestAnnouncement = computed(() => {
  return announcements.value.length > 0 ? announcements.value[0] : null
})

const currentConversation = computed(() => conversationStore.currentConversation)
const messages = computed(() => {
  if (!currentConversation.value) return []
  // 使用 storeToRefs 解构的 messagesMap 确保响应式追踪正常工作
  return messagesMap.value.get(String(currentConversation.value.id)) || []
})

// 虚拟滚动模式下的消息列表（包含时间分割线）
const messagesWithDividers = computed(() => {
  const result: any[] = []
  let lastDate = ''

  for (const message of messages.value) {
    const messageDate = dayjs(message.sendTime).format('YYYY-MM-DD')
    if (messageDate !== lastDate) {
      // 插入时间分割线
      result.push({
        id: `divider-${messageDate}`,
        _isDivider: true,
        _dividerText: formatMessageTime(message.sendTime)
      })
      lastDate = messageDate
    }
    result.push(message)
  }

  return result
})

// 搜索结果列表（用于下拉框显示）
const searchResultsList = computed(() => {
  const results: Array<{
    conversationId: string
    name: string
    avatar: string
    count: number
    preview: string
    isNameMatch?: boolean  // 标记是否为名称匹配
  }> = []

  const keyword = searchKeyword.value.trim().toLowerCase()
  const addedConvIds = new Set<string>()

  // 1. 先添加消息内容匹配的结果
  for (const [convIdStr, data] of messageSearchResults.value.entries()) {
    const conv = conversationStore.sortedConversations.find(c => String(c.id) === convIdStr)
    if (conv) {
      results.push({
        conversationId: convIdStr,
        name: conv.name,
        avatar: conv.avatar,
        count: data.count,
        preview: data.preview
      })
      addedConvIds.add(convIdStr)
    }
  }

  // 2. 再添加会话名称或群成员名称匹配的结果（排除已添加的）
  if (keyword) {
    for (const conv of conversationStore.sortedConversations) {
      const convIdStr = String(conv.id)
      if (addedConvIds.has(convIdStr)) continue

      // 检查会话名称是否匹配
      const nameMatch = conv.name.toLowerCase().includes(keyword)

      // 检查群成员名称是否匹配
      let memberMatch = false
      let matchedMember = ''
      if (conv.type === 'GROUP' && conv.memberNames?.length) {
        const matched = conv.memberNames.find(name => name.toLowerCase().includes(keyword))
        if (matched) {
          memberMatch = true
          matchedMember = matched
        }
      }

      if (nameMatch || memberMatch) {
        let preview = conv.type === 'GROUP' ? '群聊' : '私聊'
        if (memberMatch && !nameMatch) {
          preview = `包含成员: ${matchedMember}`
        }
        results.push({
          conversationId: convIdStr,
          name: conv.name,
          avatar: conv.avatar,
          count: 0,
          preview,
          isNameMatch: true
        })
      }
    }
  }

  return results
})

// 清除搜索
const clearSearch = () => {
  searchKeyword.value = ''
  showSearchDropdown.value = false
  messageSearchResults.value = new Map()
}

// 点击搜索结果，进入会话并定位到匹配的消息
// 将本地消息（字符串 ID 版本）转换为 Message 格式
const convertLocalStrIdToMessage = (local: LocalMessageWithStrId): Message => ({
  id: local.id as any, // 保持为字符串，避免大整数精度丢失
  conversationId: local.conversation_id as any,
  senderId: local.sender_id as any,
  senderName: local.sender_name,
  senderAvatar: local.sender_avatar,
  type: local.type as Message['type'],
  content: local.content,
  replyToId: local.reply_to_id as any,
  atUserIds: local.at_user_ids ? JSON.parse(local.at_user_ids) : undefined,
  status: local.status as Message['status'],
  sendTime: local.send_time
})

const goToSearchResult = async (result: { conversationId: string; name: string; count?: number }) => {
  // 关闭搜索下拉框
  showSearchDropdown.value = false

  // 找到对应的会话
  const conv = conversationStore.sortedConversations.find(c => String(c.id) === result.conversationId)
  if (!conv) {
    toast.error('会话不存在')
    return
  }

  // 保存当前搜索关键词
  const keyword = searchKeyword.value.trim()

  // 清除搜索框
  searchKeyword.value = ''
  messageSearchResults.value = new Map()

  // 如果是名称匹配（没有匹配消息），直接进入会话
  if (!result.count || result.count === 0) {
    selectConversation(conv)
    return
  }

  // 从本地数据库搜索匹配的消息
  const matchedMessages = await searchLocalMessages(keyword, {
    conversationId: conv.id,
    limit: 1
  })

  if (matchedMessages.length === 0) {
    // 如果没找到匹配消息，也直接进入会话
    selectConversation(conv)
    return
  }

  const targetMessageId = matchedMessages[0].id

  // 直接从本地数据库获取目标消息及其上下文
  const { messages: localMessages, targetIndex } = await getMessagesAroundTarget(
    conv.id,
    targetMessageId,
    { beforeCount: 30, afterCount: 20 }
  )

  if (localMessages.length === 0 || targetIndex === -1) {
    toast.warning('无法加载消息上下文')
    return
  }

  // 标记正在定位消息，防止自动滚动干扰
  isLocatingMessage.value = true

  // 先清空当前消息，避免旧消息干扰
  messageStore.setMessages(conv.id, [])
  await nextTick()

  // 设置新消息到 store
  const convertedMessages = localMessages.map(convertLocalStrIdToMessage)
  messageStore.setMessages(conv.id, convertedMessages)

  // 切换到目标会话（传入完整会话对象）
  conversationStore.setCurrentConversation(conv)
  currentConversation.value = conv

  // 更新路由
  router.push(`/chat/${conv.id}`)

  // 标记可能有更多历史消息
  hasMoreMessages.value = localMessages.length >= 50

  // 等待 Vue 完成 DOM 更新
  await nextTick()
  await nextTick()

  // 重置滚动位置到顶部，然后再定位
  if (messageListRef.value) {
    messageListRef.value.scrollTop = 0
  }

  await nextTick()

  // 等待 DOM 渲染完成后再查找元素
  const targetIdStr = String(targetMessageId)

  // 使用 requestAnimationFrame + 小延迟确保 DOM 渲染完成
  await new Promise<void>(resolve => {
    requestAnimationFrame(() => {
      setTimeout(resolve, 150)
    })
  })

  // 滚动到目标消息并高亮
  const messageElement = document.querySelector(`[data-message-id="${targetIdStr}"]`)
  if (messageElement) {
    messageElement.scrollIntoView({ behavior: 'instant', block: 'center' })
    highlightedMessageId.value = targetMessageId
    setTimeout(() => {
      highlightedMessageId.value = null
    }, 2000)
  }

  // 定位完成，恢复自动滚动
  setTimeout(() => {
    isLocatingMessage.value = false
  }, 500)
}

// 搜索会话和消息（使用本地数据库）
const searchConversations = async () => {
  const keyword = searchKeyword.value.trim()
  if (!keyword) {
    messageSearchResults.value = new Map()
    return
  }

  isSearching.value = true

  try {
    // 从本地数据库搜索消息
    const results = await searchMessagesByConversation(keyword)
    messageSearchResults.value = results
  } catch (error) {
    console.error('Search failed:', error)
    messageSearchResults.value = new Map()
  } finally {
    isSearching.value = false
  }
}

// 监听搜索关键词变化（防抖）
watch(searchKeyword, (newVal) => {
  if (searchTimer.value) {
    clearTimeout(searchTimer.value)
  }
  if (!newVal.trim()) {
    messageSearchResults.value = new Map()
    showSearchDropdown.value = false
    return
  }
  // 有输入时显示下拉框
  showSearchDropdown.value = true
  searchTimer.value = window.setTimeout(() => {
    searchConversations()
  }, 300)
})

// 监听 ESC 键关闭搜索下拉框
const handleSearchKeydown = (e: KeyboardEvent) => {
  if (e.key === 'Escape' && showSearchDropdown.value) {
    showSearchDropdown.value = false
  }
}

onMounted(() => {
  document.addEventListener('keydown', handleSearchKeydown)
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleSearchKeydown)
  // 清理搜索防抖定时器
  if (searchTimer.value) {
    clearTimeout(searchTimer.value)
    searchTimer.value = null
  }
})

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
    wasAtBottom.value = true  // 初次加载时重置状态
    scrollToBottom(true)  // 强制滚动到底部

    // 保存消息到本地数据库
    if (msgList.length > 0) {
      try {
        await saveMessages(msgList.map(convertToLocalMessage))
      } catch (e) {
        console.warn('Failed to save messages to local db:', e)
      }
    }

    // 标记会话已读
    if (msgList.length > 0) {
      const lastMsg = msgList[msgList.length - 1]
      // 清空会话未读计数
      await conversationApi.markAsRead(conversation.id, lastMsg.id)
      conversationStore.updateConversation(conversation.id, { unreadCount: 0 })
      // 标记所有消息已读（更新 ES 中的已读状态，触发已读回执）
      messageApi.markAllAsRead(conversation.id).catch(console.error)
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

      // 保存消息到本地数据库
      try {
        await saveMessages(olderMessages.map(convertToLocalMessage))
      } catch (e) {
        console.warn('Failed to save messages to local db:', e)
      }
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
    // 使用 getOrCreatePrivateConversation 更可靠
    const conversation = await conversationApi.getOrCreatePrivateConversation(member.userId)
    // 确保会话列表中有这个会话
    conversationStore.addConversation(conversation)
    router.push(`/chat/${conversation.id}`)
  } catch (error: any) {
    console.error('创建私聊失败:', error)
    toast.error(error.response?.data?.message || error.message || '创建私聊失败')
  }
}

// 添加好友
const addFriend = async (member: GroupMember) => {
  memberMenuVisible.value = false
  try {
    await userApi.sendFriendRequest(member.userId, '来自群聊的好友请求')
    toast.success('好友请求已发送')
    await loadFriends()
  } catch (error: any) {
    toast.error(error.response?.data?.message || '发送好友请求失败')
  }
}

// 查看资料
const viewProfile = (member: GroupMember) => {
  memberMenuVisible.value = false
  profileMember.value = member
  showProfileModal.value = true
}

// 关闭用户资料弹窗
const closeProfileModal = () => {
  showProfileModal.value = false
  profileMember.value = null
}

// 从资料弹窗发起私聊
const startPrivateChatFromProfile = async () => {
  if (!profileMember.value) return
  closeProfileModal()
  await startPrivateChat(profileMember.value)
}

// 从资料弹窗添加好友
const addFriendFromProfile = async () => {
  if (!profileMember.value) return
  closeProfileModal()
  await addFriend(profileMember.value)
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
    toast.success('群名修改成功')
  } catch (error: any) {
    toast.error(error.response?.data?.message || '修改群名失败')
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

// @提醒过滤成员列表
const filteredMentionMembers = computed(() => {
  if (!mentionSearchKeyword.value) {
    return groupMembers.value.filter(m => m.userId !== userStore.user?.id)
  }
  const keyword = mentionSearchKeyword.value.toLowerCase()
  return groupMembers.value.filter(m =>
    m.userId !== userStore.user?.id &&
    (m.nickname?.toLowerCase().includes(keyword) || m.groupNickname?.toLowerCase().includes(keyword))
  )
})

// 邀请成员
const inviteMembers = async () => {
  if (!currentConversation.value || selectedFriendsToInvite.value.length === 0) return
  try {
    await conversationApi.addGroupMembers(currentConversation.value.id, selectedFriendsToInvite.value)
    showInviteModal.value = false
    toast.success('邀请成功')
    await loadGroupMembers(currentConversation.value.id)
  } catch (error: any) {
    toast.error(error.response?.data?.message || '邀请失败')
  }
}

// 显示消息操作菜单
const showMessageMenu = (event: MouseEvent, message: Message) => {
  selectedMessage.value = message
  messageMenuPosition.value = { x: event.clientX, y: event.clientY }
  messageMenuVisible.value = true
}

// 判断是否可以撤回消息（自己的消息且2分钟内）
const canRevokeMessage = (message: Message | null) => {
  if (!message) return false
  if (message.type === 'REVOKED') return false
  if (String(message.senderId) !== String(userStore.user?.id)) return false
  const sendTime = new Date(message.sendTime).getTime()
  const now = Date.now()
  return now - sendTime < 2 * 60 * 1000 // 2分钟
}

// 撤回消息
const revokeMessage = async () => {
  messageMenuVisible.value = false
  if (!selectedMessage.value || !currentConversation.value) return

  try {
    await messageApi.revokeMessage(selectedMessage.value.id)
    // 直接移除消息
    messageStore.removeMessage(
      currentConversation.value.id,
      selectedMessage.value.id
    )
  } catch (error: any) {
    toast.error(error.response?.data?.message || '撤回失败')
  }
}

// 复制消息
const copyMessage = async () => {
  messageMenuVisible.value = false
  if (!selectedMessage.value) return

  try {
    const { writeText } = await import('@tauri-apps/plugin-clipboard-manager')
    await writeText(selectedMessage.value.content)
  } catch {
    try {
      await navigator.clipboard.writeText(selectedMessage.value.content)
    } catch {
      console.error('复制失败')
    }
  }
}

// 删除消息（仅本地删除）
const deleteMessage = async () => {
  messageMenuVisible.value = false
  if (!selectedMessage.value || !currentConversation.value) return

  const confirmed = await confirm({ message: '确定要删除这条消息吗？', type: 'danger', confirmText: '删除' })
  if (!confirmed) return

  try {
    await messageApi.deleteMessage(selectedMessage.value.id)
    messageStore.removeMessage(currentConversation.value.id, selectedMessage.value.id)
  } catch (error: any) {
    toast.error(error.response?.data?.message || '删除失败')
  }
}

// 进入多选模式
const enterMultiSelectMode = () => {
  messageMenuVisible.value = false
  isMultiSelectMode.value = true
  selectedMessages.value = []
  // 如果当前有选中的消息，自动选中它
  if (selectedMessage.value) {
    selectedMessages.value.push(selectedMessage.value)
  }
}

// 退出多选模式
const exitMultiSelectMode = () => {
  isMultiSelectMode.value = false
  selectedMessages.value = []
}

// 切换消息选中状态
const toggleMessageSelection = (message: Message) => {
  const index = selectedMessages.value.findIndex(m => m.id === message.id)
  if (index >= 0) {
    selectedMessages.value.splice(index, 1)
  } else {
    // 最多选择20条
    if (selectedMessages.value.length < 20) {
      selectedMessages.value.push(message)
    }
  }
}

// 检查消息是否被选中
const isMessageSelected = (message: Message) => {
  return selectedMessages.value.some(m => m.id === message.id)
}

// 打开转发弹窗
const openForwardDialog = (messages: Message[]) => {
  messageMenuVisible.value = false
  // 按时间排序
  forwardMessages.value = [...messages].sort((a, b) =>
    new Date(a.sendTime).getTime() - new Date(b.sendTime).getTime()
  )
  showForwardDialog.value = true
}

// 转发选中的消息
const forwardSelectedMessages = () => {
  if (selectedMessages.value.length === 0) return
  openForwardDialog(selectedMessages.value)
}

// 转发成功回调
const handleForwardSuccess = () => {
  toast.success('转发成功')
  exitMultiSelectMode()
}

// @提醒相关函数（带防抖）
let mentionInputTimer: number | null = null
const handleInputForMention = (e: Event) => {
  // 使用防抖减少频繁的字符串处理
  if (mentionInputTimer) clearTimeout(mentionInputTimer)
  mentionInputTimer = window.setTimeout(() => {
    const textarea = e.target as HTMLTextAreaElement
    const text = textarea.value
    const cursorPos = textarea.selectionStart

    // 检查光标前是否有 @
    const textBeforeCursor = text.slice(0, cursorPos)
    const lastAtIndex = textBeforeCursor.lastIndexOf('@')

    if (lastAtIndex !== -1) {
      const textAfterAt = textBeforeCursor.slice(lastAtIndex + 1)
      // 如果 @ 后面没有空格，显示提醒选择器
      if (!textAfterAt.includes(' ') && currentConversation.value?.type === 'GROUP') {
        mentionSearchKeyword.value = textAfterAt
        showMentionPicker.value = true
        return
      }
    }
    showMentionPicker.value = false
  }, 100)
}

const selectMention = (member: GroupMember) => {
  if (!inputRef.value) return

  const text = inputMessage.value
  const cursorPos = inputRef.value.selectionStart
  const textBeforeCursor = text.slice(0, cursorPos)
  const lastAtIndex = textBeforeCursor.lastIndexOf('@')

  if (lastAtIndex !== -1) {
    // 替换 @ 后的文字为用户昵称
    const beforeAt = text.slice(0, lastAtIndex)
    const afterCursor = text.slice(cursorPos)
    const displayName = member.groupNickname || member.nickname
    inputMessage.value = `${beforeAt}@${displayName} ${afterCursor}`

    // 添加到已提醒用户列表（避免重复）
    if (!mentionedUsers.value.find(u => u.id === member.userId)) {
      mentionedUsers.value.push({ id: member.userId, nickname: displayName })
    }
  }

  showMentionPicker.value = false
  inputRef.value.focus()
}

// 提取消息中的 @用户ID列表
const extractMentionedUserIds = (): number[] => {
  return mentionedUsers.value.map(u => u.id)
}

// 触发 @提醒
const triggerMention = () => {
  inputMessage.value += '@'
  mentionSearchKeyword.value = ''
  showMentionPicker.value = true
  inputRef.value?.focus()
}

// 设置回复消息
const setReplyMessage = (message: Message) => {
  replyToMessage.value = message
  inputRef.value?.focus()
}

// 取消回复
const cancelReply = () => {
  replyToMessage.value = null
}

// 打开群公告弹窗
const openAnnouncementModal = async () => {
  showAnnouncementModal.value = true
  await loadAnnouncements()
}

// 加载群公告
const loadAnnouncements = async () => {
  if (!currentConversation.value) return
  loadingAnnouncements.value = true
  try {
    // 获取群组ID
    const groupInfo = await conversationApi.getGroupInfo(currentConversation.value.id)
    if (groupInfo) {
      announcements.value = await groupApi.getAnnouncements(groupInfo.id)
    }
  } catch (error) {
    console.error('加载公告失败:', error)
    announcements.value = []
  } finally {
    loadingAnnouncements.value = false
  }
}

// 发布群公告
const createAnnouncement = async () => {
  if (!currentConversation.value || !newAnnouncementContent.value.trim()) return

  try {
    const groupInfo = await conversationApi.getGroupInfo(currentConversation.value.id)
    if (groupInfo) {
      const announcement = await groupApi.createAnnouncement(groupInfo.id, newAnnouncementContent.value.trim())
      announcements.value.unshift(announcement)
      newAnnouncementContent.value = ''
    }
  } catch (error: any) {
    toast.error(error.response?.data?.message || '发布公告失败')
  }
}

// 删除群公告
const deleteAnnouncement = async (announcementId: number) => {
  if (!currentConversation.value) return
  const confirmed = await confirm({ message: '确定要删除这条公告吗？', type: 'danger', confirmText: '删除' })
  if (!confirmed) return

  try {
    const groupInfo = await conversationApi.getGroupInfo(currentConversation.value.id)
    if (groupInfo) {
      await groupApi.deleteAnnouncement(groupInfo.id, announcementId)
      announcements.value = announcements.value.filter(a => a.id !== announcementId)
    }
  } catch (error: any) {
    toast.error(error.response?.data?.message || '删除公告失败')
  }
}

// ==================== 群组共享文件 ====================

// 加载群文件列表
const loadGroupFiles = async () => {
  if (!currentConversation.value) return

  loadingGroupFiles.value = true
  try {
    groupFiles.value = await groupApi.getFilesByConversationId(currentConversation.value.id)
  } catch (error: any) {
    console.error('加载群文件失败:', error)
    toast.error('加载群文件失败')
  } finally {
    loadingGroupFiles.value = false
  }
}

// 上传群文件
const handleGroupFileUpload = async (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file || !currentConversation.value) return

  // 文件大小限制 100MB
  const maxSize = 100 * 1024 * 1024
  if (file.size > maxSize) {
    toast.error('文件大小不能超过100MB')
    input.value = ''
    return
  }

  uploadingGroupFile.value = true
  try {
    const uploadedFile = await groupApi.uploadFileByConversationId(currentConversation.value.id, file)
    groupFiles.value.unshift(uploadedFile)
    toast.success('文件上传成功')
  } catch (error: any) {
    console.error('上传群文件失败:', error)
    toast.error(error.response?.data?.message || '文件上传失败')
  } finally {
    uploadingGroupFile.value = false
    input.value = ''
  }
}

// 下载群文件
const downloadGroupFile = async (file: GroupFile) => {
  if (!currentConversation.value) return

  try {
    // 获取下载URL
    const downloadUrl = await groupApi.getFileDownloadUrl(currentConversation.value.id, file.id)

    // 弹出保存对话框让用户选择保存位置
    const savePath = await save({
      defaultPath: file.fileName
    })

    if (!savePath) {
      // 用户取消了保存
      return
    }

    // 下载文件内容
    toast.info('正在下载...')
    const response = await fetch(downloadUrl)
    if (!response.ok) {
      throw new Error('下载失败')
    }

    // 获取文件内容并写入本地
    const arrayBuffer = await response.arrayBuffer()
    await writeFile(savePath, new Uint8Array(arrayBuffer))

    toast.success('文件下载成功')
  } catch (error: any) {
    console.error('下载文件失败:', error)
    toast.error(error.message || '下载文件失败')
  }
}

// 检查是否可以删除文件（上传者本人 或 管理员/群主）
const canDeleteGroupFile = (file: GroupFile): boolean => {
  const userId = userStore.user?.id
  if (!userId) return false
  // 上传者本人可以删除
  if (file.uploaderId === userId) return true
  // 管理员和群主可以删除
  return myRole.value === 'OWNER' || myRole.value === 'ADMIN'
}

// 删除群文件
const deleteGroupFile = async (file: GroupFile) => {
  if (!currentConversation.value) return
  const confirmed = await confirm({ message: '确定要删除这个文件吗？', type: 'danger', confirmText: '删除' })
  if (!confirmed) return

  try {
    await groupApi.deleteFile(currentConversation.value.id, file.id)
    groupFiles.value = groupFiles.value.filter(f => f.id !== file.id)
    toast.success('文件已删除')
  } catch (error: any) {
    console.error('删除群文件失败:', error)
    toast.error(error.response?.data?.message || '删除失败')
  }
}

// 获取文件图标背景色
const getFileIconBg = (mimeType: string): string => {
  if (!mimeType) return 'bg-gray-400'
  const type = mimeType.toLowerCase()
  if (type.startsWith('image/')) return 'bg-emerald-500'
  if (type.startsWith('video/')) return 'bg-purple-500'
  if (type.startsWith('audio/')) return 'bg-pink-500'
  if (type.includes('pdf')) return 'bg-red-500'
  if (type.includes('word') || type.includes('document') || type.includes('msword')) return 'bg-blue-500'
  if (type.includes('excel') || type.includes('spreadsheet') || type.includes('sheet')) return 'bg-green-600'
  if (type.includes('powerpoint') || type.includes('presentation')) return 'bg-orange-500'
  if (type.includes('zip') || type.includes('rar') || type.includes('7z') || type.includes('tar') || type.includes('compressed') || type.includes('archive')) return 'bg-amber-600'
  if (type.includes('text') || type.includes('plain')) return 'bg-slate-500'
  if (type.includes('json') || type.includes('xml') || type.includes('javascript') || type.includes('css') || type.includes('html')) return 'bg-cyan-500'
  return 'bg-gray-400'
}

// 获取文件图标 SVG
const getFileIconSvg = (mimeType: string): string => {
  const type = mimeType?.toLowerCase() || ''

  // 图片
  if (type.startsWith('image/')) {
    return `<svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"/></svg>`
  }
  // 视频
  if (type.startsWith('video/')) {
    return `<svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15 10l4.553-2.276A1 1 0 0121 8.618v6.764a1 1 0 01-1.447.894L15 14M5 18h8a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v8a2 2 0 002 2z"/></svg>`
  }
  // 音频
  if (type.startsWith('audio/')) {
    return `<svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9 19V6l12-3v13M9 19c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zm12-3c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2z"/></svg>`
  }
  // PDF
  if (type.includes('pdf')) {
    return `<svg class="w-5 h-5 text-white" viewBox="0 0 24 24" fill="currentColor"><path d="M7 2a2 2 0 00-2 2v16a2 2 0 002 2h10a2 2 0 002-2V8l-6-6H7zm7 1.5L18.5 8H14V3.5zM9 13h1.5v4.5H9V13zm3 0h1.5v4.5H12V13zm3 0h1.5v4.5H15V13z"/></svg>`
  }
  // Word
  if (type.includes('word') || type.includes('document') || type.includes('msword')) {
    return `<svg class="w-5 h-5 text-white" viewBox="0 0 24 24" fill="currentColor"><path d="M6 2a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8l-6-6H6zm7 1.5L17.5 8H13V3.5zM8 13l1.5 5 1.5-5h1l1.5 5 1.5-5h1l-2 6h-1l-1.5-4.5L10 19H9l-2-6h1z"/></svg>`
  }
  // Excel
  if (type.includes('excel') || type.includes('spreadsheet') || type.includes('sheet')) {
    return `<svg class="w-5 h-5 text-white" viewBox="0 0 24 24" fill="currentColor"><path d="M6 2a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8l-6-6H6zm7 1.5L17.5 8H13V3.5zM8 12h2v2H8v-2zm0 3h2v2H8v-2zm3-3h2v2h-2v-2zm0 3h2v2h-2v-2zm3-3h2v2h-2v-2zm0 3h2v2h-2v-2z"/></svg>`
  }
  // PPT
  if (type.includes('powerpoint') || type.includes('presentation')) {
    return `<svg class="w-5 h-5 text-white" viewBox="0 0 24 24" fill="currentColor"><path d="M6 2a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8l-6-6H6zm7 1.5L17.5 8H13V3.5zM9 12h3a2 2 0 110 4h-2v2H9v-6zm1 3h2a1 1 0 100-2h-2v2z"/></svg>`
  }
  // 压缩包
  if (type.includes('zip') || type.includes('rar') || type.includes('7z') || type.includes('tar') || type.includes('compressed') || type.includes('archive')) {
    return `<svg class="w-5 h-5 text-white" viewBox="0 0 24 24" fill="currentColor"><path d="M6 2a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8l-6-6H6zm7 1.5L17.5 8H13V3.5zM11 10h2v2h-2v-2zm0 3h2v2h-2v-2zm0 3h2v2h-2v-2z"/></svg>`
  }
  // 代码文件
  if (type.includes('json') || type.includes('xml') || type.includes('javascript') || type.includes('css') || type.includes('html')) {
    return `<svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4"/></svg>`
  }
  // 默认文件
  return `<svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M7 21h10a2 2 0 002-2V9.414a1 1 0 00-.293-.707l-5.414-5.414A1 1 0 0012.586 3H7a2 2 0 00-2 2v14a2 2 0 002 2z"/></svg>`
}

// 格式化文件大小
const formatFileSize = (bytes: number): string => {
  if (!bytes || bytes === 0) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(1024))
  return (bytes / Math.pow(1024, i)).toFixed(i > 0 ? 1 : 0) + ' ' + units[i]
}

// 移除成员
const removeMember = async (member: GroupMember) => {
  memberMenuVisible.value = false
  if (!currentConversation.value) return
  const confirmed = await confirm({ message: `确定要将 ${member.nickname} 移出群组吗？`, type: 'warning', confirmText: '移出' })
  if (!confirmed) return
  try {
    await conversationApi.removeGroupMember(currentConversation.value.id, member.userId)
    toast.success('已移除成员')
    await loadGroupMembers(currentConversation.value.id)
  } catch (error: any) {
    toast.error(error.response?.data?.message || '移除失败')
  }
}

// 退出群组
const handleLeaveGroup = async () => {
  if (!currentConversation.value) return
  const confirmed = await confirm({ message: '确定要退出该群组吗？', type: 'warning', confirmText: '退出' })
  if (!confirmed) return
  const convId = currentConversation.value.id
  try {
    await conversationApi.leaveGroup(convId)
    toast.success('已退出群组')
    conversationStore.removeConversation(convId)
    router.push('/chat')
  } catch (error: any) {
    toast.error(error.response?.data?.message || '退出失败')
  }
}

// 解散群组
const handleDissolveGroup = async () => {
  if (!currentConversation.value) return
  const confirmed = await confirm({ message: '确定要解散该群组吗？此操作不可恢复！', type: 'danger', confirmText: '解散' })
  if (!confirmed) return
  const convId = currentConversation.value.id
  try {
    await conversationApi.dissolveGroup(convId)
    toast.success('群组已解散')
    conversationStore.removeConversation(convId)
    router.push('/chat')
  } catch (error: any) {
    toast.error(error.response?.data?.message || '解散失败')
  }
}

// 发送消息（乐观更新）
const sendMessage = async () => {
  if (!inputMessage.value.trim() || !currentConversation.value || sending.value) return

  const content = inputMessage.value.trim()
  const atUserIds = extractMentionedUserIds()
  const replyToId = replyToMessage.value?.id
  const replyTo = replyToMessage.value
  const conversationId = currentConversation.value.id

  // 生成临时 ID 和渲染 key
  const tempId = `temp_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
  const renderKey = `render_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`

  // 立即清空输入
  inputMessage.value = ''
  mentionedUsers.value = []
  replyToMessage.value = null
  sending.value = true

  // 乐观更新：立即显示消息
  const tempMessage = {
    id: tempId,
    _renderKey: renderKey,  // 用于 TransitionGroup 的稳定 key
    conversationId,
    senderId: userStore.user?.id,
    senderName: userStore.user?.nickname,
    senderAvatar: userStore.user?.avatar,
    type: 'TEXT',
    content,
    atUserIds: atUserIds.length > 0 ? atUserIds : undefined,
    replyToId,
    replyTo: replyTo ? {
      id: replyTo.id,
      content: replyTo.content,
      type: replyTo.type,
      senderName: replyTo.senderName,
    } : undefined,
    status: 'SENDING',
    sendTime: new Date().toISOString(),
    isNew: false,  // 不触发新消息动画
  }

  messageStore.addMessage(conversationId, tempMessage)
  scrollToBottom(true)

  try {
    const message = await messageApi.sendMessage({
      conversationId,
      type: 'TEXT',
      content,
      atUserIds: atUserIds.length > 0 ? atUserIds : undefined,
      replyToId,
    })

    // 用服务器返回的消息替换临时消息（保留 _renderKey 避免 TransitionGroup 动画闪烁）
    messageStore.replaceMessage(conversationId, tempId, { ...message, _renderKey: renderKey, isNew: false })

    // 保存消息到本地数据库
    try {
      await saveMessages([convertToLocalMessage(message)])
    } catch (e) {
      console.warn('Failed to save message to local db:', e)
    }
  } catch (error) {
    console.error('Failed to send message:', error)
    // 标记消息发送失败
    messageStore.updateMessage(conversationId, tempId, { status: 'FAILED' })
    toast.error('消息发送失败')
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

// 判断是否在底部（允许一定的误差）
const isAtBottom = () => {
  if (!messageListRef.value) return true
  const { scrollTop, scrollHeight, clientHeight } = messageListRef.value
  // 距离底部 100px 以内都算在底部
  return scrollHeight - scrollTop - clientHeight < 100
}

// 记录用户是否在底部
const wasAtBottom = ref(true)
const isLocatingMessage = ref(false) // 是否正在定位消息，防止自动滚动干扰

// 监听滚动事件，使用 requestAnimationFrame 节流
let scrollRafId: number | null = null
const handleScroll = () => {
  if (scrollRafId) return
  scrollRafId = requestAnimationFrame(() => {
    wasAtBottom.value = isAtBottom()
    scrollRafId = null
  })
}

// 滚动到底部
const scrollToBottom = (force = false) => {
  const doScroll = () => {
    if (messageListRef.value && (force || wasAtBottom.value)) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
      wasAtBottom.value = true
    }
  }

  // 多次尝试滚动，确保 DOM 完全更新
  nextTick(doScroll)
  setTimeout(doScroll, 100)
  setTimeout(doScroll, 300)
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

// 格式化搜索结果时间
const formatSearchTime = (time: string) => {
  if (!time) return ''
  const date = dayjs(time)
  const today = dayjs().startOf('day')

  if (date.isSame(today, 'day')) {
    return date.format('HH:mm')
  } else if (date.isSame(today.subtract(1, 'day'), 'day')) {
    return `昨天 ${date.format('HH:mm')}`
  } else if (date.isAfter(today.startOf('year'))) {
    return date.format('MM-DD HH:mm')
  } else {
    return date.format('YYYY-MM-DD HH:mm')
  }
}

// 打开历史消息弹窗
const openHistoryModal = () => {
  showHistoryModal.value = true
  historySearchKeyword.value = ''
  historyFilterType.value = ''
  historyPage.value = 0
  historyMessages.value = []
  historyHasMore.value = true
  loadHistoryMessages()
}

// ==================== 代码片段功能 ====================

// 打开代码片段弹窗
const openCodeModal = () => {
  if (!currentConversation.value) {
    toast.warning('请先选择一个会话')
    return
  }
  showCodeModal.value = true
  codeContent.value = ''
  codeLanguage.value = 'auto'
  codeTitle.value = ''
}

// 关闭代码片段弹窗
const closeCodeModal = () => {
  showCodeModal.value = false
  codeContent.value = ''
  codeLanguage.value = 'auto'
  codeTitle.value = ''
}

// 发送代码消息
const sendCodeMessage = async () => {
  if (!currentConversation.value || !codeContent.value.trim() || sendingCode.value) return

  sendingCode.value = true

  try {
    // 如果选择自动识别，使用 detectLanguage 函数
    let language = codeLanguage.value
    if (language === 'auto') {
      language = detectLanguage(codeContent.value)
    }

    // 调用后端 API 发送代码消息
    const message = await messageApi.sendCode({
      conversationId: currentConversation.value.id,
      language,
      code: codeContent.value,
      title: codeTitle.value || undefined
    })

    // 添加到消息列表
    messageStore.addMessage(currentConversation.value.id, {
      ...message,
      senderName: userStore.user?.nickname,
      senderAvatar: userStore.user?.avatar
    })

    // 保存到本地数据库
    saveMessages([{
      id: message.id,
      conversation_id: message.conversationId,
      sender_id: message.senderId,
      sender_name: userStore.user?.nickname,
      sender_avatar: userStore.user?.avatar,
      type: message.type,
      content: message.content,
      send_time: message.sendTime
    }]).catch(e => console.warn('Failed to save code message:', e))

    // 更新会话最后消息
    conversationStore.updateConversation(currentConversation.value.id, {
      lastMessage: message,
      lastMessageTime: message.sendTime
    })

    // 滚动到底部
    await nextTick()
    scrollToBottom()

    // 关闭弹窗
    closeCodeModal()
    toast.success('代码发送成功')
  } catch (error: any) {
    toast.error(error.message || '发送失败')
  } finally {
    sendingCode.value = false
  }
}

// 加载历史消息（使用本地数据库搜索）
const loadHistoryMessages = async () => {
  if (!currentConversation.value || historyLoading.value) return

  historyLoading.value = true
  historyPage.value = 0

  try {
    const keyword = historySearchKeyword.value.trim()
    const filterType = historyFilterType.value

    // 优先从本地数据库搜索
    const results = await searchLocalMessages(keyword || '', {
      conversationId: currentConversation.value.id,
      messageType: filterType || undefined,
      limit: 200
    })

    if (results.length > 0 || keyword || filterType) {
      // 有搜索结果或有筛选条件时，使用本地搜索结果
      historyMessages.value = results.map(m => ({
        id: m.id,
        conversationId: m.conversation_id,
        senderId: m.sender_id,
        senderName: m.sender_name,
        senderAvatar: m.sender_avatar,
        type: m.type,
        content: m.content,
        sendTime: m.send_time,
        highlightContent: keyword && m.type === 'TEXT' ? highlightKeyword(m.content || '', keyword) : null
      }))
      historyHasMore.value = false
    } else {
      // 没有关键词和类型筛选，尝试从本地加载所有消息
      const allLocalMessages = await searchLocalMessages('', {
        conversationId: currentConversation.value.id,
        limit: 200
      })

      if (allLocalMessages.length > 0) {
        historyMessages.value = allLocalMessages.map(m => ({
          id: m.id,
          conversationId: m.conversation_id,
          senderId: m.sender_id,
          senderName: m.sender_name,
          senderAvatar: m.sender_avatar,
          type: m.type,
          content: m.content,
          sendTime: m.send_time,
          highlightContent: null
        }))
        historyHasMore.value = allLocalMessages.length >= 200
      } else {
        // 本地没有消息，从服务器加载
        const msgList = await messageApi.getMessages(currentConversation.value.id, {
          limit: 50
        })
        historyMessages.value = [...msgList].reverse() // 按时间倒序显示
        historyHasMore.value = msgList.length === 50
      }
    }
  } catch (error: any) {
    toast.error(error.message || '加载失败')
  } finally {
    historyLoading.value = false
  }
}

// 高亮关键词
const highlightKeyword = (text: string, keyword: string): string => {
  if (!text || !keyword) return text
  const regex = new RegExp(`(${keyword.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')})`, 'gi')
  return text.replace(regex, '<em class="text-primary-500 font-medium not-italic">$1</em>')
}

// 查看历史记录中的代码片段
const viewHistoryCode = (content: string) => {
  try {
    const parsed = JSON.parse(content)
    historyCodePreview.value = {
      show: true,
      content: parsed.code || content,
      language: parsed.language || 'auto',
      title: parsed.title
    }
  } catch {
    // 降级处理，直接显示内容
    historyCodePreview.value = {
      show: true,
      content: content,
      language: 'auto',
      title: undefined
    }
  }
}

// 关闭历史代码预览
const closeHistoryCodePreview = () => {
  historyCodePreview.value = {
    show: false,
    content: '',
    language: '',
    title: undefined
  }
}

// 获取转发消息标题
const getForwardTitle = (content: string): string => {
  try {
    const parsed = JSON.parse(content)
    return parsed.title || '聊天记录'
  } catch {
    return '聊天记录'
  }
}

// 查看历史记录中的转发消息
const historyForwardPreview = ref<{
  show: boolean
  title: string
  messages: any[]
}>({
  show: false,
  title: '',
  messages: []
})

const viewHistoryForward = (content: string) => {
  try {
    const parsed = JSON.parse(content)
    historyForwardPreview.value = {
      show: true,
      title: parsed.title || '聊天记录',
      messages: parsed.messages || []
    }
  } catch {
    historyForwardPreview.value = {
      show: true,
      title: '聊天记录',
      messages: []
    }
  }
}

// 关闭历史转发预览
const closeHistoryForwardPreview = () => {
  historyForwardPreview.value = {
    show: false,
    title: '',
    messages: []
  }
}

// 格式化转发消息中的时间
const formatForwardTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const isToday = date.toDateString() === now.toDateString()
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  if (isToday) {
    return `${hours}:${minutes}`
  }
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${month}/${day} ${hours}:${minutes}`
}

// 获取转发消息预览文本
const getForwardMessagePreview = (msg: any): string => {
  switch (msg.type) {
    case 'IMAGE':
      return '[图片]'
    case 'FILE':
      return '[文件]'
    case 'CODE':
      return '[代码]'
    case 'FORWARD':
      return '[聊天记录]'
    default:
      return msg.content?.length > 50 ? msg.content.substring(0, 50) + '...' : (msg.content || '')
  }
}

// 复制历史代码
const copyHistoryCode = async () => {
  const code = historyCodePreview.value.content
  if (!code) return

  try {
    const { writeText } = await import('@tauri-apps/plugin-clipboard-manager')
    await writeText(code)
    toast.success('代码已复制')
  } catch {
    try {
      await navigator.clipboard.writeText(code)
      toast.success('代码已复制')
    } catch {
      try {
        const textarea = document.createElement('textarea')
        textarea.value = code
        textarea.style.position = 'fixed'
        textarea.style.left = '-9999px'
        document.body.appendChild(textarea)
        textarea.select()
        document.execCommand('copy')
        document.body.removeChild(textarea)
        toast.success('代码已复制')
      } catch {
        toast.error('复制失败')
      }
    }
  }
}

// 获取历史代码高亮后的 HTML
const historyCodeHighlighted = computed(() => {
  if (!historyCodePreview.value.content) return ''
  const result = highlightCode(historyCodePreview.value.content, historyCodePreview.value.language)
  return result.html
})

// 获取历史代码语言名称
const historyCodeLanguageName = computed(() => {
  return getLanguageName(historyCodePreview.value.language || 'auto')
})

// 获取历史代码行数
const historyCodeLineCount = computed(() => {
  return (historyCodePreview.value.content || '').split('\n').length
})

// 处理搜索输入（防抖）
const handleHistorySearch = () => {
  if (historySearchTimer.value) {
    clearTimeout(historySearchTimer.value)
  }
  historySearchTimer.value = window.setTimeout(() => {
    loadHistoryMessages()
  }, 300)
}

// 加载更多历史消息
const loadMoreHistory = async () => {
  // 搜索/过滤模式下不需要加载更多（已经加载全部）
  if (historySearchKeyword.value.trim() || historyFilterType.value) return
  if (!currentConversation.value || historyLoading.value || !historyHasMore.value) return

  historyLoading.value = true

  try {
    // 加载更早的消息
    const oldestMessage = historyMessages.value[historyMessages.value.length - 1]
    if (oldestMessage) {
      const msgList = await messageApi.getMessages(currentConversation.value.id, {
        beforeMessageId: oldestMessage.id,
        limit: 50
      })
      historyMessages.value.push(...[...msgList].reverse())
      historyHasMore.value = msgList.length === 50
    }
  } catch (error: any) {
    toast.error(error.message || '加载失败')
  } finally {
    historyLoading.value = false
  }
}

// 处理历史列表滚动
const handleHistoryScroll = () => {
  if (!historyListRef.value) return
  const { scrollTop, scrollHeight, clientHeight } = historyListRef.value
  // 滚动到底部附近时加载更多
  if (scrollHeight - scrollTop - clientHeight < 50 && !historyLoading.value && historyHasMore.value) {
    loadMoreHistory()
  }
}

// 定位到指定消息
const locateMessage = async (messageId: number | string) => {
  showHistoryModal.value = false

  // 使用字符串比较，避免大整数精度问题
  const targetIdStr = String(messageId)

  // 检查消息是否在当前列表中
  let messageIndex = messages.value.findIndex(m => String(m.id) === targetIdStr)

  if (messageIndex === -1) {
    // 消息不在当前列表中，尝试加载更多历史消息
    // 持续加载直到找到目标消息或没有更多消息
    let attempts = 0
    const maxAttempts = 20

    while (messageIndex === -1 && hasMoreMessages.value && attempts < maxAttempts) {
      const currentMessages = messages.value
      const oldestMessage = currentMessages[0]
      if (!oldestMessage) break

      try {
        const olderMessages = await messageApi.getMessages(currentConversation.value!.id, {
          beforeMessageId: oldestMessage.id,
          limit: 50
        })

        if (olderMessages.length > 0) {
          messageStore.prependMessages(currentConversation.value!.id, olderMessages)
          // 保存到本地数据库
          await saveMessages(olderMessages.map(convertToLocalMessage))
        }
        hasMoreMessages.value = olderMessages.length === 50

        // 重新检查消息是否在列表中（使用字符串比较）
        messageIndex = messages.value.findIndex(m => String(m.id) === targetIdStr)
      } catch (error) {
        console.error('Failed to load more messages:', error)
        break
      }

      attempts++
    }

    if (messageIndex === -1) {
      toast.warning('该消息较早，无法定位')
      return
    }
  }

  // 滚动到消息位置
  await nextTick()
  const actualMessage = messages.value[messageIndex]
  const messageElement = document.querySelector(`[data-message-id="${actualMessage.id}"]`)
  if (messageElement) {
    messageElement.scrollIntoView({ behavior: 'smooth', block: 'center' })
    highlightedMessageId.value = actualMessage.id
    setTimeout(() => {
      highlightedMessageId.value = null
    }, 2000)
  }
}

// 表情选择处理
const handleEmojiSelect = (emoji: string) => {
  inputMessage.value += emoji
  showEmojiPicker.value = false
  inputRef.value?.focus()
}

// 点击其他地方关闭表情选择器
const handleClickOutside = (e: MouseEvent) => {
  const target = e.target as HTMLElement
  if (!target.closest('.emoji-picker') && !target.closest('.toolbar-btn')) {
    showEmojiPicker.value = false
  }
}

// 上传图片
const handleUploadImage = () => {
  imageInputRef.value?.click()
}

// 上传文件
const handleUploadFile = () => {
  fileInputRef.value?.click()
}

// 处理图片选择
const handleImageChange = async (e: Event) => {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file || !currentConversation.value) return

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    toast.warning('请选择图片文件')
    return
  }

  // 验证文件大小 (10MB)
  if (file.size > 10 * 1024 * 1024) {
    toast.warning('图片大小不能超过 10MB')
    return
  }

  uploading.value = true
  try {
    // 上传文件
    const fileInfo = await fileApi.upload(file)

    // 发送图片消息
    const message = await messageApi.sendMessage({
      conversationId: currentConversation.value.id,
      type: 'IMAGE',
      content: fileInfo.url,
    })

    messageStore.addMessage(currentConversation.value.id, { ...message, isNew: true })
    scrollToBottom(true)

    // 保存消息到本地数据库
    try {
      await saveMessages([convertToLocalMessage(message)])
    } catch (e) {
      console.warn('Failed to save message to local db:', e)
    }
  } catch (error: any) {
    console.error('Failed to upload image:', error)
    toast.error(error.response?.data?.message || '图片上传失败')
  } finally {
    uploading.value = false
    // 清空 input 以便可以重复选择同一文件
    input.value = ''
  }
}

// 处理文件选择
const handleFileChange = async (e: Event) => {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file || !currentConversation.value) return

  // 验证文件大小 (100MB)
  if (file.size > 100 * 1024 * 1024) {
    toast.warning('文件大小不能超过 100MB')
    return
  }

  uploading.value = true
  try {
    // 上传文件
    const fileInfo = await fileApi.upload(file)

    // 发送文件消息，内容为 JSON 格式的文件信息
    const message = await messageApi.sendMessage({
      conversationId: currentConversation.value.id,
      type: 'FILE',
      content: JSON.stringify({
        name: file.name,
        size: file.size,
        url: fileInfo.url,
        type: file.type,
      }),
    })

    messageStore.addMessage(currentConversation.value.id, { ...message, isNew: true })
    scrollToBottom(true)

    // 保存消息到本地数据库
    try {
      await saveMessages([convertToLocalMessage(message)])
    } catch (e) {
      console.warn('Failed to save message to local db:', e)
    }
  } catch (error: any) {
    console.error('Failed to upload file:', error)
    toast.error(error.response?.data?.message || '文件上传失败')
  } finally {
    uploading.value = false
    // 清空 input 以便可以重复选择同一文件
    input.value = ''
  }
}

// 右键菜单
const showContextMenu = (e: MouseEvent, conversation: Conversation) => {
  selectedConversation.value = conversation
  conversationMenuPosition.value = { x: e.clientX, y: e.clientY }
  conversationMenuVisible.value = true
}

// 置顶/取消置顶会话
const togglePinConversation = async () => {
  conversationMenuVisible.value = false
  if (!selectedConversation.value) return

  try {
    const isPinned = !selectedConversation.value.isPinned
    await conversationApi.pinConversation(selectedConversation.value.id, isPinned)
    conversationStore.updateConversation(selectedConversation.value.id, { isPinned })
  } catch (error: any) {
    toast.error(error.response?.data?.message || '操作失败')
  }
}

// 免打扰/取消免打扰会话
const toggleMuteConversation = async () => {
  conversationMenuVisible.value = false
  if (!selectedConversation.value) return

  try {
    const isMuted = !selectedConversation.value.isMuted
    await conversationApi.muteConversation(selectedConversation.value.id, isMuted)
    conversationStore.updateConversation(selectedConversation.value.id, { isMuted })
  } catch (error: any) {
    toast.error(error.response?.data?.message || '操作失败')
  }
}

// 删除会话
const deleteConversation = async () => {
  conversationMenuVisible.value = false
  if (!selectedConversation.value) return

  const confirmed = await confirm({ message: '确定要删除这个会话吗？消息记录将被清除。', type: 'warning', confirmText: '删除' })
  if (!confirmed) return

  try {
    await conversationApi.deleteConversation(selectedConversation.value.id)
    conversationStore.removeConversation(selectedConversation.value.id)
    if (currentConversation.value?.id === selectedConversation.value.id) {
      router.push('/chat')
    }
  } catch (error: any) {
    toast.error(error.response?.data?.message || '删除失败')
  }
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
  // 重置侧边栏标签页
  sidebarTab.value = 'members'
  groupFiles.value = []

  if (conv?.type === 'GROUP') {
    await loadGroupMembers(conv.id)
    // 加载群公告
    await loadAnnouncements()
  } else {
    groupMembers.value = []
    announcements.value = []
  }
}, { immediate: true })

// 监听消息数量变化，自动滚动到底部
const messageCount = computed(() => messages.value.length)
watch(messageCount, (newCount, oldCount) => {
  // 如果正在定位消息，不自动滚动
  if (isLocatingMessage.value) return

  // 如果消息数量增加了（有新消息），则自动滚动
  if (newCount > (oldCount || 0)) {
    scrollToBottom()
  }
})

// WebSocket 消息处理函数 - 仅处理当前会话的显示和已读
// 注意：全局消息处理（未读数、添加消息到 store）已在 MainLayout 中处理
const handleWebSocketMessage = (wsMessage: WSMessage) => {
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
      // 当前会话打开时，自动标记已读（非自己发的消息）
      // 滚动由 messages watch 处理
      if (!isOwnMessage) {
        // 标记单条消息已读（更新ES中的已读状态，触发已读回执）
        messageApi.markAsRead(message.id).catch(console.error)
        // 清空会话未读数
        conversationApi.markAsRead(convId, message.id).catch(console.error)
        conversationStore.updateConversation(convId, { unreadCount: 0 })
      }
    }
  }
}

// WebSocket 消息撤回事件处理函数
const handleRevokeEvent = (wsMessage: WSMessage) => {
  const revokeData = wsMessage.data as {
    conversationId: number | string
    messageId: number | string
    targetUserIds: (number | string)[]
  }

  const { conversationId, messageId } = revokeData
  // 直接移除消息
  messageStore.removeMessage(conversationId, messageId)
}

// WebSocket 群组事件处理函数
const handleGroupEvent = (wsMessage: WSMessage) => {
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
        toast.warning('您已被移出群组')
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
      toast.warning(`群组「${data.groupName}」已被解散`)
      conversationStore.removeConversation(conversationId)
      if (currentConvId === conversationId) {
        router.push('/chat')
      }
      break

    case 'GROUP_CREATED':
    case 'MEMBER_ADDED':
      // 管理后台创建群组或添加成员 - 刷新会话列表
      conversationStore.fetchConversations()
      break
  }
}

// 注册 WebSocket 消息处理器
let unsubscribe: (() => void) | null = null
let unsubscribeGroup: (() => void) | null = null
let unsubscribeRevoke: (() => void) | null = null
let unsubscribeRead: (() => void) | null = null

// 处理已读回执事件
const handleReadEvent = (wsMessage: WSMessage) => {
  const readData = wsMessage.data as {
    messageId: number | string
    userId: number | string
    conversationId: number | string
  }

  const { messageId, conversationId } = readData
  const currentUserId = userStore.user?.id

  // 只更新自己发送的消息的已读状态
  const messages = messageStore.getMessages(conversationId)
  const message = messages.find(
    m => String(m.id) === String(messageId) && String(m.senderId) === String(currentUserId)
  )

  if (message) {
    // 增加已读计数
    const newReadCount = (message.readCount || 0) + 1
    messageStore.updateMessage(conversationId, messageId, {
      readCount: newReadCount,
      isRead: true
    })
  }
}

const registerMessageHandler = () => {
  const ws = getWebSocket()
  if (ws) {
    unsubscribe = ws.on('MESSAGE', handleWebSocketMessage)
    unsubscribeGroup = ws.on('GROUP_EVENT', handleGroupEvent)
    unsubscribeRevoke = ws.on('REVOKE', handleRevokeEvent)
    unsubscribeRead = ws.on('READ', handleReadEvent)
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

  // 监听点击事件关闭表情选择器
  document.addEventListener('click', handleClickOutside)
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
  if (unsubscribeRevoke) {
    unsubscribeRevoke()
    unsubscribeRevoke = null
  }
  if (unsubscribeRead) {
    unsubscribeRead()
    unsubscribeRead = null
  }

  // 移除点击事件监听
  document.removeEventListener('click', handleClickOutside)

  // 清理滚动节流
  if (scrollRafId) {
    cancelAnimationFrame(scrollRafId)
    scrollRafId = null
  }

  // 清理@提醒防抖
  if (mentionInputTimer) {
    clearTimeout(mentionInputTimer)
    mentionInputTimer = null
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

/* 弹窗淡入淡出动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.fade-enter-active .bg-white,
.fade-leave-active .bg-white {
  transition: transform 0.2s ease;
}

.fade-enter-from .bg-white,
.fade-leave-to .bg-white {
  transform: scale(0.95);
}

/* 消息高亮动画 */
.message-highlight {
  animation: highlight-pulse 2s ease-in-out;
}

@keyframes highlight-pulse {
  0%, 100% {
    background-color: transparent;
  }
  25%, 75% {
    background-color: rgba(59, 130, 246, 0.2);
    border-radius: 0.5rem;
  }
}

/* 搜索结果高亮样式 */
.search-highlight :deep(em) {
  color: var(--color-primary-500);
  font-style: normal;
  font-weight: 600;
  background-color: rgba(59, 130, 246, 0.1);
  padding: 0 2px;
  border-radius: 2px;
}

/* 虚拟滚动容器样式 */
.message-virtual-scroller {
  height: 100%;
  overflow-y: auto;
}

.message-virtual-scroller :deep(.vue-recycle-scroller__item-wrapper) {
  box-sizing: border-box;
}

</style>
