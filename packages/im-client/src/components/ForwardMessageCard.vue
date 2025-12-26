<template>
  <div class="forward-card" @click="handleClick">
    <!-- 标题 -->
    <div class="card-title">
      <svg class="card-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
      </svg>
      <span class="title-text">{{ forwardContent.title }}</span>
    </div>

    <!-- 消息预览列表 -->
    <div class="card-messages">
      <div
        v-for="(msg, index) in previewMessages"
        :key="index"
        class="message-item"
      >
        <span class="msg-sender">{{ msg.senderName }}:</span>
        <span class="msg-content">{{ getMessagePreview(msg) }}</span>
      </div>
    </div>

    <!-- 底部信息 -->
    <div class="card-footer">
      <span class="msg-count">查看 {{ forwardContent.messages.length }} 条聊天记录</span>
      <svg class="arrow-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
      </svg>
    </div>

    <!-- 聊天记录详情弹窗 -->
    <Teleport to="body">
      <Transition name="modal">
        <div
          v-if="showDetail"
          class="detail-overlay"
          @click.self="showDetail = false"
        >
          <div class="detail-dialog">
            <!-- 头部 -->
            <div class="detail-header">
              <h3 class="detail-title">{{ forwardContent.title }}</h3>
              <button class="close-btn" @click="showDetail = false">
                <svg fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            </div>

            <!-- 消息列表 -->
            <div class="detail-content">
              <div
                v-for="(msg, index) in forwardContent.messages"
                :key="index"
                class="detail-message"
              >
                <div class="detail-msg-header">
                  <span class="detail-sender">{{ msg.senderName }}</span>
                  <span class="detail-time">{{ formatTime(msg.sendTime) }}</span>
                </div>
                <div class="detail-msg-content">
                  <!-- 图片类型 -->
                  <img
                    v-if="msg.type === 'IMAGE'"
                    :src="msg.content"
                    class="detail-image"
                    @click.stop="previewImage(msg.content)"
                  />
                  <!-- 文件类型 -->
                  <div v-else-if="msg.type === 'FILE'" class="detail-file">
                    <svg class="file-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                    </svg>
                    <span>{{ msg.content }}</span>
                  </div>
                  <!-- 代码类型 -->
                  <div v-else-if="msg.type === 'CODE'" class="detail-code">
                    <pre>{{ msg.content }}</pre>
                  </div>
                  <!-- 文本类型 -->
                  <div v-else class="detail-text">{{ msg.content }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import type { ForwardMessageContent, ForwardedMessage } from '@im/shared/types'

const props = defineProps<{
  content: string  // JSON 字符串
}>()

const emit = defineEmits<{
  (e: 'preview-image', url: string): void
}>()

const showDetail = ref(false)

// 解析转发内容
const forwardContent = computed<ForwardMessageContent>(() => {
  try {
    return JSON.parse(props.content)
  } catch {
    return { title: '聊天记录', messages: [] }
  }
})

// 预览消息（最多显示4条）
const previewMessages = computed(() => {
  return forwardContent.value.messages.slice(0, 4)
})

// 获取消息预览文本
const getMessagePreview = (msg: ForwardedMessage) => {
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
      return msg.content.length > 20 ? msg.content.substring(0, 20) + '...' : msg.content
  }
}

// 格式化时间
const formatTime = (time: string) => {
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

// 点击卡片
const handleClick = () => {
  showDetail.value = true
}

// 预览图片
const previewImage = (url: string) => {
  emit('preview-image', url)
}
</script>

<style scoped>
.forward-card {
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
  border-radius: 8px;
  padding: 12px;
  cursor: pointer;
  transition: all 0.2s;
  max-width: 280px;
}

.forward-card:hover {
  background: var(--color-bg-tertiary);
  border-color: var(--color-primary);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.card-icon {
  width: 16px;
  height: 16px;
  color: var(--color-primary);
  flex-shrink: 0;
}

.title-text {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-messages {
  padding-bottom: 8px;
  border-bottom: 1px solid var(--color-border);
}

.message-item {
  font-size: 12px;
  line-height: 1.8;
  color: var(--color-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.msg-sender {
  color: var(--color-text-primary);
  margin-right: 4px;
}

.msg-content {
  color: var(--color-text-tertiary);
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.msg-count {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.arrow-icon {
  width: 14px;
  height: 14px;
  color: var(--color-text-tertiary);
}

/* 详情弹窗 */
.detail-overlay {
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

.detail-dialog {
  background: var(--color-bg-primary);
  border-radius: 12px;
  width: 400px;
  max-height: 70vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  overflow: hidden;
}

.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border);
  flex-shrink: 0;
}

.detail-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  padding: 4px;
  cursor: pointer;
  color: var(--color-text-secondary);
  border-radius: 4px;
  transition: all 0.2s;
}

.close-btn:hover {
  background: var(--color-bg-hover);
  color: var(--color-text-primary);
}

.close-btn svg {
  width: 20px;
  height: 20px;
}

.detail-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
}

.detail-message {
  margin-bottom: 16px;
}

.detail-message:last-child {
  margin-bottom: 0;
}

.detail-msg-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.detail-sender {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.detail-time {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.detail-msg-content {
  padding-left: 0;
}

.detail-text {
  font-size: 14px;
  color: var(--color-text-secondary);
  line-height: 1.6;
  word-break: break-word;
}

.detail-image {
  max-width: 200px;
  max-height: 200px;
  border-radius: 6px;
  cursor: pointer;
  transition: transform 0.2s;
}

.detail-image:hover {
  transform: scale(1.02);
}

.detail-file {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  background: var(--color-bg-secondary);
  border-radius: 6px;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.file-icon {
  width: 20px;
  height: 20px;
  color: var(--color-primary);
}

.detail-code {
  background: var(--color-bg-tertiary);
  border-radius: 6px;
  padding: 12px;
  overflow-x: auto;
}

.detail-code pre {
  margin: 0;
  font-size: 12px;
  font-family: 'Fira Code', monospace;
  color: var(--color-text-secondary);
  white-space: pre-wrap;
  word-break: break-word;
}

/* 动画 */
.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.25s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-active .detail-dialog {
  animation: dialog-in 0.3s ease-out;
}

.modal-leave-active .detail-dialog {
  animation: dialog-out 0.2s ease-in;
}

@keyframes dialog-in {
  from {
    opacity: 0;
    transform: scale(0.95) translateY(-10px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

@keyframes dialog-out {
  from {
    opacity: 1;
    transform: scale(1);
  }
  to {
    opacity: 0;
    transform: scale(0.95);
  }
}
</style>
