<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">消息审计</h1>
    </div>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-input
            v-model="query.keyword"
            placeholder="搜索消息内容"
            style="width: 250px"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select v-model="query.type" placeholder="消息类型" clearable style="width: 120px" @change="handleSearch">
            <el-option label="文本" value="1" />
            <el-option label="图片" value="2" />
            <el-option label="文件" value="3" />
            <el-option label="代码" value="4" />
            <el-option label="系统" value="5" />
          </el-select>

          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            @change="handleDateChange"
          />

          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table
        :data="messages"
        v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
        :row-style="{ cursor: 'pointer' }"
        @row-click="viewDetail"
      >
        <el-table-column label="发送人" width="180">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="36" :src="row.senderAvatar" class="sender-avatar">
                {{ row.senderName?.[0] }}
              </el-avatar>
              <span class="sender-name">{{ row.senderName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small" effect="light" round>
              {{ getTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="内容" min-width="300">
          <template #default="{ row }">
            <div class="message-content">
              {{ truncateContent(row.content, row.type) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="发送时间" width="160">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.sendTime }}</span>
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
      <div class="pagination">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchMessages"
          @current-change="fetchMessages"
        />
      </div>
    </div>

    <!-- 消息详情弹窗 -->
    <el-dialog v-model="detailVisible" title="消息详情" width="600px">
      <el-descriptions :column="1" border v-if="currentMessage">
        <el-descriptions-item label="消息ID">{{ currentMessage.id }}</el-descriptions-item>
        <el-descriptions-item label="会话ID">{{ currentMessage.conversationId }}</el-descriptions-item>
        <el-descriptions-item label="发送人">{{ currentMessage.senderName }}</el-descriptions-item>
        <el-descriptions-item label="消息类型">{{ getTypeName(currentMessage.type) }}</el-descriptions-item>
        <el-descriptions-item label="发送时间">{{ currentMessage.sendTime }}</el-descriptions-item>
        <el-descriptions-item label="消息内容">
          <div class="detail-content">
            <template v-if="currentMessage.type === 2">
              <el-image :src="currentMessage.content" style="max-width: 300px" />
            </template>
            <template v-else-if="currentMessage.type === 4">
              <pre class="code-content">{{ currentMessage.content }}</pre>
            </template>
            <template v-else>
              {{ currentMessage.content }}
            </template>
          </div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { get, del } from '@im/shared/api'

interface Message {
  id: number
  conversationId: number
  senderId: number
  senderName: string
  senderAvatar: string
  type: number
  content: string
  sendTime: string
}

const loading = ref(false)
const messages = ref<Message[]>([])
const total = ref(0)
const dateRange = ref<[string, string] | null>(null)

const query = reactive({
  keyword: '',
  type: '',
  startDate: '',
  endDate: '',
  page: 1,
  size: 20,
})

const detailVisible = ref(false)
const currentMessage = ref<Message | null>(null)

const fetchMessages = async () => {
  loading.value = true
  try {
    // 过滤掉空字符串参数
    const params: Record<string, any> = { page: query.page, size: query.size }
    if (query.keyword) params.keyword = query.keyword
    if (query.type) params.type = query.type
    if (query.startDate) params.startDate = query.startDate
    if (query.endDate) params.endDate = query.endDate

    const result = await get<{ list: Message[]; total: number }>('/admin/messages', params)
    messages.value = result.list
    total.value = result.total
  } catch (error) {
    console.error('Failed to fetch messages:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  fetchMessages()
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

const viewDetail = (message: Message) => {
  currentMessage.value = message
  detailVisible.value = true
}

const handleDelete = async (message: Message) => {
  try {
    await del(`/admin/messages/${message.id}`, { reason: '管理员删除' })
    ElMessage.success('消息已删除')
    fetchMessages()
  } catch (error) {
    console.error('Failed to delete message:', error)
  }
}

const getTypeName = (type: number) => {
  const types: Record<number, string> = {
    1: '文本',
    2: '图片',
    3: '文件',
    4: '代码',
    5: '系统',
  }
  return types[type] || '未知'
}

const getTypeTag = (type: number) => {
  const tags: Record<number, string> = {
    1: '',
    2: 'success',
    3: 'warning',
    4: 'info',
    5: 'danger',
  }
  return tags[type] || ''
}

const truncateContent = (content: string, type: number) => {
  if (type === 2) return '[图片]'
  if (type === 3) return '[文件]'
  if (type === 4) return '[代码]'
  if (content.length > 100) {
    return content.substring(0, 100) + '...'
  }
  return content
}

onMounted(() => {
  fetchMessages()
})
</script>

<style scoped>
.user-cell {
  display: flex;
  align-items: center;
}

.sender-avatar {
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.sender-name {
  margin-left: 10px;
  font-weight: 500;
  color: #1f2937;
}

.message-content {
  word-break: break-all;
  max-height: 60px;
  overflow: hidden;
  color: #4b5563;
  font-size: 13px;
  line-height: 1.5;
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

.code-content {
  background: #f5f5f5;
  padding: 12px;
  border-radius: 4px;
  overflow-x: auto;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 表格行悬浮效果 */
:deep(.el-table__row:hover) {
  background-color: #f8fafc !important;
}
</style>
