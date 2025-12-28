<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">用户管理</h1>
      <div class="page-actions">
        <el-button type="primary" @click="openCreateDialog">
          <el-icon><Plus /></el-icon>
          新增用户
        </el-button>
      </div>
    </div>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-input
            v-model="query.keyword"
            placeholder="搜索用户名/昵称/邮箱"
            style="width: 250px"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="handleSearch">
            <el-option label="正常" value="ACTIVE" />
            <el-option label="禁用" value="DISABLED" />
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
        :data="users"
        v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
      >
        <el-table-column label="头像" width="70" align="center">
          <template #default="{ row }">
            <el-avatar :size="36" :src="row.avatar">
              {{ row.nickname?.[0] || row.username?.[0] }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column label="用户名" width="120">
          <template #default="{ row }">
            <span class="text-primary">{{ row.username }}</span>
          </template>
        </el-table-column>
        <el-table-column label="昵称" width="120">
          <template #default="{ row }">
            <span>{{ row.nickname || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="邮箱" min-width="180">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.email || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="手机号" width="130">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.phone || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 'ACTIVE' ? 'success' : 'danger'"
              size="small"
              effect="light"
              round
            >
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最后登录" width="170">
          <template #default="{ row }">
            <span class="text-secondary">{{ formatDateTime(row.lastLoginTime) || '从未登录' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="170">
          <template #default="{ row }">
            <span class="text-secondary">{{ formatDateTime(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons" @click.stop>
              <el-button
                v-if="row.status === 'ACTIVE'"
                type="warning"
                size="small"
                plain
                @click="handleDisable(row)"
              >
                禁用
              </el-button>
              <el-button
                v-else
                type="success"
                size="small"
                plain
                @click="handleEnable(row)"
              >
                启用
              </el-button>
              <el-dropdown trigger="click">
                <el-button size="small" plain>
                  更多
                  <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="viewDetail(row)">
                      <el-icon><View /></el-icon>
                      查看详情
                    </el-dropdown-item>
                    <el-dropdown-item @click="viewUserMessages(row)">
                      <el-icon><ChatDotRound /></el-icon>
                      查看消息
                    </el-dropdown-item>
                    <el-dropdown-item divided @click="confirmResetPassword(row)">
                      <el-icon><Key /></el-icon>
                      重置密码
                    </el-dropdown-item>
                    <el-dropdown-item divided @click="confirmDelete(row)">
                      <el-icon><Delete /></el-icon>
                      删除用户
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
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
          @size-change="fetchUsers"
          @current-change="fetchUsers"
        />
      </div>
    </div>

    <!-- 用户详情弹窗 -->
    <el-dialog v-model="detailVisible" title="用户详情" width="600px">
      <el-descriptions :column="2" border v-if="currentUser">
        <el-descriptions-item label="ID">{{ currentUser.id }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ currentUser.username }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ currentUser.nickname }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentUser.status === 'ACTIVE' ? 'success' : 'danger'">
            {{ currentUser.statusText }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentUser.email }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentUser.phone }}</el-descriptions-item>
        <el-descriptions-item label="最后登录">{{ currentUser.lastLoginTime }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ currentUser.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 禁用原因弹窗 -->
    <el-dialog v-model="disableVisible" title="禁用用户" width="400px">
      <el-form>
        <el-form-item label="禁用原因">
          <el-input v-model="disableReason" type="textarea" rows="3" placeholder="请输入禁用原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="disableVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDisable">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新增用户弹窗 -->
    <el-dialog v-model="createVisible" title="新增用户" width="500px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="createForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="createForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="createForm.nickname" placeholder="请输入昵称（可选）" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="createForm.email" placeholder="请输入邮箱（可选）" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="createForm.phone" placeholder="请输入手机号（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="createLoading" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>

    <!-- 用户消息弹窗 -->
    <el-dialog
      v-model="messagesVisible"
      :title="`${messagesUser?.nickname || messagesUser?.username} 的消息记录`"
      width="900px"
      top="5vh"
    >
      <!-- 搜索栏 -->
      <div class="messages-toolbar">
        <el-input
          v-model="messagesQuery.keyword"
          placeholder="搜索消息内容"
          style="width: 300px"
          clearable
          @keyup.enter="handleMessagesSearch"
          @clear="handleMessagesSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="handleMessagesSearch">搜索</el-button>
      </div>

      <el-table
        :data="userMessages"
        v-loading="messagesLoading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
        max-height="50vh"
      >
        <el-table-column label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small" effect="light" round>
              {{ getTypeName(row.type) }}
            </el-tag>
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
        <el-table-column label="内容" min-width="320">
          <template #default="{ row }">
            <!-- 图片消息 -->
            <div v-if="row.type === 'IMAGE'" class="message-image">
              <el-image
                :src="row.content"
                :preview-src-list="[row.content]"
                fit="cover"
                style="width: 60px; height: 60px; border-radius: 4px;"
              >
                <template #error>
                  <div class="image-error">[图片加载失败]</div>
                </template>
              </el-image>
            </div>
            <!-- 代码消息 -->
            <div v-else-if="row.type === 'CODE'" class="message-code" @click.stop="viewCode(row.content)">
              <div class="code-header">
                <span class="code-lang">{{ parseCodeContent(row.content)?.language || 'code' }}</span>
                <span class="code-view-hint">点击查看</span>
              </div>
              <pre>{{ getCodePreview(row.content) }}</pre>
            </div>
            <!-- 文件消息 -->
            <div v-else-if="row.type === 'FILE'" class="message-file">
              <el-icon><Document /></el-icon>
              <span>{{ parseFileContent(row.content)?.name || '[文件]' }}</span>
            </div>
            <!-- 转发消息 -->
            <div v-else-if="row.type === 'FORWARD'" class="message-forward">
              <div class="forward-title">{{ parseForwardContent(row.content)?.title }}</div>
              <div class="forward-preview" v-for="(line, idx) in (parseForwardContent(row.content)?.preview || [])" :key="idx">
                {{ line }}
              </div>
              <div class="forward-count">共 {{ parseForwardContent(row.content)?.count }} 条消息</div>
            </div>
            <!-- 已撤回 -->
            <div v-else-if="row.type === 'REVOKED'" class="message-revoked">[消息已撤回]</div>
            <!-- 普通文本 -->
            <div v-else class="message-text">{{ row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column label="发送时间" width="170">
          <template #default="{ row }">
            <span class="text-secondary">{{ formatMessageTime(row.sendTime) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!messagesLoading && userMessages.length === 0" description="暂无消息记录" />

      <div class="messages-pagination" v-if="messagesTotal > 0">
        <el-pagination
          v-model:current-page="messagesQuery.page"
          v-model:page-size="messagesQuery.size"
          :total="messagesTotal"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchUserMessages"
          @current-change="fetchUserMessages"
        />
      </div>
    </el-dialog>

    <!-- 代码预览弹窗 -->
    <el-dialog
      v-model="codePreviewVisible"
      title="代码详情"
      width="800px"
      top="5vh"
      :close-on-click-modal="true"
    >
      <div class="code-preview-dialog" v-if="currentCode">
        <div class="code-preview-header">
          <div class="code-preview-info">
            <span class="code-preview-lang">{{ currentCode.language || 'code' }}</span>
            <span class="code-preview-lines">{{ currentCode.lineCount }} 行</span>
          </div>
          <el-button size="small" @click="copyFullCode">
            <el-icon><DocumentCopy /></el-icon>
            复制代码
          </el-button>
        </div>
        <div class="code-preview-content">
          <pre><code>{{ currentCode.code }}</code></pre>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, ArrowDown, View, Key, Plus, Delete, ChatDotRound, Document, DocumentCopy } from '@element-plus/icons-vue'
import { get, post, del } from '@im/shared/api'
import type { FormInstance, FormRules } from 'element-plus'

interface User {
  id: number
  username: string
  nickname: string
  avatar: string
  email: string
  phone: string
  status: string
  statusText: string
  lastLoginTime: string
  createdAt: string
}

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

const loading = ref(false)
const users = ref<User[]>([])
const total = ref(0)
const dateRange = ref<[string, string] | null>(null)

const query = reactive({
  keyword: '',
  status: '',
  startDate: '',
  endDate: '',
  page: 1,
  size: 20,
})

const detailVisible = ref(false)
const currentUser = ref<User | null>(null)

const disableVisible = ref(false)
const disableReason = ref('')
const userToDisable = ref<User | null>(null)

// 新增用户
const createVisible = ref(false)
const createLoading = ref(false)
const createFormRef = ref<FormInstance>()
const createForm = reactive({
  username: '',
  password: '',
  nickname: '',
  email: '',
  phone: '',
})
const createRules = reactive<FormRules>({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度 3-50 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度 6-100 个字符', trigger: 'blur' },
  ],
})

// 用户消息弹窗
const messagesVisible = ref(false)
const messagesLoading = ref(false)
const messagesUser = ref<User | null>(null)
const userMessages = ref<Message[]>([])
const messagesTotal = ref(0)
const messagesQuery = reactive({
  keyword: '',
  page: 1,
  size: 10,
})

// 代码预览弹窗
const codePreviewVisible = ref(false)
const currentCode = ref<{ code: string; language: string; lineCount: number } | null>(null)

const viewCode = (content: string) => {
  try {
    const parsed = JSON.parse(content)
    const code = parsed.code || ''
    currentCode.value = {
      code,
      language: parsed.language || 'code',
      lineCount: code.split('\n').length
    }
    codePreviewVisible.value = true
  } catch {
    currentCode.value = {
      code: content,
      language: 'text',
      lineCount: content.split('\n').length
    }
    codePreviewVisible.value = true
  }
}

const copyFullCode = async () => {
  if (!currentCode.value) return
  try {
    await navigator.clipboard.writeText(currentCode.value.code)
    ElMessage.success('代码已复制')
  } catch {
    ElMessage.error('复制失败')
  }
}

const fetchUsers = async () => {
  loading.value = true
  try {
    // 过滤掉空字符串参数
    const params: Record<string, any> = { page: query.page, size: query.size }
    if (query.keyword) params.keyword = query.keyword
    if (query.status) params.status = query.status
    if (query.startDate) params.startDate = query.startDate
    if (query.endDate) params.endDate = query.endDate

    const result = await get<{ list: User[]; total: number }>('/admin/users', params)
    users.value = result.list
    total.value = Number(result.total)
  } catch (error) {
    console.error('Failed to fetch users:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  fetchUsers()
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

const viewDetail = (user: User) => {
  currentUser.value = user
  detailVisible.value = true
}

const viewUserMessages = async (user: User) => {
  messagesUser.value = user
  messagesQuery.keyword = ''
  messagesQuery.page = 1
  userMessages.value = []
  messagesTotal.value = 0
  messagesVisible.value = true
  await fetchUserMessages()
}

const fetchUserMessages = async () => {
  if (!messagesUser.value) return
  messagesLoading.value = true
  try {
    const params: Record<string, any> = {
      senderId: messagesUser.value.id,
      page: messagesQuery.page,
      size: messagesQuery.size,
    }
    if (messagesQuery.keyword) {
      params.keyword = messagesQuery.keyword
    }
    const result = await get<{ list: Message[]; total: number }>('/admin/messages', params)
    userMessages.value = result.list || []
    messagesTotal.value = Number(result.total) || 0
  } catch (error) {
    console.error('Failed to fetch user messages:', error)
  } finally {
    messagesLoading.value = false
  }
}

const handleMessagesSearch = () => {
  messagesQuery.page = 1
  fetchUserMessages()
}

const getTypeName = (type: string) => {
  const types: Record<string, string> = {
    TEXT: '文本',
    IMAGE: '图片',
    FILE: '文件',
    CODE: '代码',
    SYSTEM: '系统',
    REVOKED: '已撤回',
    FORWARD: '转发',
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
    REVOKED: 'info',
    FORWARD: 'warning',
  }
  return tags[type] || ''
}

// 解析文件内容
const parseFileContent = (content: string) => {
  try {
    return JSON.parse(content)
  } catch {
    return null
  }
}

// 解析代码内容
const parseCodeContent = (content: string) => {
  try {
    return JSON.parse(content)
  } catch {
    return null
  }
}

// 获取代码预览
const getCodePreview = (content: string) => {
  try {
    const parsed = JSON.parse(content)
    const code = parsed.code || ''
    const lines = code.split('\n').slice(0, 5)
    let preview = lines.join('\n')
    if (code.split('\n').length > 5) {
      preview += '\n...'
    }
    return preview
  } catch {
    return content?.substring(0, 100) || ''
  }
}

// 解析转发消息内容
const parseForwardContent = (content: string) => {
  try {
    const data = JSON.parse(content)
    return {
      title: data.title || '聊天记录',
      count: data.messages?.length || 0,
      preview: data.messages?.slice(0, 3).map((m: any) => `${m.senderName}: ${m.content?.substring(0, 20) || '[消息]'}`) || []
    }
  } catch {
    return null
  }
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

const formatMessageTime = formatDateTime

const handleDisable = (user: User) => {
  userToDisable.value = user
  disableReason.value = ''
  disableVisible.value = true
}

const confirmDisable = async () => {
  if (!userToDisable.value) return
  try {
    await post(`/admin/users/${userToDisable.value.id}/disable`, { reason: disableReason.value })
    ElMessage.success('用户已禁用')
    disableVisible.value = false
    fetchUsers()
  } catch (error) {
    console.error('Failed to disable user:', error)
  }
}

const handleEnable = async (user: User) => {
  try {
    await post(`/admin/users/${user.id}/enable`)
    ElMessage.success('用户已启用')
    fetchUsers()
  } catch (error) {
    console.error('Failed to enable user:', error)
  }
}

const confirmResetPassword = (user: User) => {
  ElMessageBox.confirm(
    `确定要重置用户 "${user.nickname || user.username}" 的密码吗？`,
    '重置密码',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => handleResetPassword(user)).catch(() => {})
}

const handleResetPassword = async (user: User) => {
  try {
    const result = await post<{ newPassword: string }>(`/admin/users/${user.id}/reset-password`)
    ElMessageBox.alert(
      `新密码: <strong style="color: #409EFF; font-size: 16px;">${result.newPassword}</strong><br/><small style="color: #909399;">请妥善保管，此密码只显示一次</small>`,
      '密码重置成功',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '我已记录',
      }
    )
  } catch (error) {
    console.error('Failed to reset password:', error)
  }
}

const openCreateDialog = () => {
  createForm.username = ''
  createForm.password = ''
  createForm.nickname = ''
  createForm.email = ''
  createForm.phone = ''
  createVisible.value = true
}

const handleCreate = async () => {
  if (!createFormRef.value) return
  await createFormRef.value.validate(async (valid) => {
    if (!valid) return
    createLoading.value = true
    try {
      await post('/admin/users', createForm)
      ElMessage.success('用户创建成功')
      createVisible.value = false
      fetchUsers()
    } catch (error: any) {
      console.error('Failed to create user:', error)
      ElMessage.error(error?.message || '创建用户失败')
    } finally {
      createLoading.value = false
    }
  })
}

const confirmDelete = (user: User) => {
  ElMessageBox.confirm(
    `确定要删除用户 "${user.nickname || user.username}" 吗？此操作不可恢复！`,
    '删除用户',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger',
    }
  ).then(() => handleDelete(user)).catch(() => {})
}

const handleDelete = async (user: User) => {
  try {
    await del(`/admin/users/${user.id}`)
    ElMessage.success('用户已删除')
    fetchUsers()
  } catch (error) {
    console.error('Failed to delete user:', error)
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.user-cell {
  display: flex;
  align-items: center;
}

.user-avatar {
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.user-info {
  margin-left: 12px;
  min-width: 0;
}

.user-name {
  font-weight: 600;
  color: #1f2937;
  font-size: 14px;
  margin-bottom: 2px;
}

.user-username {
  font-size: 12px;
  color: #6b7280;
}

.text-secondary {
  color: #6b7280;
  font-size: 13px;
}

.text-primary {
  color: #1f2937;
  font-weight: 500;
}

.message-content {
  word-break: break-all;
  max-height: 60px;
  overflow: hidden;
  color: #4b5563;
  font-size: 13px;
  line-height: 1.5;
}

.message-image {
  display: flex;
  align-items: center;
}

.image-error {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #999;
  font-size: 12px;
  border-radius: 4px;
}

.message-code {
  background: #1e1e1e;
  border-radius: 6px;
  overflow: hidden;
  max-width: 400px;
}

.message-code .code-header {
  padding: 6px 10px;
  background: #2d2d2d;
  border-bottom: 1px solid #3d3d3d;
}

.message-code .code-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.message-code .code-lang {
  font-size: 11px;
  color: #888;
  text-transform: uppercase;
}

.message-code .code-view-hint {
  font-size: 11px;
  color: #666;
}

.message-code:hover {
  cursor: pointer;
}

.message-code:hover .code-view-hint {
  color: #409eff;
}

.message-code pre {
  margin: 0;
  padding: 10px;
  font-family: 'Monaco', 'Menlo', 'Consolas', monospace;
  font-size: 12px;
  color: #d4d4d4;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 100px;
  overflow: hidden;
  line-height: 1.4;
}

.message-file {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #409eff;
  font-size: 13px;
}

.message-forward {
  background: #f5f7fa;
  border-radius: 4px;
  padding: 8px;
  border-left: 3px solid #409eff;
}

.forward-title {
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
  font-size: 13px;
}

.forward-preview {
  color: #666;
  font-size: 12px;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.forward-count {
  color: #999;
  font-size: 11px;
  margin-top: 4px;
}

.message-revoked {
  color: #999;
  font-style: italic;
  font-size: 13px;
}

.message-text {
  color: #4b5563;
  font-size: 13px;
  line-height: 1.5;
  word-break: break-all;
}

.messages-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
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

.action-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: center;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.messages-pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

/* 表格行悬浮效果 */
:deep(.el-table__row:hover) {
  background-color: #f8fafc !important;
}

/* 状态标签样式优化 */
:deep(.el-tag--success) {
  background-color: #ecfdf5;
  border-color: #a7f3d0;
  color: #059669;
}

:deep(.el-tag--danger) {
  background-color: #fef2f2;
  border-color: #fecaca;
  color: #dc2626;
}

/* 代码预览弹窗 */
.code-preview-dialog {
  background: #1e1e1e;
  border-radius: 8px;
  overflow: hidden;
}

.code-preview-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: #2d2d2d;
  border-bottom: 1px solid #3d3d3d;
}

.code-preview-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.code-preview-lang {
  font-size: 13px;
  color: #e5c07b;
  text-transform: uppercase;
  font-weight: 500;
}

.code-preview-lines {
  font-size: 12px;
  color: #888;
}

.code-preview-content {
  max-height: 60vh;
  overflow: auto;
}

.code-preview-content pre {
  margin: 0;
  padding: 16px;
  background: #1e1e1e;
}

.code-preview-content code {
  font-family: 'Monaco', 'Menlo', 'Consolas', monospace;
  font-size: 13px;
  color: #d4d4d4;
  line-height: 1.6;
  white-space: pre;
}
</style>
