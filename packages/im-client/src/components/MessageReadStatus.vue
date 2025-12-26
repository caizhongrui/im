<template>
  <div class="message-read-status" :class="{ 'is-read': isRead }">
    <!-- 私聊模式：单勾已发送，双勾已读 -->
    <template v-if="isPrivate">
      <span class="check-icon" :class="{ 'read': isRead }">
        <!-- 已读：双勾 -->
        <svg v-if="isRead" viewBox="0 0 24 24" fill="currentColor" class="icon-double-check">
          <path d="M18 7l-1.41-1.41-6.34 6.34 1.41 1.41L18 7zm4.24-1.41L11.66 16.17 7.48 12l-1.41 1.41L11.66 19l12-12-1.42-1.41zM.41 13.41L6 19l1.41-1.41L1.83 12 .41 13.41z"/>
        </svg>
        <!-- 未读：单勾 -->
        <svg v-else viewBox="0 0 24 24" fill="currentColor" class="icon-check">
          <path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41L9 16.17z"/>
        </svg>
      </span>
    </template>

    <!-- 群聊模式：已读人数 -->
    <template v-else>
      <span
        class="read-count"
        @click.stop="showReadersPopup = true"
        :class="{ 'has-readers': readCount > 0 }"
      >
        {{ readCount > 0 ? `${readCount}人已读` : '未读' }}
      </span>

      <!-- 已读成员弹窗 -->
      <Teleport to="body">
        <div v-if="showReadersPopup" class="readers-popup-overlay" @click="showReadersPopup = false">
          <div class="readers-popup" @click.stop>
            <div class="popup-header">
              <span>消息状态 ({{ readers.length }}/{{ popupTotalCount }})</span>
              <button class="close-btn" @click="showReadersPopup = false">
                <svg viewBox="0 0 24 24" fill="currentColor">
                  <path d="M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12 19 6.41z"/>
                </svg>
              </button>
            </div>
            <div class="popup-content">
              <div v-if="loading" class="loading">加载中...</div>
              <template v-else>
                <!-- 已读成员 -->
                <div v-if="readers.length > 0" class="section">
                  <div class="section-title">已读 ({{ readers.length }})</div>
                  <div class="readers-list">
                    <div v-for="reader in readers" :key="reader.userId" class="reader-item">
                      <Avatar :src="reader.avatar" :name="reader.nickname" size="sm" />
                      <span class="reader-name">{{ reader.nickname }}</span>
                      <span class="read-time">{{ formatTime(reader.readTime) }}</span>
                    </div>
                  </div>
                </div>
                <!-- 未读成员 -->
                <div v-if="unreaders.length > 0" class="section">
                  <div class="section-title">未读 ({{ unreaders.length }})</div>
                  <div class="readers-list">
                    <div v-for="unreader in unreaders" :key="unreader.userId" class="reader-item unread">
                      <Avatar :src="unreader.avatar" :name="unreader.nickname" size="sm" />
                      <span class="reader-name">{{ unreader.nickname }}</span>
                    </div>
                  </div>
                </div>
                <!-- 空状态 -->
                <div v-if="readers.length === 0 && unreaders.length === 0" class="empty">暂无数据</div>
              </template>
            </div>
          </div>
        </div>
      </Teleport>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { messageApi } from '@im/shared/api'
import type { MessageReader, MessageUnreader } from '@im/shared/types'
import Avatar from './Avatar.vue'

const props = defineProps<{
  messageId: number
  isPrivate: boolean      // 是否私聊
  readCount?: number      // 已读人数
  totalCount?: number     // 总人数
  isRead?: boolean        // 是否已读（私聊用）
}>()

const showReadersPopup = ref(false)
const loading = ref(false)
const readers = ref<MessageReader[]>([])
const unreaders = ref<MessageUnreader[]>([])
const popupTotalCount = ref(0)

const isRead = computed(() => {
  if (props.isPrivate) {
    return props.isRead
  }
  return (props.readCount ?? 0) > 0
})

const readCount = computed(() => props.readCount ?? 0)
const totalCount = computed(() => props.totalCount ?? 0)

// 打开弹窗时加载已读成员列表
watch(showReadersPopup, async (show) => {
  if (show && readers.value.length === 0 && unreaders.value.length === 0) {
    loading.value = true
    try {
      const data = await messageApi.getReadStatus(props.messageId)
      // 后端返回的是 readUsers，兼容 readers
      readers.value = data.readUsers ?? data.readers ?? []
      unreaders.value = data.unreadUsers ?? []
      popupTotalCount.value = data.totalCount ?? 0
    } catch (error) {
      console.error('获取已读状态失败:', error)
    } finally {
      loading.value = false
    }
  }
})

// 格式化时间：年-月-日 时:分:秒
const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  const second = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}:${second}`
}
</script>

<style scoped>
.message-read-status {
  display: inline-flex;
  align-items: center;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.message-read-status.is-read {
  color: var(--color-primary);
}

/* 勾选图标 */
.check-icon {
  display: inline-flex;
  align-items: center;
  color: #9ca3af;
}

.check-icon svg {
  width: 16px;
  height: 16px;
}

.check-icon.read {
  color: #22c55e;
}

.check-icon.read svg {
  filter: drop-shadow(0 0 1px rgba(34, 197, 94, 0.5));
}

/* 已读人数 */
.read-count {
  cursor: pointer;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 500;
  transition: all var(--transition-fast);
  background-color: rgba(156, 163, 175, 0.15);
  color: #9ca3af;
}

.read-count:hover {
  background-color: rgba(156, 163, 175, 0.25);
}

.read-count.has-readers {
  background-color: rgba(34, 197, 94, 0.15);
  color: #22c55e;
}

.read-count.has-readers:hover {
  background-color: rgba(34, 197, 94, 0.25);
}

/* 弹窗样式 */
.readers-popup-overlay {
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

.readers-popup {
  background: var(--color-bg-primary);
  border-radius: var(--radius-lg);
  width: 320px;
  max-height: 400px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.popup-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid var(--color-border);
  font-weight: 500;
}

.close-btn {
  background: none;
  border: none;
  padding: 4px;
  cursor: pointer;
  color: var(--color-text-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: background-color var(--transition-fast);
}

.close-btn:hover {
  background-color: var(--color-bg-hover);
}

.close-btn svg {
  width: 18px;
  height: 18px;
}

.popup-content {
  flex: 1;
  overflow-y: auto;
  padding: 12px 16px;
}

.loading,
.empty {
  text-align: center;
  color: var(--color-text-tertiary);
  padding: 24px 0;
}

.section {
  margin-bottom: 16px;
}

.section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 12px;
  font-weight: 500;
  color: var(--color-text-secondary);
  margin-bottom: 8px;
  padding-left: 8px;
}

.readers-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.reader-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px;
  border-radius: var(--radius-md);
  transition: background-color var(--transition-fast);
}

.reader-item:hover {
  background-color: var(--color-bg-hover);
}

.reader-item.unread {
  opacity: 0.6;
}

.reader-name {
  flex: 1;
  font-size: 14px;
  color: var(--color-text-primary);
}

.read-time {
  font-size: 11px;
  color: var(--color-text-tertiary);
  white-space: nowrap;
}
</style>
