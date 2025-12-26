<template>
  <div class="flex w-full h-full">
    <!-- 联系人列表面板 -->
    <div class="w-72 bg-white dark:bg-sidebar-light flex flex-col shrink-0 border-r border-border dark:border-border-dark">
      <!-- 标签页 -->
      <div class="flex border-b border-border dark:border-border-dark">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          class="flex-1 py-3.5 text-sm font-medium transition-all relative"
          :class="activeTab === tab.key
            ? 'text-primary-500'
            : 'text-text-secondary hover:text-text-primary dark:hover:text-text-primary-dark'"
          @click="activeTab = tab.key"
        >
          {{ tab.label }}
          <!-- 好友请求数量角标 -->
          <span
            v-if="tab.key === 'requests' && friendRequests.length > 0"
            class="ml-1 inline-flex items-center justify-center px-1.5 py-0.5 text-xs font-bold text-white bg-red-500 rounded-full"
          >
            {{ friendRequests.length > 99 ? '99+' : friendRequests.length }}
          </span>
          <!-- 激活指示器 -->
          <span
            v-if="activeTab === tab.key"
            class="absolute bottom-0 left-1/2 -translate-x-1/2 w-8 h-0.5 bg-primary-500 rounded-full"
          ></span>
        </button>
      </div>

      <!-- 搜索框和新建按钮 -->
      <div class="p-3 flex gap-2">
        <div class="relative flex-1">
          <input
            v-model="searchKeyword"
            type="text"
            class="input input-search pr-8"
            :placeholder="activeTab === 'friends' ? '搜索好友' : '搜索群组'"
          />
          <svg class="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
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

      <!-- 好友列表 -->
      <div v-show="activeTab === 'friends'" class="flex-1 overflow-y-auto">
        <!-- 在线好友分组 -->
        <div v-if="onlineFriends.length > 0" class="mb-2">
          <div class="px-4 py-2 text-xs font-medium text-text-muted flex items-center gap-2">
            <span class="w-2 h-2 bg-success rounded-full"></span>
            在线 ({{ onlineFriends.length }})
          </div>
          <TransitionGroup name="list" tag="div">
            <div
              v-for="friend in onlineFriends"
              :key="friend.id"
              class="contact-item"
              :class="{ 'contact-item-active': selectedContact?.id === friend.id }"
              @click="selectContact(friend)"
            >
              <div class="relative shrink-0">
                <img
                  v-if="friend.avatar"
                  :src="friend.avatar"
                  class="w-10 h-10 rounded-full object-cover"
                />
                <div v-else class="avatar">
                  {{ friend.nickname?.[0] || '?' }}
                </div>
                <span class="status-indicator status-online"></span>
              </div>
              <div class="ml-3 flex-1 min-w-0">
                <p class="font-medium text-text-primary dark:text-text-primary-dark truncate text-sm">
                  {{ friend.nickname }}
                </p>
                <p class="text-xs text-text-muted truncate mt-0.5">
                  {{ friend.signature || friend.email }}
                </p>
              </div>
            </div>
          </TransitionGroup>
        </div>

        <!-- 离线好友分组 -->
        <div v-if="offlineFriends.length > 0">
          <div class="px-4 py-2 text-xs font-medium text-text-muted">
            离线 ({{ offlineFriends.length }})
          </div>
          <TransitionGroup name="list" tag="div">
            <div
              v-for="friend in offlineFriends"
              :key="friend.id"
              class="contact-item opacity-60"
              :class="{ 'contact-item-active opacity-100': selectedContact?.id === friend.id }"
              @click="selectContact(friend)"
            >
              <div class="relative shrink-0">
                <img
                  v-if="friend.avatar"
                  :src="friend.avatar"
                  class="w-10 h-10 rounded-full object-cover grayscale"
                />
                <div v-else class="avatar bg-gray-400">
                  {{ friend.nickname?.[0] || '?' }}
                </div>
                <span class="status-indicator status-offline"></span>
              </div>
              <div class="ml-3 flex-1 min-w-0">
                <p class="font-medium text-text-primary dark:text-text-primary-dark truncate text-sm">
                  {{ friend.nickname }}
                </p>
                <p class="text-xs text-text-muted truncate mt-0.5">
                  {{ friend.signature || friend.email }}
                </p>
              </div>
            </div>
          </TransitionGroup>
        </div>

        <!-- 空状态 -->
        <div v-if="filteredFriends.length === 0" class="flex flex-col items-center justify-center h-64 text-text-muted">
          <svg class="w-16 h-16 mb-4 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
          </svg>
          <p class="text-sm">{{ searchKeyword ? '未找到匹配的好友' : '暂无好友' }}</p>
          <button class="btn btn-primary mt-4 text-sm" @click="showAddFriendModal = true">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
            </svg>
            添加好友
          </button>
        </div>
      </div>

      <!-- 好友请求列表 -->
      <div v-show="activeTab === 'requests'" class="flex-1 overflow-y-auto">
        <TransitionGroup name="list" tag="div">
          <div
            v-for="request in friendRequests"
            :key="request.id"
            class="flex items-center gap-3 px-4 py-3 border-b border-border dark:border-border-dark"
          >
            <div class="shrink-0">
              <img
                v-if="request.fromUserAvatar"
                :src="request.fromUserAvatar"
                class="w-10 h-10 rounded-full object-cover"
              />
              <div v-else class="avatar">
                {{ request.fromUserNickname?.[0] || '?' }}
              </div>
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
        </TransitionGroup>

        <!-- 空状态 -->
        <div v-if="friendRequests.length === 0" class="flex flex-col items-center justify-center h-64 text-text-muted">
          <svg class="w-16 h-16 mb-4 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
          </svg>
          <p class="text-sm">暂无好友请求</p>
        </div>
      </div>

      <!-- 群组列表 -->
      <div v-show="activeTab === 'groups'" class="flex-1 overflow-y-auto">
        <TransitionGroup name="list" tag="div">
          <div
            v-for="group in filteredGroups"
            :key="group.id"
            class="contact-item"
            :class="{ 'contact-item-active': selectedGroup?.id === group.id }"
            @click="selectGroup(group)"
          >
            <div class="shrink-0">
              <img
                v-if="group.avatar"
                :src="group.avatar"
                class="w-10 h-10 rounded-xl object-cover"
              />
              <div v-else class="w-10 h-10 rounded-xl bg-gradient-to-br from-primary-400 to-primary-600 flex items-center justify-center text-white font-medium text-sm">
                {{ group.name?.[0] || '?' }}
              </div>
            </div>
            <div class="ml-3 flex-1 min-w-0">
              <p class="font-medium text-text-primary dark:text-text-primary-dark truncate text-sm">
                {{ group.name }}
              </p>
              <p class="text-xs text-text-muted truncate mt-0.5">
                {{ group.memberCount }} 人
              </p>
            </div>
          </div>
        </TransitionGroup>

        <!-- 空状态 -->
        <div v-if="filteredGroups.length === 0" class="flex flex-col items-center justify-center h-64 text-text-muted">
          <svg class="w-16 h-16 mb-4 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
          </svg>
          <p class="text-sm">{{ searchKeyword ? '未找到匹配的群组' : '暂无群组' }}</p>
          <button class="btn btn-primary mt-4 text-sm" @click="showCreateGroupModal = true">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
            </svg>
            创建群组
          </button>
        </div>
      </div>
    </div>

    <!-- 详情区域 -->
    <div class="flex-1 bg-chat dark:bg-chat-dark flex items-center justify-center">
      <!-- 好友详情 -->
      <Transition name="fade" mode="out-in">
        <div v-if="selectedContact" key="contact" class="text-center max-w-sm mx-auto px-6">
          <div class="relative inline-block mb-6">
            <img
              v-if="selectedContact.avatar"
              :src="selectedContact.avatar"
              class="w-28 h-28 rounded-full object-cover shadow-lg"
            />
            <div v-else class="w-28 h-28 rounded-full bg-gradient-to-br from-primary-400 to-primary-600 flex items-center justify-center text-5xl text-white shadow-lg">
              {{ selectedContact.nickname?.[0] || '?' }}
            </div>
            <span
              class="absolute bottom-2 right-2 w-5 h-5 rounded-full border-4 border-white dark:border-chat-dark"
              :class="selectedContact.status === 'ACTIVE' ? 'bg-success' : 'bg-text-muted'"
            ></span>
          </div>

          <h2 class="text-xl font-semibold text-text-primary dark:text-text-primary-dark">
            {{ selectedContact.nickname }}
          </h2>
          <p class="text-text-secondary mt-1">@{{ selectedContact.username }}</p>

          <!-- 个性签名 -->
          <p v-if="selectedContact.signature" class="text-text-muted text-sm mt-3 max-w-xs mx-auto">
            "{{ selectedContact.signature }}"
          </p>

          <!-- 信息卡片 -->
          <div class="card mt-6 p-4 text-left">
            <div class="space-y-3">
              <div class="flex items-center gap-3 text-sm">
                <svg class="w-4 h-4 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
                </svg>
                <span class="text-text-secondary truncate">{{ selectedContact.email }}</span>
              </div>
              <div v-if="selectedContact.phone" class="flex items-center gap-3 text-sm">
                <svg class="w-4 h-4 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 5a2 2 0 012-2h3.28a1 1 0 01.948.684l1.498 4.493a1 1 0 01-.502 1.21l-2.257 1.13a11.042 11.042 0 005.516 5.516l1.13-2.257a1 1 0 011.21-.502l4.493 1.498a1 1 0 01.684.949V19a2 2 0 01-2 2h-1C9.716 21 3 14.284 3 6V5z" />
                </svg>
                <span class="text-text-secondary">{{ selectedContact.phone }}</span>
              </div>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="mt-6 flex gap-3 justify-center">
            <button
              class="btn btn-primary flex-1 max-w-[140px]"
              @click="startChat(selectedContact)"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
              </svg>
              发消息
            </button>
            <button class="btn btn-secondary flex-1 max-w-[140px]">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 5a2 2 0 012-2h3.28a1 1 0 01.948.684l1.498 4.493a1 1 0 01-.502 1.21l-2.257 1.13a11.042 11.042 0 005.516 5.516l1.13-2.257a1 1 0 011.21-.502l4.493 1.498a1 1 0 01.684.949V19a2 2 0 01-2 2h-1C9.716 21 3 14.284 3 6V5z" />
              </svg>
              语音通话
            </button>
          </div>
        </div>

        <!-- 群组详情 -->
        <div v-else-if="selectedGroup" key="group" class="text-center max-w-sm mx-auto px-6">
          <div class="mb-6">
            <img
              v-if="selectedGroup.avatar"
              :src="selectedGroup.avatar"
              class="w-28 h-28 rounded-2xl object-cover shadow-lg mx-auto"
            />
            <div v-else class="w-28 h-28 rounded-2xl bg-gradient-to-br from-primary-400 to-primary-600 flex items-center justify-center text-5xl text-white shadow-lg mx-auto">
              {{ selectedGroup.name?.[0] || '?' }}
            </div>
          </div>

          <h2 class="text-xl font-semibold text-text-primary dark:text-text-primary-dark">
            {{ selectedGroup.name }}
          </h2>
          <p class="text-text-secondary mt-1">{{ selectedGroup.memberCount }} 成员</p>

          <!-- 群简介 -->
          <p v-if="selectedGroup.description" class="text-text-muted text-sm mt-3 max-w-xs mx-auto">
            {{ selectedGroup.description }}
          </p>

          <!-- 群信息卡片 -->
          <div class="card mt-6 p-4 text-left">
            <div class="space-y-3">
              <div class="flex items-center gap-3 text-sm">
                <svg class="w-4 h-4 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                </svg>
                <span class="text-text-secondary">群主: {{ selectedGroup.ownerName || '未知' }}</span>
              </div>
              <div class="flex items-center gap-3 text-sm">
                <svg class="w-4 h-4 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                </svg>
                <span class="text-text-secondary">创建于 {{ formatDate(selectedGroup.createdAt) }}</span>
              </div>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="mt-6 flex gap-3 justify-center">
            <button
              class="btn btn-primary flex-1 max-w-[140px]"
              @click="enterGroup(selectedGroup)"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
              </svg>
              进入群聊
            </button>
            <button class="btn btn-secondary flex-1 max-w-[140px]">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
              </svg>
              群设置
            </button>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-else key="empty" class="text-center">
          <div class="w-32 h-32 mx-auto mb-6 opacity-20">
            <svg fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
            </svg>
          </div>
          <h3 class="text-lg font-medium text-text-primary dark:text-text-primary-dark mb-2">
            选择一个联系人或群组
          </h3>
          <p class="text-sm text-text-muted">查看详情或发起对话</p>
        </div>
      </Transition>
    </div>

    <!-- 添加好友模态框 -->
    <Teleport to="body">
      <Transition name="modal">
        <div v-if="showAddFriendModal" class="fixed inset-0 z-50 flex items-center justify-center">
          <!-- 遮罩层 -->
          <div class="absolute inset-0 bg-black/50" @click="closeAddFriendModal"></div>

          <!-- 模态框内容 -->
          <div class="relative bg-white dark:bg-sidebar-light rounded-xl shadow-xl w-full max-w-md mx-4 overflow-hidden">
            <!-- 标题栏 -->
            <div class="flex items-center justify-between px-5 py-4 border-b border-border dark:border-border-dark">
              <h3 class="text-lg font-semibold text-text-primary dark:text-text-primary-dark">添加好友</h3>
              <button class="btn-icon" @click="closeAddFriendModal">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            </div>

            <!-- 搜索框 -->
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

              <!-- 搜索结果 -->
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
                      <img
                        v-if="user.avatar"
                        :src="user.avatar"
                        class="w-10 h-10 rounded-full object-cover"
                      />
                      <div v-else class="avatar">
                        {{ user.nickname?.[0] || '?' }}
                      </div>
                    </div>
                    <div class="flex-1 min-w-0">
                      <p class="font-medium text-text-primary dark:text-text-primary-dark truncate">
                        {{ user.nickname }}
                      </p>
                      <p class="text-xs text-text-muted truncate">
                        @{{ user.username }}
                      </p>
                    </div>
                    <div class="shrink-0">
                      <button
                        v-if="isFriend(user.id)"
                        class="btn btn-secondary btn-sm"
                        disabled
                      >
                        已是好友
                      </button>
                      <button
                        v-else-if="(user as any).requestSent"
                        class="btn btn-secondary btn-sm"
                        disabled
                      >
                        已发送
                      </button>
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

      <!-- 创建群组模态框 -->
      <Transition name="modal">
        <div v-if="showCreateGroupModal" class="fixed inset-0 z-50 flex items-center justify-center">
          <!-- 遮罩层 -->
          <div class="absolute inset-0 bg-black/50" @click="closeCreateGroupModal"></div>

          <!-- 模态框内容 -->
          <div class="relative bg-white dark:bg-sidebar-light rounded-xl shadow-xl w-full max-w-md mx-4 overflow-hidden">
            <!-- 标题栏 -->
            <div class="flex items-center justify-between px-5 py-4 border-b border-border dark:border-border-dark">
              <h3 class="text-lg font-semibold text-text-primary dark:text-text-primary-dark">创建群组</h3>
              <button class="btn-icon" @click="closeCreateGroupModal">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            </div>

            <!-- 表单内容 -->
            <div class="p-5 space-y-4">
              <!-- 群名称 -->
              <div>
                <label class="block text-sm font-medium text-text-primary dark:text-text-primary-dark mb-1">
                  群名称 <span class="text-danger">*</span>
                </label>
                <input
                  v-model="newGroupName"
                  type="text"
                  class="input"
                  placeholder="请输入群名称"
                  maxlength="50"
                />
              </div>

              <!-- 选择成员 -->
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
                    <div class="shrink-0">
                      <img
                        v-if="friend.avatar"
                        :src="friend.avatar"
                        class="w-8 h-8 rounded-full object-cover"
                      />
                      <div v-else class="w-8 h-8 rounded-full bg-primary-100 dark:bg-primary-900 flex items-center justify-center text-primary-600 dark:text-primary-400 text-sm font-medium">
                        {{ friend.nickname?.[0] || '?' }}
                      </div>
                    </div>
                    <span class="text-sm text-text-primary dark:text-text-primary-dark truncate">
                      {{ friend.nickname }}
                    </span>
                  </div>
                  <div v-if="friends.length === 0" class="text-center py-4 text-text-muted text-sm">
                    暂无好友，请先添加好友
                  </div>
                </div>
                <p class="mt-1 text-xs text-text-muted">
                  已选择 {{ selectedMemberIds.length }} 人
                </p>
              </div>
            </div>

            <!-- 底部按钮 -->
            <div class="flex justify-end gap-3 px-5 py-4 border-t border-border dark:border-border-dark">
              <button class="btn btn-secondary" @click="closeCreateGroupModal">
                取消
              </button>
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
import dayjs from 'dayjs'

const router = useRouter()
const conversationStore = useConversationStore()

const tabs = [
  { key: 'friends', label: '好友' },
  { key: 'requests', label: '好友请求' },
  { key: 'groups', label: '群组' },
]

const activeTab = ref('friends')
const searchKeyword = ref('')
const friends = ref<User[]>([])
const groups = ref<Group[]>([])
const friendRequests = ref<any[]>([])
const selectedContact = ref<User | null>(null)
const selectedGroup = ref<Group | null>(null)
const processingRequest = ref<number | null>(null)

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

const filteredFriends = computed(() => {
  const keyword = searchKeyword.value.toLowerCase()
  if (!keyword) return friends.value
  return friends.value.filter(f =>
    f.nickname.toLowerCase().includes(keyword) ||
    f.username.toLowerCase().includes(keyword)
  )
})

const onlineFriends = computed(() => {
  return filteredFriends.value.filter(f => f.online === true)
})

const offlineFriends = computed(() => {
  return filteredFriends.value.filter(f => f.online !== true)
})

const filteredGroups = computed(() => {
  const keyword = searchKeyword.value.toLowerCase()
  if (!keyword) return groups.value
  return groups.value.filter(g =>
    g.name.toLowerCase().includes(keyword)
  )
})

const selectContact = (contact: User) => {
  selectedContact.value = contact
  selectedGroup.value = null
}

const selectGroup = (group: Group) => {
  selectedGroup.value = group
  selectedContact.value = null
}

const startChat = async (user: User) => {
  try {
    // 获取或创建私聊会话
    const conversation = await conversationApi.getOrCreatePrivateConversation(user.id)
    // 更新会话列表
    await conversationStore.fetchConversations()
    // 选中该会话并跳转（带上会话ID）
    conversationStore.setCurrentConversation(conversation)
    router.push(`/chat/${conversation.id}`)
  } catch (error) {
    console.error('Failed to start chat:', error)
    alert('发起聊天失败')
  }
}

const enterGroup = (group: Group) => {
  // TODO: 进入群聊
  router.push('/chat')
}

const formatDate = (date: string) => {
  return dayjs(date).format('YYYY年MM月DD日')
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
    alert('好友请求已发送')
    // 更新搜索结果，标记已发送请求
    const user = searchUserResults.value.find(u => u.id === userId)
    if (user) {
      (user as any).requestSent = true
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '发送好友请求失败')
  } finally {
    sendingRequest.value = null
  }
}

// 关闭添加好友模态框
const closeAddFriendModal = () => {
  showAddFriendModal.value = false
  searchUserKeyword.value = ''
  searchUserResults.value = []
}

// 关闭创建群组模态框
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
    // 添加到群组列表
    groups.value.unshift(group)
    // 关闭模态框
    closeCreateGroupModal()
    // 刷新会话列表
    await conversationStore.fetchConversations()
    alert('群组创建成功')
  } catch (error: any) {
    alert(error.response?.data?.message || '创建群组失败')
  } finally {
    creatingGroup.value = false
  }
}

// 判断是否已是好友
const isFriend = (userId: number) => {
  return friends.value.some(f => f.id === userId)
}

// 加载好友请求列表
const loadFriendRequests = async () => {
  try {
    friendRequests.value = await userApi.getFriendRequests()
  } catch (error) {
    console.error('Failed to load friend requests:', error)
  }
}

// 接受好友请求
const acceptRequest = async (requestId: number) => {
  processingRequest.value = requestId
  try {
    await userApi.acceptFriendRequest(requestId)
    // 从列表中移除
    friendRequests.value = friendRequests.value.filter(r => r.id !== requestId)
    // 重新加载好友列表
    friends.value = await userApi.getFriends()
    alert('已添加好友')
  } catch (error: any) {
    alert(error.response?.data?.message || '操作失败')
  } finally {
    processingRequest.value = null
  }
}

// 拒绝好友请求
const rejectRequest = async (requestId: number) => {
  processingRequest.value = requestId
  try {
    await userApi.rejectFriendRequest(requestId)
    // 从列表中移除
    friendRequests.value = friendRequests.value.filter(r => r.id !== requestId)
  } catch (error: any) {
    alert(error.response?.data?.message || '操作失败')
  } finally {
    processingRequest.value = null
  }
}

// WebSocket 消息处理
const unsubscribers: (() => void)[] = []

const handleFriendRequest = (message: WSMessage) => {
  console.log('[Contacts] Received friend request:', message.data)
  // 添加到好友请求列表
  friendRequests.value.unshift(message.data)
}

const handleFriendAccepted = async (message: WSMessage) => {
  console.log('[Contacts] Friend request accepted:', message.data)
  // 重新加载好友列表
  try {
    friends.value = await userApi.getFriends()
  } catch (error) {
    console.error('Failed to reload friends:', error)
  }
  // 显示通知
  const user = message.data?.user
  if (user) {
    alert(`${user.nickname || '对方'} 接受了你的好友请求`)
  }
}

const handleFriendRejected = (message: WSMessage) => {
  console.log('[Contacts] Friend request rejected:', message.data)
  // 显示通知
  const user = message.data?.user
  if (user) {
    alert(`${user.nickname || '对方'} 拒绝了你的好友请求`)
  }
}

// 处理用户上线
const handleUserOnline = (message: WSMessage) => {
  const userId = String(message.data)
  console.log('[Contacts] User online:', userId)
  const friend = friends.value.find(f => String(f.id) === userId)
  if (friend) {
    friend.online = true
  }
}

// 处理用户下线
const handleUserOffline = (message: WSMessage) => {
  const userId = String(message.data)
  console.log('[Contacts] User offline:', userId)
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
  // 清理 WebSocket 监听器
  unsubscribers.forEach(unsub => unsub())
})
</script>

<style scoped>
.contact-item {
  @apply flex items-center gap-3 px-4 py-3 cursor-pointer transition-colors duration-150;
}

.contact-item:hover {
  background-color: var(--color-bg-primary);
}

.contact-item-active {
  background-color: var(--color-bg-primary);
  box-shadow: var(--shadow-soft);
}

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

/* 淡入淡出动画 */
.fade-enter-active,
.fade-leave-active {
  transition: all 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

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
