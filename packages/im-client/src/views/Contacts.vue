<template>
  <div class="flex w-full h-full">
    <!-- 联系人列表面板 -->
    <div :class="['bg-panel dark:bg-panel-dark flex flex-col border-r border-border dark:border-border-dark shrink-0', isMinimal ? 'w-56' : isCompact ? 'w-64' : 'w-72']">
      <!-- 搜索栏和添加按钮 -->
      <div class="p-3 flex gap-2">
        <div class="relative flex-1">
          <svg class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
          <input
            v-model="searchKeyword"
            type="text"
            class="input input-search"
            :placeholder="activeTab === 'friends' ? '搜索好友' : '搜索群组'"
          />
        </div>
        <!-- 添加按钮 -->
        <button
          class="btn-icon shrink-0"
          :title="activeTab === 'friends' ? '添加好友' : '创建群组'"
          @click="activeTab === 'friends' ? showAddFriendModal = true : showCreateGroupModal = true"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 4v16m8-8H4" />
          </svg>
        </button>
      </div>

      <!-- 标签切换 -->
      <div class="flex border-b border-border dark:border-border-dark">
        <button
          class="flex-1 py-3 text-sm font-medium transition-colors relative"
          :class="activeTab === 'friends' ? 'text-primary-500' : 'text-text-secondary hover:text-text-primary dark:hover:text-text-primary-dark'"
          @click="activeTab = 'friends'"
        >
          好友
          <span
            v-if="activeTab === 'friends'"
            class="absolute bottom-0 left-1/2 -translate-x-1/2 w-12 h-0.5 bg-primary-500 rounded-full"
          ></span>
        </button>
        <button
          class="flex-1 py-3 text-sm font-medium transition-colors relative"
          :class="activeTab === 'requests' ? 'text-primary-500' : 'text-text-secondary hover:text-text-primary dark:hover:text-text-primary-dark'"
          @click="activeTab = 'requests'"
        >
          请求
          <span v-if="friendRequests.length > 0" class="ml-1 inline-flex items-center justify-center px-1.5 py-0.5 text-xs font-bold text-white bg-red-500 rounded-full">
            {{ friendRequests.length > 99 ? '99+' : friendRequests.length }}
          </span>
          <span
            v-if="activeTab === 'requests'"
            class="absolute bottom-0 left-1/2 -translate-x-1/2 w-12 h-0.5 bg-primary-500 rounded-full"
          ></span>
        </button>
        <button
          class="flex-1 py-3 text-sm font-medium transition-colors relative"
          :class="activeTab === 'groups' ? 'text-primary-500' : 'text-text-secondary hover:text-text-primary dark:hover:text-text-primary-dark'"
          @click="activeTab = 'groups'"
        >
          群组
          <span
            v-if="activeTab === 'groups'"
            class="absolute bottom-0 left-1/2 -translate-x-1/2 w-12 h-0.5 bg-primary-500 rounded-full"
          ></span>
        </button>
      </div>

      <!-- 联系人列表 -->
      <div class="flex-1 overflow-y-auto">
        <!-- 好友列表 -->
        <template v-if="activeTab === 'friends'">
          <!-- 在线好友 -->
          <div v-if="onlineFriends.length > 0">
            <div class="px-4 py-2 text-xs text-text-muted font-medium flex items-center gap-2">
              <span class="w-2 h-2 bg-success rounded-full"></span>
              在线 ({{ onlineFriends.length }})
            </div>
            <div
              v-for="friend in onlineFriends"
              :key="friend.id"
              :class="['conversation-item', { 'conversation-item-active': selectedContact?.id === friend.id, 'conversation-item-compact': isCompact, 'conversation-item-minimal': isMinimal }]"
              @click="selectContact(friend)"
            >
              <div class="relative shrink-0">
                <Avatar :src="friend.avatar" :name="friend.nickname || friend.username" :size="isMinimal ? 'sm' : isCompact ? 'md' : 'lg'" />
                <span class="status-indicator status-online"></span>
              </div>
              <div class="flex-1 min-w-0">
                <span class="font-medium text-text-primary dark:text-text-primary-dark truncate block" :class="isCompact ? 'text-sm' : ''">{{ friend.nickname || friend.username }}</span>
                <span v-if="!isMinimal" class="text-xs text-text-muted truncate block">{{ friend.signature || '这个人很懒，什么都没写' }}</span>
              </div>
            </div>
          </div>

          <!-- 离线好友 -->
          <div v-if="offlineFriends.length > 0">
            <div class="px-4 py-2 text-xs text-text-muted font-medium">离线 ({{ offlineFriends.length }})</div>
            <div
              v-for="friend in offlineFriends"
              :key="friend.id"
              :class="['conversation-item', { 'conversation-item-active': selectedContact?.id === friend.id, 'conversation-item-compact': isCompact, 'conversation-item-minimal': isMinimal }]"
              @click="selectContact(friend)"
            >
              <div class="relative shrink-0 opacity-60">
                <Avatar :src="friend.avatar" :name="friend.nickname || friend.username" :size="isMinimal ? 'sm' : isCompact ? 'md' : 'lg'" />
                <span class="status-indicator status-offline"></span>
              </div>
              <div class="flex-1 min-w-0">
                <span class="font-medium text-text-secondary truncate block" :class="isCompact ? 'text-sm' : ''">{{ friend.nickname || friend.username }}</span>
                <span v-if="!isMinimal" class="text-xs text-text-muted truncate block">{{ friend.signature || '这个人很懒，什么都没写' }}</span>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-if="filteredFriends.length === 0" class="flex flex-col items-center justify-center py-12 text-text-muted">
            <svg class="w-16 h-16 mb-4 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
            </svg>
            <p class="text-sm">{{ searchKeyword ? '未找到好友' : '暂无好友' }}</p>
            <button class="btn btn-primary mt-4 text-sm" @click="showAddFriendModal = true">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
              </svg>
              添加好友
            </button>
          </div>
        </template>

        <!-- 好友请求列表 -->
        <template v-else-if="activeTab === 'requests'">
          <div
            v-for="request in friendRequests"
            :key="request.id"
            class="flex items-center gap-3 px-4 py-3 border-b border-border dark:border-border-dark"
          >
            <div class="shrink-0">
              <Avatar :src="request.fromUserAvatar" :name="request.fromUserNickname" size="lg" />
            </div>
            <div class="flex-1 min-w-0">
              <p class="font-medium text-text-primary dark:text-text-primary-dark truncate text-sm">
                {{ request.fromUserNickname || '未知用户' }}
              </p>
              <p class="text-xs text-text-muted truncate mt-0.5">
                {{ request.message || '请求添加你为好友' }}
              </p>
            </div>
            <div class="flex gap-2 shrink-0">
              <button
                class="btn btn-primary btn-sm"
                :disabled="processingRequest === request.id"
                @click="acceptRequest(request.id)"
              >
                {{ processingRequest === request.id ? '...' : '接受' }}
              </button>
              <button
                class="btn btn-secondary btn-sm"
                :disabled="processingRequest === request.id"
                @click="rejectRequest(request.id)"
              >
                拒绝
              </button>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-if="friendRequests.length === 0" class="flex flex-col items-center justify-center py-12 text-text-muted">
            <svg class="w-16 h-16 mb-4 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
            </svg>
            <p class="text-sm">暂无好友请求</p>
          </div>
        </template>

        <!-- 群组列表 -->
        <template v-else>
          <!-- 群组列表 -->
          <div
            v-for="group in filteredGroups"
            :key="group.id"
            :class="['conversation-item', { 'conversation-item-active': selectedGroup?.id === group.id, 'conversation-item-compact': isCompact, 'conversation-item-minimal': isMinimal }]"
            @click="selectGroup(group)"
          >
            <Avatar :src="group.avatar" :name="group.name" :size="isMinimal ? 'sm' : isCompact ? 'md' : 'lg'" class="shrink-0" />
            <div class="flex-1 min-w-0">
              <span class="font-medium text-text-primary dark:text-text-primary-dark truncate block" :class="isCompact ? 'text-sm' : ''">{{ group.name }}</span>
              <span v-if="!isMinimal" class="text-xs text-text-muted truncate block">{{ group.memberCount || 0 }} 人</span>
              <span v-else class="text-xs text-text-muted">{{ group.memberCount || 0 }}人</span>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-if="filteredGroups.length === 0" class="flex flex-col items-center justify-center py-12 text-text-muted">
            <svg class="w-16 h-16 mb-4 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
            </svg>
            <p class="text-sm">{{ searchKeyword ? '未找到群组' : '暂无群组' }}</p>
            <button class="btn btn-primary mt-4 text-sm" @click="showCreateGroupModal = true">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
              </svg>
              创建群组
            </button>
          </div>
        </template>
      </div>
    </div>

    <!-- 详情面板 -->
    <div class="flex-1 flex flex-col bg-chat dark:bg-chat-dark">
      <!-- 好友详情 -->
      <template v-if="selectedContact && activeTab === 'friends'">
        <div class="flex-1 flex flex-col items-center justify-center p-8">
          <div class="card p-8 max-w-sm w-full text-center">
            <div class="relative inline-block mb-4">
              <Avatar :src="selectedContact.avatar" :name="selectedContact.nickname || selectedContact.username" size="xl" class="mx-auto" />
              <span
                class="absolute bottom-1 right-1 w-4 h-4 rounded-full border-2 border-white dark:border-sidebar"
                :class="selectedContact.online ? 'bg-success' : 'bg-text-muted'"
              ></span>
            </div>

            <h2 class="text-xl font-bold text-text-primary dark:text-text-primary-dark mb-1">
              {{ selectedContact.nickname || selectedContact.username }}
            </h2>
            <p class="text-sm text-text-muted mb-4">@{{ selectedContact.username }}</p>

            <p class="text-sm text-text-secondary dark:text-text-secondary-dark mb-6">
              {{ selectedContact.signature || '这个人很懒，什么都没写~' }}
            </p>

            <div class="flex gap-3 justify-center">
              <button class="btn btn-primary flex-1" @click="startChat(selectedContact)">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                </svg>
                发消息
              </button>
              <button class="btn btn-secondary" title="更多操作">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 5v.01M12 12v.01M12 19v.01M12 6a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2z" />
                </svg>
              </button>
            </div>
          </div>
        </div>
      </template>

      <!-- 群组详情 -->
      <template v-else-if="selectedGroup && activeTab === 'groups'">
        <div class="flex-1 flex flex-col items-center justify-center p-8">
          <div class="card p-8 max-w-sm w-full text-center">
            <Avatar :src="selectedGroup.avatar" :name="selectedGroup.name" size="xl" class="mx-auto mb-4" />

            <h2 class="text-xl font-bold text-text-primary dark:text-text-primary-dark mb-1">
              {{ selectedGroup.name }}
            </h2>
            <p class="text-sm text-text-muted mb-4">{{ selectedGroup.memberCount || 0 }} 名成员</p>

            <p class="text-sm text-text-secondary dark:text-text-secondary-dark mb-6">
              {{ selectedGroup.description || '暂无群介绍' }}
            </p>

            <div class="flex gap-3 justify-center">
              <button class="btn btn-primary flex-1" @click="enterGroup(selectedGroup)">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                </svg>
                进入群聊
              </button>
              <button class="btn btn-secondary" title="群设置">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                </svg>
              </button>
            </div>
          </div>
        </div>
      </template>

      <!-- 空状态 -->
      <div v-else class="flex-1 flex flex-col items-center justify-center text-text-muted">
        <svg class="w-24 h-24 mb-6 opacity-30" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
        </svg>
        <p class="text-lg mb-2">选择一个联系人</p>
        <p class="text-sm">在左侧选择好友或群组查看详情</p>
      </div>
    </div>

    <!-- 添加好友弹窗 -->
    <Teleport to="body">
      <Transition name="modal">
        <div v-if="showAddFriendModal" class="fixed inset-0 z-50 flex items-center justify-center">
          <div class="absolute inset-0 bg-black/50" @click="closeAddFriendModal"></div>
          <div class="relative bg-white dark:bg-sidebar-light rounded-xl shadow-xl w-full max-w-md mx-4 overflow-hidden">
            <div class="flex items-center justify-between px-5 py-4 border-b border-border dark:border-border-dark">
              <h3 class="text-lg font-semibold text-text-primary dark:text-text-primary-dark">添加好友</h3>
              <button class="btn-icon" @click="closeAddFriendModal">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            </div>
            <div class="p-5">
              <div class="relative">
                <input
                  v-model="searchUserKeyword"
                  type="text"
                  class="input pr-20"
                  placeholder="输入用户名或昵称搜索"
                  @keyup.enter="searchUsers"
                />
                <button
                  class="absolute right-2 top-1/2 -translate-y-1/2 btn btn-primary btn-sm"
                  :disabled="searchingUser || !searchUserKeyword.trim()"
                  @click="searchUsers"
                >
                  {{ searchingUser ? '搜索中...' : '搜索' }}
                </button>
              </div>
              <div class="mt-4 max-h-80 overflow-y-auto">
                <div v-if="searchingUser" class="text-center py-8 text-text-muted">
                  <svg class="animate-spin w-8 h-8 mx-auto mb-2" fill="none" viewBox="0 0 24 24">
                    <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                    <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                  </svg>
                  搜索中...
                </div>
                <div v-else-if="searchUserResults.length > 0" class="space-y-2">
                  <div
                    v-for="user in searchUserResults"
                    :key="user.id"
                    class="flex items-center gap-3 p-3 rounded-lg hover:bg-bg-primary dark:hover:bg-bg-primary-dark transition-colors"
                  >
                    <div class="shrink-0">
                      <Avatar :src="user.avatar" :name="user.nickname" size="lg" />
                    </div>
                    <div class="flex-1 min-w-0">
                      <p class="font-medium text-text-primary dark:text-text-primary-dark truncate">{{ user.nickname }}</p>
                      <p class="text-xs text-text-muted truncate">@{{ user.username }}</p>
                    </div>
                    <div class="shrink-0">
                      <button v-if="isFriend(user.id)" class="btn btn-secondary btn-sm" disabled>已是好友</button>
                      <button v-else-if="(user as any).requestSent" class="btn btn-secondary btn-sm" disabled>已发送</button>
                      <button
                        v-else
                        class="btn btn-primary btn-sm"
                        :disabled="sendingRequest === user.id"
                        @click="sendFriendRequest(user.id)"
                      >
                        {{ sendingRequest === user.id ? '发送中...' : '添加' }}
                      </button>
                    </div>
                  </div>
                </div>
                <div v-else-if="searchUserKeyword && !searchingUser" class="text-center py-8 text-text-muted">
                  <svg class="w-12 h-12 mx-auto mb-2 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                  </svg>
                  <p>未找到匹配的用户</p>
                </div>
                <div v-else class="text-center py-8 text-text-muted">
                  <svg class="w-12 h-12 mx-auto mb-2 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
                  </svg>
                  <p>输入关键词搜索用户</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </Transition>

      <!-- 创建群组弹窗 -->
      <Transition name="modal">
        <div v-if="showCreateGroupModal" class="fixed inset-0 z-50 flex items-center justify-center">
          <div class="absolute inset-0 bg-black/50" @click="closeCreateGroupModal"></div>
          <div class="relative bg-white dark:bg-sidebar-light rounded-xl shadow-xl w-full max-w-md mx-4 overflow-hidden">
            <div class="flex items-center justify-between px-5 py-4 border-b border-border dark:border-border-dark">
              <h3 class="text-lg font-semibold text-text-primary dark:text-text-primary-dark">创建群组</h3>
              <button class="btn-icon" @click="closeCreateGroupModal">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            </div>
            <div class="p-5 space-y-4">
              <div>
                <label class="block text-sm font-medium text-text-primary dark:text-text-primary-dark mb-1">
                  群名称 <span class="text-danger">*</span>
                </label>
                <input v-model="newGroupName" type="text" class="input" placeholder="请输入群名称" maxlength="50" />
              </div>
              <div>
                <label class="block text-sm font-medium text-text-primary dark:text-text-primary-dark mb-1">
                  选择成员 <span class="text-danger">*</span>
                </label>
                <div class="max-h-48 overflow-y-auto border border-border dark:border-border-dark rounded-lg">
                  <div
                    v-for="friend in friends"
                    :key="friend.id"
                    class="flex items-center gap-3 px-3 py-2 hover:bg-bg-primary dark:hover:bg-bg-primary-dark cursor-pointer"
                    @click="toggleGroupMember(friend.id)"
                  >
                    <input
                      type="checkbox"
                      :checked="selectedMemberIds.includes(friend.id)"
                      class="w-4 h-4 text-primary-500 rounded border-border focus:ring-primary-500"
                      @click.stop
                      @change="toggleGroupMember(friend.id)"
                    />
                    <Avatar :src="friend.avatar" :name="friend.nickname" size="sm" class="shrink-0" />
                    <span class="text-sm text-text-primary dark:text-text-primary-dark truncate">{{ friend.nickname }}</span>
                  </div>
                  <div v-if="friends.length === 0" class="text-center py-4 text-text-muted text-sm">暂无好友，请先添加好友</div>
                </div>
                <p class="mt-1 text-xs text-text-muted">已选择 {{ selectedMemberIds.length }} 人</p>
              </div>
            </div>
            <div class="flex justify-end gap-3 px-5 py-4 border-t border-border dark:border-border-dark">
              <button class="btn btn-secondary" @click="closeCreateGroupModal">取消</button>
              <button
                class="btn btn-primary"
                :disabled="!newGroupName.trim() || selectedMemberIds.length === 0 || creatingGroup"
                @click="createGroup"
              >
                {{ creatingGroup ? '创建中...' : '创建群组' }}
              </button>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useConversationStore } from '@im/shared/stores'
import { userApi, groupApi, conversationApi } from '@im/shared/api'
import { getWebSocket } from '@im/shared/socket'
import type { User, Group, WSMessage } from '@im/shared/types'
import { useToast } from '@/composables/useToast'
import { useUserSettings } from '@/composables/useUserSettings'
import Avatar from '@/components/Avatar.vue'

const router = useRouter()
const conversationStore = useConversationStore()
const toast = useToast()
const { displayMode, isCompact, isMinimal } = useUserSettings()

const searchKeyword = ref('')
const activeTab = ref<'friends' | 'requests' | 'groups'>('friends')
const selectedContact = ref<User | null>(null)
const selectedGroup = ref<Group | null>(null)
const processingRequest = ref<number | null>(null)

// 数据
const friends = ref<User[]>([])
const groups = ref<Group[]>([])
const friendRequests = ref<any[]>([])

// 模态框状态
const showAddFriendModal = ref(false)
const showCreateGroupModal = ref(false)
const searchUserKeyword = ref('')
const searchUserResults = ref<User[]>([])
const searchingUser = ref(false)
const sendingRequest = ref<number | null>(null)

// 创建群组状态
const newGroupName = ref('')
const selectedMemberIds = ref<number[]>([])
const creatingGroup = ref(false)

// 过滤后的好友
const filteredFriends = computed(() => {
  const keyword = searchKeyword.value.toLowerCase()
  if (!keyword) return friends.value
  return friends.value.filter(f =>
    (f.nickname?.toLowerCase().includes(keyword)) ||
    (f.username?.toLowerCase().includes(keyword))
  )
})

// 在线好友
const onlineFriends = computed(() => filteredFriends.value.filter(f => f.online === true))

// 离线好友
const offlineFriends = computed(() => filteredFriends.value.filter(f => f.online !== true))

// 过滤后的群组
const filteredGroups = computed(() => {
  const keyword = searchKeyword.value.toLowerCase()
  if (!keyword) return groups.value
  return groups.value.filter(g => g.name?.toLowerCase().includes(keyword))
})

const selectContact = (contact: User) => {
  selectedContact.value = contact
  selectedGroup.value = null
}

const selectGroup = (group: Group) => {
  selectedGroup.value = group
  selectedContact.value = null
}

const startChat = async (contact: User) => {
  try {
    const conversation = await conversationApi.getOrCreatePrivateConversation(contact.id)
    await conversationStore.fetchConversations()
    conversationStore.setCurrentConversation(conversation)
    router.push(`/chat/${conversation.id}`)
  } catch (error) {
    console.error('Failed to start chat:', error)
    toast.error('发起聊天失败')
  }
}

const enterGroup = async (group: Group) => {
  try {
    // 查找群组对应的会话
    const conv = conversationStore.conversations.find(c => c.type === 'GROUP' && c.name === group.name)
    if (conv) {
      router.push(`/chat/${conv.id}`)
    } else {
      await conversationStore.fetchConversations()
      const newConv = conversationStore.conversations.find(c => c.type === 'GROUP' && c.name === group.name)
      if (newConv) {
        router.push(`/chat/${newConv.id}`)
      }
    }
  } catch (error) {
    console.error('Failed to enter group:', error)
  }
}

// 搜索用户
const searchUsers = async () => {
  if (!searchUserKeyword.value.trim()) {
    searchUserResults.value = []
    return
  }

  searchingUser.value = true
  try {
    const result = await userApi.searchUsers(searchUserKeyword.value)
    searchUserResults.value = result.list || []
  } catch (error) {
    console.error('Failed to search users:', error)
    searchUserResults.value = []
  } finally {
    searchingUser.value = false
  }
}

// 发送好友请求
const sendFriendRequest = async (userId: number) => {
  sendingRequest.value = userId
  try {
    await userApi.sendFriendRequest(userId)
    toast.success('好友请求已发送')
    const user = searchUserResults.value.find(u => u.id === userId)
    if (user) {
      (user as any).requestSent = true
    }
  } catch (error: any) {
    toast.error(error.response?.data?.message || '发送好友请求失败')
  } finally {
    sendingRequest.value = null
  }
}

// 判断是否已是好友
const isFriend = (userId: number) => {
  return friends.value.some(f => f.id === userId)
}

// 接受好友请求
const acceptRequest = async (requestId: number) => {
  processingRequest.value = requestId
  try {
    await userApi.acceptFriendRequest(requestId)
    friendRequests.value = friendRequests.value.filter(r => r.id !== requestId)
    friends.value = await userApi.getFriends()
    toast.success('已添加好友')
  } catch (error: any) {
    toast.error(error.response?.data?.message || '操作失败')
  } finally {
    processingRequest.value = null
  }
}

// 拒绝好友请求
const rejectRequest = async (requestId: number) => {
  processingRequest.value = requestId
  try {
    await userApi.rejectFriendRequest(requestId)
    friendRequests.value = friendRequests.value.filter(r => r.id !== requestId)
  } catch (error: any) {
    toast.error(error.response?.data?.message || '操作失败')
  } finally {
    processingRequest.value = null
  }
}

// 关闭模态框
const closeAddFriendModal = () => {
  showAddFriendModal.value = false
  searchUserKeyword.value = ''
  searchUserResults.value = []
}

const closeCreateGroupModal = () => {
  showCreateGroupModal.value = false
  newGroupName.value = ''
  selectedMemberIds.value = []
}

// 切换群成员选择
const toggleGroupMember = (userId: number) => {
  const index = selectedMemberIds.value.indexOf(userId)
  if (index === -1) {
    selectedMemberIds.value.push(userId)
  } else {
    selectedMemberIds.value.splice(index, 1)
  }
}

// 创建群组
const createGroup = async () => {
  if (!newGroupName.value.trim() || selectedMemberIds.value.length === 0) return

  creatingGroup.value = true
  try {
    const group = await groupApi.createGroup({
      name: newGroupName.value.trim(),
      memberIds: selectedMemberIds.value
    })
    groups.value.unshift(group)
    closeCreateGroupModal()
    await conversationStore.fetchConversations()
    toast.success('群组创建成功')
  } catch (error: any) {
    toast.error(error.response?.data?.message || '创建群组失败')
  } finally {
    creatingGroup.value = false
  }
}

// WebSocket 消息处理
const unsubscribers: (() => void)[] = []

const handleFriendRequest = (message: WSMessage) => {
  friendRequests.value.unshift(message.data)
}

const handleFriendAccepted = async (message: WSMessage) => {
  try {
    friends.value = await userApi.getFriends()
  } catch (error) {
    console.error('Failed to reload friends:', error)
  }
  const user = message.data?.user
  if (user) {
    toast.success(`${user.nickname || '对方'} 接受了你的好友请求`)
  }
}

const handleFriendRejected = (message: WSMessage) => {
  const user = message.data?.user
  if (user) {
    toast.info(`${user.nickname || '对方'} 拒绝了你的好友请求`)
  }
}

// 处理用户上线
const handleUserOnline = (message: WSMessage) => {
  const userId = String(message.data)
  const friend = friends.value.find(f => String(f.id) === userId)
  if (friend) {
    friend.online = true
  }
}

// 处理用户下线
const handleUserOffline = (message: WSMessage) => {
  const userId = String(message.data)
  const friend = friends.value.find(f => String(f.id) === userId)
  if (friend) {
    friend.online = false
  }
}

onMounted(async () => {
  // 加载好友列表
  try {
    friends.value = await userApi.getFriends()
  } catch (error) {
    console.error('Failed to load friends:', error)
  }

  // 加载好友请求列表
  try {
    friendRequests.value = await userApi.getFriendRequests()
  } catch (error) {
    console.error('Failed to load friend requests:', error)
  }

  // 加载群组列表
  try {
    groups.value = await groupApi.getMyGroups()
  } catch (error) {
    console.error('Failed to load groups:', error)
  }

  // 监听 WebSocket 消息
  const ws = getWebSocket()
  if (ws) {
    unsubscribers.push(ws.on('FRIEND_REQUEST', handleFriendRequest))
    unsubscribers.push(ws.on('FRIEND_ACCEPTED', handleFriendAccepted))
    unsubscribers.push(ws.on('FRIEND_REJECTED', handleFriendRejected))
    unsubscribers.push(ws.on('ONLINE', handleUserOnline))
    unsubscribers.push(ws.on('OFFLINE', handleUserOffline))
  }
})

onUnmounted(() => {
  unsubscribers.forEach(unsub => unsub())
})
</script>

<style scoped>
/* 模态框动画 */
.modal-enter-active,
.modal-leave-active {
  transition: all 0.3s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-from .relative,
.modal-leave-to .relative {
  transform: scale(0.9);
}
</style>
