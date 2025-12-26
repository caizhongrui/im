<template>
  <Teleport to="body">
    <Transition name="modal">
      <div
        v-if="visible"
        class="forward-dialog-overlay"
        @click.self="handleClose"
      >
        <div class="forward-dialog">
          <!-- 左侧：会话选择 -->
          <div class="dialog-left">
            <!-- 搜索框 -->
            <div class="search-box">
              <svg class="search-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
              </svg>
              <input
                v-model="searchKeyword"
                type="text"
                class="search-input"
                placeholder="搜索"
              />
            </div>

            <!-- 转发方式选择（多条消息时显示） -->
            <div v-if="messages.length > 1" class="forward-type-bar">
              <button
                class="type-btn"
                :class="{ active: forwardType === ForwardType.SINGLE }"
                @click="forwardType = ForwardType.SINGLE"
              >
                逐条转发
              </button>
              <button
                class="type-btn"
                :class="{ active: forwardType === ForwardType.MERGE }"
                @click="forwardType = ForwardType.MERGE"
              >
                合并转发
              </button>
            </div>

            <!-- 会话列表 -->
            <div class="conversation-list">
              <div
                v-for="conv in filteredConversations"
                :key="conv.id"
                class="conv-item"
                @click="toggleSelect(conv)"
              >
                <!-- 复选框 -->
                <div class="checkbox" :class="{ checked: isSelected(conv) }">
                  <svg v-if="isSelected(conv)" fill="currentColor" viewBox="0 0 24 24">
                    <path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41L9 16.17z"/>
                  </svg>
                </div>
                <!-- 头像 -->
                <Avatar :src="conv.avatar" :name="conv.name" size="md" />
                <!-- 信息 -->
                <div class="conv-info">
                  <span class="conv-name">{{ conv.name }}</span>
                  <span v-if="conv.type === 'GROUP'" class="conv-count">({{ conv.memberCount || 0 }})</span>
                </div>
              </div>

              <!-- 空状态 -->
              <div v-if="filteredConversations.length === 0" class="empty-state">
                {{ searchKeyword ? '未找到匹配的会话' : '暂无会话' }}
              </div>
            </div>
          </div>

          <!-- 右侧：已选择和操作 -->
          <div class="dialog-right">
            <!-- 标题 -->
            <div class="right-header">
              <span class="header-title">发送给</span>
            </div>

            <!-- 已选择列表 -->
            <div class="selected-list">
              <div
                v-for="conv in selectedConversations"
                :key="conv.id"
                class="selected-item"
              >
                <Avatar :src="conv.avatar" :name="conv.name" size="sm" />
                <span class="selected-name">{{ conv.name }}</span>
                <button class="remove-btn" @click="toggleSelect(conv)">
                  <svg fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                  </svg>
                </button>
              </div>
              <div v-if="selectedConversations.length === 0" class="no-selected">
                请从左侧选择会话
              </div>
            </div>

            <!-- 消息数量提示 -->
            <div v-if="messages.length > 1" class="message-hint">
              {{ forwardType === ForwardType.MERGE ? '将合并为聊天记录' : `将逐条发送 ${messages.length} 条消息` }}
            </div>

            <!-- 底部操作 -->
            <div class="right-footer">
              <button class="btn-cancel" @click="handleClose">取消</button>
              <button
                class="btn-confirm"
                :disabled="selectedConversations.length === 0 || forwarding"
                @click="handleForward"
              >
                {{ forwarding ? '发送中...' : '发送' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import type { Message, Conversation } from '@im/shared/types'
import { ForwardType } from '@im/shared/types'
import { messageApi } from '@im/shared/api'
import { useConversationStore } from '@im/shared/stores'
import Avatar from './Avatar.vue'

const props = defineProps<{
  visible: boolean
  messages: Message[]
}>()

const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
  (e: 'success'): void
}>()

const conversationStore = useConversationStore()
const searchKeyword = ref('')
const forwardType = ref(ForwardType.SINGLE)
const selectedConversations = ref<Conversation[]>([])
const forwarding = ref(false)

// 过滤会话列表
const filteredConversations = computed(() => {
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (!keyword) {
    return conversationStore.sortedConversations
  }
  return conversationStore.sortedConversations.filter(conv =>
    conv.name.toLowerCase().includes(keyword)
  )
})

// 检查是否已选择
const isSelected = (conv: Conversation) => {
  return selectedConversations.value.some(c => c.id === conv.id)
}

// 切换选择状态
const toggleSelect = (conv: Conversation) => {
  const index = selectedConversations.value.findIndex(c => c.id === conv.id)
  if (index >= 0) {
    selectedConversations.value.splice(index, 1)
  } else {
    if (selectedConversations.value.length < 9) {
      selectedConversations.value.push(conv)
    }
  }
}

// 关闭弹窗
const handleClose = () => {
  emit('update:visible', false)
  setTimeout(() => {
    forwardType.value = ForwardType.SINGLE
    selectedConversations.value = []
    searchKeyword.value = ''
  }, 300)
}

// 执行转发
const handleForward = async () => {
  if (selectedConversations.value.length === 0 || forwarding.value) return

  forwarding.value = true
  try {
    await messageApi.forwardMessages({
      messageIds: props.messages.map(m => m.id),
      targetConversationIds: selectedConversations.value.map(c => c.id),
      forwardType: props.messages.length === 1 ? ForwardType.SINGLE : forwardType.value
    })
    emit('success')
    handleClose()
  } catch (error) {
    console.error('转发失败:', error)
  } finally {
    forwarding.value = false
  }
}
</script>

<style scoped>
.forward-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.forward-dialog {
  background: var(--color-bg-primary);
  border-radius: 12px;
  width: 600px;
  height: 500px;
  display: flex;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  overflow: hidden;
}

/* 左侧 */
.dialog-left {
  width: 280px;
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
}

.search-box {
  position: relative;
  padding: 12px;
  border-bottom: 1px solid var(--color-border);
}

.search-input {
  width: 100%;
  padding: 8px 12px 8px 36px;
  border: 1px solid var(--color-border);
  border-radius: 6px;
  background: var(--color-bg-secondary);
  color: var(--color-text-primary);
  font-size: 14px;
  outline: none;
}

.search-input:focus {
  border-color: var(--color-primary);
}

.search-icon {
  position: absolute;
  left: 22px;
  top: 50%;
  transform: translateY(-50%);
  width: 16px;
  height: 16px;
  color: var(--color-text-tertiary);
}

/* 转发类型选择 */
.forward-type-bar {
  display: flex;
  padding: 8px 12px;
  gap: 8px;
  border-bottom: 1px solid var(--color-border);
}

.type-btn {
  flex: 1;
  padding: 6px 12px;
  border: 1px solid var(--color-border);
  border-radius: 4px;
  background: var(--color-bg-primary);
  color: var(--color-text-secondary);
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.type-btn:hover {
  background: var(--color-bg-secondary);
}

.type-btn.active {
  background: var(--color-primary);
  border-color: var(--color-primary);
  color: white;
}

/* 会话列表 */
.conversation-list {
  flex: 1;
  overflow-y: auto;
}

.conv-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.conv-item:hover {
  background: var(--color-bg-hover);
}

.checkbox {
  width: 20px;
  height: 20px;
  border: 2px solid var(--color-border);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all 0.2s;
}

.checkbox.checked {
  background: #07c160;
  border-color: #07c160;
}

.checkbox svg {
  width: 12px;
  height: 12px;
  color: white;
}

.conv-info {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

.conv-name {
  font-size: 14px;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.conv-count {
  font-size: 12px;
  color: var(--color-text-tertiary);
  flex-shrink: 0;
}

.empty-state {
  padding: 40px 20px;
  text-align: center;
  color: var(--color-text-tertiary);
  font-size: 14px;
}

/* 右侧 */
.dialog-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: var(--color-bg-secondary);
}

.right-header {
  padding: 16px;
  border-bottom: 1px solid var(--color-border);
}

.header-title {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.selected-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.selected-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  background: var(--color-bg-primary);
  border-radius: 8px;
  margin-bottom: 8px;
}

.selected-name {
  flex: 1;
  font-size: 14px;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.remove-btn {
  padding: 4px;
  background: none;
  border: none;
  cursor: pointer;
  color: var(--color-text-tertiary);
  border-radius: 4px;
  transition: all 0.2s;
}

.remove-btn:hover {
  background: var(--color-bg-hover);
  color: var(--color-text-secondary);
}

.remove-btn svg {
  width: 16px;
  height: 16px;
}

.no-selected {
  padding: 40px 20px;
  text-align: center;
  color: var(--color-text-tertiary);
  font-size: 14px;
}

.message-hint {
  padding: 8px 16px;
  font-size: 12px;
  color: var(--color-text-tertiary);
  border-top: 1px solid var(--color-border);
}

.right-footer {
  display: flex;
  gap: 12px;
  padding: 16px;
  border-top: 1px solid var(--color-border);
}

.btn-cancel,
.btn-confirm {
  flex: 1;
  padding: 10px 20px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel {
  background: var(--color-bg-primary);
  border: 1px solid var(--color-border);
  color: var(--color-text-primary);
}

.btn-cancel:hover {
  background: var(--color-bg-tertiary);
}

.btn-confirm {
  background: #07c160;
  border: none;
  color: white;
}

.btn-confirm:hover:not(:disabled) {
  background: #06ad56;
}

.btn-confirm:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 动画 */
.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.2s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-active .forward-dialog {
  animation: dialog-in 0.2s ease-out;
}

@keyframes dialog-in {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}
</style>
