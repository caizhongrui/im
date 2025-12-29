<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">消息审计</h1>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon blue">
          <el-icon><ChatDotSquare /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ formatNumber(stats.total) }}</div>
          <div class="stat-label">消息总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon green">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ formatNumber(stats.todayTotal) }}</div>
          <div class="stat-label">今日消息</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon orange">
          <el-icon><Document /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ formatNumber(stats.typeDistribution?.TEXT || 0) }}</div>
          <div class="stat-label">文本消息</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon purple">
          <el-icon><Picture /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ formatNumber(stats.typeDistribution?.IMAGE || 0) }}</div>
          <div class="stat-label">图片消息</div>
        </div>
      </div>
    </div>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-input
            v-model="query.keyword"
            placeholder="搜索消息内容"
            style="width: 200px"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select
            v-model="query.senderId"
            placeholder="发送人"
            clearable
            filterable
            remote
            :remote-method="searchUsers"
            :loading="searchingUsers"
            style="width: 150px"
            @change="handleSearch"
          >
            <el-option
              v-for="user in userOptions"
              :key="user.id"
              :label="user.nickname || user.username"
              :value="user.id"
            />
          </el-select>

          <el-select v-model="query.type" placeholder="消息类型" clearable style="width: 120px" @change="handleSearch">
            <el-option label="文本" value="TEXT" />
            <el-option label="图片" value="IMAGE" />
            <el-option label="文件" value="FILE" />
            <el-option label="代码" value="CODE" />
            <el-option label="转发" value="FORWARD" />
            <el-option label="系统" value="SYSTEM" />
            <el-option label="已撤回" value="REVOKED" />
          </el-select>

          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
            @change="handleDateChange"
          />

          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>

          <el-button @click="handleReset">重置</el-button>
        </div>

        <div class="table-toolbar-right">
          <el-button
            type="danger"
            :disabled="selectedMessages.length === 0"
            @click="handleBatchDelete"
          >
            <el-icon><Delete /></el-icon>
            批量删除 ({{ selectedMessages.length }})
          </el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table
        :data="messages"
        v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column label="发送人" width="160">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="32" :src="row.senderAvatar" class="sender-avatar">
                {{ row.senderName?.[0] }}
              </el-avatar>
              <span class="sender-name">{{ row.senderName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="接收方" width="150">
          <template #default="{ row }">
            <div class="receiver-cell">
              <el-tag v-if="row.conversationType === 'GROUP'" size="small" type="warning">群</el-tag>
              <span class="receiver-name">{{ row.receiverName || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small" effect="light" round>
              {{ getTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="内容" min-width="280">
          <template #default="{ row }">
            <div class="message-content">
              <!-- 图片消息 -->
              <template v-if="row.type === 'IMAGE'">
                <el-image
                  :src="row.content"
                  :preview-src-list="[row.content]"
                  :z-index="99999"
                  :preview-teleported="true"
                  fit="cover"
                  class="message-image-preview"
                  @click.stop
                />
              </template>
              <!-- 代码消息 -->
              <template v-else-if="row.type === 'CODE'">
                <div class="code-preview" @click="viewCode(row)">
                  <span class="code-lang">{{ parseCodeContent(row.content)?.language || 'code' }}</span>
                  <span class="code-hint">点击查看</span>
                </div>
              </template>
              <!-- 文件消息 -->
              <template v-else-if="row.type === 'FILE'">
                <div class="file-preview">
                  <el-icon><Document /></el-icon>
                  <span>{{ parseFileContent(row.content)?.name || '[文件]' }}</span>
                  <span class="file-size">{{ formatFileSize(parseFileContent(row.content)?.size) }}</span>
                </div>
              </template>
              <!-- 转发消息 -->
              <template v-else-if="row.type === 'FORWARD'">
                <div class="forward-preview" @click="viewDetail(row)">
                  <el-icon><Share /></el-icon>
                  <span class="forward-title">{{ parseForwardContent(row.content)?.title || '聊天记录' }}</span>
                  <span class="forward-count">共 {{ parseForwardContent(row.content)?.count || 0 }} 条</span>
                </div>
              </template>
              <!-- 已撤回 -->
              <template v-else-if="row.type === 'REVOKED'">
                <span class="revoked-text">[消息已撤回]</span>
              </template>
              <!-- 普通文本 -->
              <template v-else>
                {{ truncateContent(row.content) }}
              </template>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="发送时间" width="160">
          <template #default="{ row }">
            <span class="text-secondary">{{ formatDateTime(row.sendTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons" @click.stop>
              <el-button type="primary" size="small" plain @click="viewDetail(row)">
                详情
              </el-button>
              <el-popconfirm title="确定删除该消息?" @confirm="handleDelete(row)">
                <template #reference>
                  <el-button type="danger" size="small" plain>删除</el-button>
                </template>
              </el-popconfirm>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <Pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        @change="fetchMessages"
      />
    </div>

    <!-- 消息详情弹窗 -->
    <el-dialog v-model="detailVisible" title="消息详情" width="700px">
      <el-descriptions :column="2" border v-if="currentMessage">
        <el-descriptions-item label="消息ID" :span="2">{{ currentMessage.id }}</el-descriptions-item>
        <el-descriptions-item label="发送人">{{ currentMessage.senderName }}</el-descriptions-item>
        <el-descriptions-item label="接收方">
          <el-tag v-if="currentMessage.conversationType === 'GROUP'" size="small" type="warning">群</el-tag>
          {{ currentMessage.receiverName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="消息类型">
          <el-tag :type="getTypeTag(currentMessage.type)" size="small">
            {{ getTypeName(currentMessage.type) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发送时间">{{ formatDateTime(currentMessage.sendTime) }}</el-descriptions-item>
        <el-descriptions-item label="消息内容" :span="2">
          <div class="detail-content">
            <!-- 图片 -->
            <template v-if="currentMessage.type === 'IMAGE'">
              <el-image
                :src="currentMessage.content"
                :preview-src-list="[currentMessage.content]"
                :z-index="99999"
                :preview-teleported="true"
                style="max-width: 400px; max-height: 300px"
              />
            </template>
            <!-- 代码 -->
            <template v-else-if="currentMessage.type === 'CODE'">
              <div class="code-detail">
                <div class="code-header">
                  <span class="code-language">{{ parseCodeContent(currentMessage.content)?.language || 'code' }}</span>
                  <el-button size="small" @click="copyCode(currentMessage.content)">
                    <el-icon><DocumentCopy /></el-icon>
                    复制
                  </el-button>
                </div>
                <pre class="code-content">{{ parseCodeContent(currentMessage.content)?.code || currentMessage.content }}</pre>
              </div>
            </template>
            <!-- 文件 -->
            <template v-else-if="currentMessage.type === 'FILE'">
              <div class="file-detail">
                <el-icon :size="40"><Document /></el-icon>
                <div class="file-info">
                  <div class="file-name">{{ parseFileContent(currentMessage.content)?.name }}</div>
                  <div class="file-meta">{{ formatFileSize(parseFileContent(currentMessage.content)?.size) }}</div>
                </div>
              </div>
            </template>
            <!-- 转发 -->
            <template v-else-if="currentMessage.type === 'FORWARD'">
              <div class="forward-detail">
                <div class="forward-header">
                  {{ parseForwardContent(currentMessage.content)?.title || '聊天记录' }}
                  <span class="forward-count-badge">共 {{ parseForwardContent(currentMessage.content)?.count || 0 }} 条</span>
                </div>
                <div class="forward-messages">
                  <div
                    v-for="(msg, idx) in (parseForwardContent(currentMessage.content)?.messages || [])"
                    :key="idx"
                    class="forward-message-item"
                  >
                    <div class="forward-msg-header">
                      <span class="sender">{{ msg.senderName }}</span>
                      <span class="time">{{ formatDateTime(msg.sendTime) }}</span>
                    </div>
                    <div class="forward-msg-content">
                      <el-tag v-if="msg.type && msg.type !== 'TEXT'" size="small" type="info" effect="plain">
                        {{ getTypeName(msg.type) }}
                      </el-tag>
                      <span>{{ formatForwardedMessageContent(msg) }}</span>
                    </div>
                  </div>
                  <div v-if="!parseForwardContent(currentMessage.content)?.messages?.length" class="forward-empty">
                    <p>无法解析转发消息内容</p>
                    <details class="raw-content-details">
                      <summary>查看原始内容</summary>
                      <pre class="raw-content">{{ currentMessage.content }}</pre>
                    </details>
                  </div>
                </div>
              </div>
            </template>
            <!-- 已撤回 -->
            <template v-else-if="currentMessage.type === 'REVOKED'">
              <span class="revoked-text">[消息已撤回]</span>
            </template>
            <!-- 普通文本 -->
            <template v-else>
              <div class="text-content">{{ currentMessage.content }}</div>
            </template>
          </div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Delete, Document, DocumentCopy, ChatDotSquare, Clock, Picture, Share } from '@element-plus/icons-vue'
import { get, del, request } from '@im/shared/api'
import Pagination from '@/components/Pagination.vue'

interface Message {
  id: string
  conversationId: string
  senderId: number
  senderName: string
  senderAvatar: string
  type: string
  content: string
  sendTime: string
  receiverName?: string
  conversationType?: string
}

interface User {
  id: number
  username: string
  nickname: string
}

interface Stats {
  total: number
  todayTotal: number
  typeDistribution: Record<string, number>
}

const loading = ref(false)
const messages = ref<Message[]>([])
const total = ref(0)
const dateRange = ref<[string, string] | null>(null)
const selectedMessages = ref<Message[]>([])
const stats = ref<Stats>({ total: 0, todayTotal: 0, typeDistribution: {} })

// 用户搜索
const userOptions = ref<User[]>([])
const searchingUsers = ref(false)

const query = reactive({
  keyword: '',
  senderId: null as number | null,
  type: '',
  startDate: '',
  endDate: '',
  page: 1,
  size: 20,
})

const detailVisible = ref(false)
const currentMessage = ref<Message | null>(null)

// 获取统计数据
const fetchStats = async () => {
  try {
    const result = await get<Stats>('/admin/messages/stats')
    stats.value = result
  } catch (error) {
    console.error('Failed to fetch stats:', error)
  }
}

const fetchMessages = async () => {
  loading.value = true
  try {
    const params: Record<string, any> = { page: query.page, size: query.size }
    if (query.keyword) params.keyword = query.keyword
    if (query.senderId) params.senderId = query.senderId
    if (query.type) params.type = query.type
    if (query.startDate) params.startTime = query.startDate + 'T00:00:00'
    if (query.endDate) params.endTime = query.endDate + 'T23:59:59'

    const result = await get<{ list: Message[]; total: number }>('/admin/messages', params)
    messages.value = result.list
    total.value = result.total
  } catch (error) {
    console.error('Failed to fetch messages:', error)
  } finally {
    loading.value = false
  }
}

const searchUsers = async (keyword: string) => {
  if (!keyword || keyword.length < 1) {
    userOptions.value = []
    return
  }
  searchingUsers.value = true
  try {
    const result = await get<{ list: User[] }>('/admin/users', { keyword, page: 1, size: 20 })
    userOptions.value = result.list || []
  } catch (error) {
    console.error('Failed to search users:', error)
  } finally {
    searchingUsers.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  fetchMessages()
}

const handleReset = () => {
  query.keyword = ''
  query.senderId = null
  query.type = ''
  query.startDate = ''
  query.endDate = ''
  dateRange.value = null
  handleSearch()
}

const handleDateChange = (dates: [string, string] | null) => {
  if (dates) {
    query.startDate = dates[0]
    query.endDate = dates[1]
  } else {
    query.startDate = ''
    query.endDate = ''
  }
  handleSearch()
}

const handleSelectionChange = (selection: Message[]) => {
  selectedMessages.value = selection
}

const viewDetail = (message: Message) => {
  currentMessage.value = message
  detailVisible.value = true
}

const viewCode = (message: Message) => {
  currentMessage.value = message
  detailVisible.value = true
}

const handleDelete = async (message: Message) => {
  try {
    await del(`/admin/messages/${message.id}`, { reason: '管理员删除' })
    ElMessage.success('消息已删除')
    fetchMessages()
    fetchStats()
  } catch (error) {
    console.error('Failed to delete message:', error)
  }
}

const handleBatchDelete = async () => {
  if (selectedMessages.value.length === 0) return

  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedMessages.value.length} 条消息吗？`,
      '批量删除',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )

    const messageIds = selectedMessages.value.map(m => m.id)
    await request({ method: 'DELETE', url: '/admin/messages/batch', data: { messageIds, reason: '管理员批量删除' } })
    ElMessage.success('批量删除成功')
    selectedMessages.value = []
    fetchMessages()
    fetchStats()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('Failed to batch delete:', error)
    }
  }
}

const copyCode = async (content: string) => {
  try {
    const code = parseCodeContent(content)?.code || content
    await navigator.clipboard.writeText(code)
    ElMessage.success('代码已复制')
  } catch {
    ElMessage.error('复制失败')
  }
}

const getTypeName = (type: string) => {
  const types: Record<string, string> = {
    TEXT: '文本',
    IMAGE: '图片',
    FILE: '文件',
    CODE: '代码',
    SYSTEM: '系统',
    FORWARD: '转发',
    REVOKED: '已撤回',
  }
  return types[type] || type || '未知'
}

const getTypeTag = (type: string) => {
  const tags: Record<string, string> = {
    TEXT: '',
    IMAGE: 'success',
    FILE: 'warning',
    CODE: 'info',
    SYSTEM: 'danger',
    FORWARD: 'warning',
    REVOKED: 'info',
  }
  return tags[type] || ''
}

const truncateContent = (content: string) => {
  if (!content) return ''
  if (content.length > 80) {
    return content.substring(0, 80) + '...'
  }
  return content
}

const parseCodeContent = (content: string) => {
  try {
    return JSON.parse(content)
  } catch {
    return null
  }
}

const parseFileContent = (content: string) => {
  try {
    return JSON.parse(content)
  } catch {
    return null
  }
}

const parseForwardContent = (content: string) => {
  if (!content) {
    console.warn('转发消息内容为空')
    return null
  }

  try {
    let data = content

    // 如果内容是字符串，尝试解析 JSON
    if (typeof data === 'string') {
      // 处理可能的双重编码（例如 JSON 字符串被再次转义）
      try {
        data = JSON.parse(data)
        // 如果解析后还是字符串，再次尝试解析
        if (typeof data === 'string') {
          data = JSON.parse(data)
        }
      } catch (e) {
        console.warn('JSON 解析失败，尝试处理转义字符:', e)
        // 尝试替换常见的转义问题
        const unescaped = content.replace(/\\"/g, '"').replace(/\\\\/g, '\\')
        data = JSON.parse(unescaped)
      }
    }

    // 验证数据结构
    if (!data || typeof data !== 'object') {
      console.warn('转发消息数据结构无效:', data)
      return null
    }

    return {
      title: data.title || '聊天记录',
      count: Array.isArray(data.messages) ? data.messages.length : 0,
      messages: Array.isArray(data.messages) ? data.messages : []
    }
  } catch (e) {
    console.error('解析转发消息失败:', content, e)
    return null
  }
}

// 格式化转发消息中的子消息内容
const formatForwardedMessageContent = (msg: { type?: string; content?: string }) => {
  if (!msg.content) return '[消息]'

  const type = msg.type || 'TEXT'

  switch (type) {
    case 'IMAGE':
      return '[图片]'
    case 'FILE':
      try {
        const fileData = JSON.parse(msg.content)
        return `[文件] ${fileData.name || '未知文件'}`
      } catch {
        return '[文件]'
      }
    case 'CODE':
      try {
        const codeData = JSON.parse(msg.content)
        return `[代码] ${codeData.language || ''}`
      } catch {
        return '[代码]'
      }
    case 'FORWARD':
      return '[聊天记录]'
    case 'REVOKED':
      return '[已撤回]'
    case 'SYSTEM':
      return '[系统消息]'
    default:
      // TEXT 类型，直接显示内容
      return msg.content.substring(0, 100)
  }
}

const formatFileSize = (size?: number) => {
  if (!size) return ''
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
  return (size / 1024 / 1024).toFixed(1) + ' MB'
}

const formatNumber = (num: number) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num?.toLocaleString() || '0'
}

const formatDateTime = (timeStr: string) => {
  if (!timeStr) return ''
  try {
    const date = new Date(timeStr)
    if (isNaN(date.getTime())) return timeStr
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  } catch {
    return timeStr
  }
}

onMounted(() => {
  fetchMessages()
  fetchStats()
})
</script>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

.user-cell {
  display: flex;
  align-items: center;
}

.sender-avatar {
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.sender-name {
  margin-left: 8px;
  font-weight: 500;
  color: #1f2937;
  font-size: 13px;
}

.receiver-cell {
  display: flex;
  align-items: center;
  gap: 6px;
}

.receiver-name {
  color: #374151;
  font-size: 13px;
}

.message-content {
  word-break: break-all;
  max-height: 60px;
  overflow: hidden;
  color: #4b5563;
  font-size: 13px;
  line-height: 1.5;
}

.message-image-preview {
  width: 50px;
  height: 50px;
  border-radius: 4px;
  cursor: pointer;
}

.message-image-preview :deep(.el-image__inner) {
  object-fit: cover;
}

.code-preview {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: #1e1e1e;
  padding: 4px 10px;
  border-radius: 4px;
  cursor: pointer;
}

.code-preview:hover .code-hint {
  color: #409eff;
}

.code-lang {
  font-size: 11px;
  color: #e5c07b;
  text-transform: uppercase;
}

.code-hint {
  font-size: 11px;
  color: #666;
}

.file-preview {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #409eff;
  font-size: 13px;
}

.file-size {
  color: #999;
  font-size: 12px;
}

.forward-preview {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: #f5f7fa;
  padding: 6px 12px;
  border-radius: 4px;
  border-left: 3px solid #409eff;
  cursor: pointer;
  transition: background 0.2s;
}

.forward-preview:hover {
  background: #e8f4ff;
}

.forward-preview .el-icon {
  color: #409eff;
  font-size: 14px;
}

.forward-title {
  color: #333;
  font-size: 13px;
  font-weight: 500;
}

.forward-count {
  color: #999;
  font-size: 12px;
}

.revoked-text {
  color: #999;
  font-style: italic;
}

.text-secondary {
  color: #6b7280;
  font-size: 13px;
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: center;
}

.detail-content {
  max-height: 400px;
  overflow: auto;
}

.code-detail {
  background: #1e1e1e;
  border-radius: 8px;
  overflow: hidden;
}

.code-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: #2d2d2d;
  border-bottom: 1px solid #3d3d3d;
}

.code-language {
  font-size: 12px;
  color: #e5c07b;
  text-transform: uppercase;
}

.code-content {
  margin: 0;
  padding: 12px;
  font-family: 'Monaco', 'Menlo', 'Consolas', monospace;
  font-size: 13px;
  color: #d4d4d4;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 300px;
  overflow: auto;
}

.file-detail {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.file-detail .el-icon {
  color: #409eff;
}

.file-info {
  flex: 1;
}

.file-name {
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.file-meta {
  font-size: 12px;
  color: #999;
}

.forward-detail {
  background: #f5f7fa;
  border-radius: 8px;
  overflow: hidden;
  max-height: 400px;
  overflow-y: auto;
}

.forward-header {
  padding: 12px 16px;
  font-weight: 500;
  background: #e8f4ff;
  color: #409eff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: sticky;
  top: 0;
  z-index: 1;
}

.forward-count-badge {
  font-size: 12px;
  font-weight: normal;
  color: #999;
  background: #fff;
  padding: 2px 8px;
  border-radius: 10px;
}

.forward-messages {
  padding: 8px 16px;
}

.forward-message-item {
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}

.forward-message-item:last-child {
  border-bottom: none;
}

.forward-msg-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.forward-msg-header .sender {
  color: #409eff;
  font-weight: 500;
  font-size: 13px;
}

.forward-msg-header .time {
  color: #999;
  font-size: 11px;
}

.forward-msg-content {
  color: #666;
  font-size: 13px;
  line-height: 1.5;
  display: flex;
  align-items: flex-start;
  gap: 6px;
  flex-wrap: wrap;
}

.forward-msg-content .el-tag {
  flex-shrink: 0;
}

.forward-empty {
  padding: 20px;
  text-align: center;
  color: #999;
  font-size: 13px;
}

.forward-empty p {
  margin: 0 0 10px 0;
}

.raw-content-details {
  text-align: left;
  margin-top: 10px;
}

.raw-content-details summary {
  cursor: pointer;
  color: #409eff;
  font-size: 12px;
}

.raw-content {
  margin-top: 8px;
  padding: 10px;
  background: #f5f5f5;
  border-radius: 4px;
  font-size: 11px;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 200px;
  overflow: auto;
  color: #666;
}

.text-content {
  white-space: pre-wrap;
  word-break: break-all;
  line-height: 1.6;
}

/* 表格行悬浮效果 */
:deep(.el-table__row:hover) {
  background-color: #f8fafc !important;
}
</style>
