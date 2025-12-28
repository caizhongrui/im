<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">群组管理</h1>
    </div>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-input
            v-model="query.keyword"
            placeholder="搜索群组名称"
            style="width: 250px"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>
        <div class="table-toolbar-right">
          <el-button type="primary" @click="showCreateDialog">
            <el-icon><Plus /></el-icon>
            创建群组
          </el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table
        :data="groups"
        v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
      >
        <el-table-column label="头像" width="70" align="center">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.avatar" shape="square">
              {{ row.name?.[0] }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column label="群名称" min-width="150">
          <template #default="{ row }">
            <span class="text-primary">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column label="群主" width="120">
          <template #default="{ row }">
            <span>{{ row.ownerName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="成员数" width="90" align="center">
          <template #default="{ row }">
            <span class="member-count">{{ row.memberCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">
            <span class="text-secondary">{{ formatDateTime(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons" @click.stop>
              <el-button type="primary" size="small" plain @click="viewMembers(row)">
                成员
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
                    <el-dropdown-item @click="viewGroupMessages(row)">
                      <el-icon><ChatDotRound /></el-icon>
                      查看消息
                    </el-dropdown-item>
                    <el-dropdown-item @click="showTransferOwner(row)">
                      <el-icon><Switch /></el-icon>
                      更换群主
                    </el-dropdown-item>
                    <el-dropdown-item divided @click="confirmDissolve(row)">
                      <el-icon><Delete /></el-icon>
                      解散群组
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
          @size-change="fetchGroups"
          @current-change="fetchGroups"
        />
      </div>
    </div>

    <!-- 群组详情弹窗 -->
    <el-dialog v-model="detailVisible" title="群组详情" width="600px">
      <el-descriptions :column="2" border v-if="currentGroup">
        <el-descriptions-item label="ID">{{ currentGroup.id }}</el-descriptions-item>
        <el-descriptions-item label="群名称">{{ currentGroup.name }}</el-descriptions-item>
        <el-descriptions-item label="群主">{{ currentGroup.ownerName }}</el-descriptions-item>
        <el-descriptions-item label="成员数">{{ currentGroup.memberCount }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentGroup.createdAt) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 群成员弹窗 -->
    <el-dialog v-model="membersVisible" title="群成员" width="700px">
      <div class="members-toolbar">
        <el-button type="primary" size="small" @click="showAddMemberDialog">
          <el-icon><Plus /></el-icon>
          添加成员
        </el-button>
      </div>
      <el-table :data="members" max-height="400">
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column label="用户" min-width="150">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="32" :src="row.avatar">
                {{ row.nickname?.[0] }}
              </el-avatar>
              <span class="ml-2">{{ row.nickname }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)">{{ getRoleName(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="加入时间" width="170">
          <template #default="{ row }">
            <span class="text-secondary">{{ formatDateTime(row.joinTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-popconfirm
              v-if="row.role !== 'OWNER'"
              title="确定移除该成员?"
              @confirm="handleRemoveMember(row)"
            >
              <template #reference>
                <el-button type="danger" link size="small">移除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 群消息弹窗 -->
    <el-dialog
      v-model="messagesVisible"
      :title="`${messagesGroup?.name} 的消息记录`"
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
        :data="groupMessages"
        v-loading="messagesLoading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
        max-height="50vh"
      >
        <el-table-column label="发送人" width="140">
          <template #default="{ row }">
            <div class="sender-cell">
              <el-avatar :size="28" :src="row.senderAvatar">
                {{ row.senderName?.[0] }}
              </el-avatar>
              <span class="sender-name">{{ row.senderName }}</span>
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
            <span class="text-secondary">{{ formatDateTime(row.sendTime) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!messagesLoading && groupMessages.length === 0" description="暂无消息记录" />

      <div class="messages-pagination" v-if="messagesTotal > 0">
        <el-pagination
          v-model:current-page="messagesQuery.page"
          v-model:page-size="messagesQuery.size"
          :total="messagesTotal"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchGroupMessages"
          @current-change="fetchGroupMessages"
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

    <!-- 创建群组弹窗 -->
    <el-dialog v-model="createVisible" title="创建群组" width="500px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="80px">
        <el-form-item label="群名称" prop="name">
          <el-input v-model="createForm.name" placeholder="请输入群名称" />
        </el-form-item>
        <el-form-item label="群主" prop="ownerId">
          <el-select
            v-model="createForm.ownerId"
            filterable
            remote
            :remote-method="searchUsers"
            :loading="searchingUsers"
            placeholder="搜索并选择群主"
            style="width: 100%"
          >
            <el-option
              v-for="user in userOptions"
              :key="user.id"
              :label="`${user.nickname} (${user.username})`"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="初始成员">
          <el-select
            v-model="createForm.memberIds"
            multiple
            filterable
            remote
            :remote-method="searchUsers"
            :loading="searchingUsers"
            placeholder="搜索并选择成员（可选）"
            style="width: 100%"
          >
            <el-option
              v-for="user in userOptions"
              :key="user.id"
              :label="`${user.nickname} (${user.username})`"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="creating">创建</el-button>
      </template>
    </el-dialog>

    <!-- 更换群主弹窗 -->
    <el-dialog v-model="transferVisible" title="更换群主" width="500px">
      <el-form label-width="80px">
        <el-form-item label="当前群主">
          <span>{{ transferGroup?.ownerName }}</span>
        </el-form-item>
        <el-form-item label="新群主">
          <el-select
            v-model="newOwnerId"
            filterable
            placeholder="选择新群主"
            style="width: 100%"
          >
            <el-option
              v-for="member in transferMembers"
              :key="member.userId"
              :label="member.nickname"
              :value="member.userId"
              :disabled="member.role === 'OWNER'"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="transferVisible = false">取消</el-button>
        <el-button type="primary" @click="handleTransferOwner" :loading="transferring">确定</el-button>
      </template>
    </el-dialog>

    <!-- 添加成员弹窗 -->
    <el-dialog v-model="addMemberVisible" title="添加成员" width="500px">
      <el-form label-width="80px">
        <el-form-item label="选择用户">
          <el-select
            v-model="addMemberUserId"
            filterable
            remote
            :remote-method="searchUsers"
            :loading="searchingUsers"
            placeholder="搜索并选择用户"
            style="width: 100%"
          >
            <el-option
              v-for="user in userOptions"
              :key="user.id"
              :label="`${user.nickname} (${user.username})`"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addMemberVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddMember" :loading="addingMember">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, ArrowDown, View, Delete, ChatDotRound, Document, DocumentCopy, Plus, Switch } from '@element-plus/icons-vue'
import { get, post, del } from '@im/shared/api'

interface Group {
  id: number
  conversationId: number
  name: string
  avatar: string
  ownerId: number
  ownerName: string
  memberCount: number
  createdAt: string
}

interface Member {
  userId: number
  nickname: string
  avatar: string
  role: string
  joinTime: string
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
}

interface User {
  id: number
  username: string
  nickname: string
  avatar: string
}

const loading = ref(false)
const groups = ref<Group[]>([])
const total = ref(0)

const query = reactive({
  keyword: '',
  page: 1,
  size: 20,
})

const detailVisible = ref(false)
const currentGroup = ref<Group | null>(null)

const membersVisible = ref(false)
const members = ref<Member[]>([])
const selectedGroupId = ref<number | null>(null)

// 群消息弹窗
const messagesVisible = ref(false)
const messagesLoading = ref(false)
const messagesGroup = ref<Group | null>(null)
const groupMessages = ref<Message[]>([])
const messagesTotal = ref(0)
const messagesQuery = reactive({
  keyword: '',
  page: 1,
  size: 10,
})

// 代码预览弹窗
const codePreviewVisible = ref(false)
const currentCode = ref<{ code: string; language: string; lineCount: number } | null>(null)

// 创建群组弹窗
const createVisible = ref(false)
const creating = ref(false)
const createFormRef = ref<FormInstance>()
const createForm = reactive({
  name: '',
  ownerId: null as number | null,
  memberIds: [] as number[]
})
const createRules: FormRules = {
  name: [{ required: true, message: '请输入群名称', trigger: 'blur' }],
  ownerId: [{ required: true, message: '请选择群主', trigger: 'change' }]
}

// 用户搜索
const userOptions = ref<User[]>([])
const searchingUsers = ref(false)

// 更换群主弹窗
const transferVisible = ref(false)
const transferring = ref(false)
const transferGroup = ref<Group | null>(null)
const transferMembers = ref<Member[]>([])
const newOwnerId = ref<number | null>(null)

// 添加成员弹窗
const addMemberVisible = ref(false)
const addingMember = ref(false)
const addMemberUserId = ref<number | null>(null)

const fetchGroups = async () => {
  loading.value = true
  try {
    const params: Record<string, any> = { page: query.page, size: query.size }
    if (query.keyword) params.keyword = query.keyword

    const result = await get<{ list: Group[]; total: number }>('/admin/groups', params)
    groups.value = result.list
    total.value = Number(result.total) || 0
  } catch (error) {
    console.error('Failed to fetch groups:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  fetchGroups()
}

const viewDetail = (group: Group) => {
  currentGroup.value = group
  detailVisible.value = true
}

const viewMembers = async (group: Group) => {
  selectedGroupId.value = group.id
  try {
    members.value = await get<Member[]>(`/admin/groups/${group.id}/members`)
    membersVisible.value = true
  } catch (error) {
    console.error('Failed to fetch members:', error)
  }
}

const viewGroupMessages = async (group: Group) => {
  messagesGroup.value = group
  messagesQuery.keyword = ''
  messagesQuery.page = 1
  groupMessages.value = []
  messagesTotal.value = 0
  messagesVisible.value = true
  await fetchGroupMessages()
}

const fetchGroupMessages = async () => {
  if (!messagesGroup.value) return
  messagesLoading.value = true
  try {
    const params: Record<string, any> = {
      conversationId: messagesGroup.value.conversationId,
      page: messagesQuery.page,
      size: messagesQuery.size,
    }
    if (messagesQuery.keyword) {
      params.keyword = messagesQuery.keyword
    }
    const result = await get<{ list: Message[]; total: number }>('/admin/messages', params)
    groupMessages.value = result.list || []
    messagesTotal.value = Number(result.total) || 0
  } catch (error) {
    console.error('Failed to fetch group messages:', error)
  } finally {
    messagesLoading.value = false
  }
}

const handleMessagesSearch = () => {
  messagesQuery.page = 1
  fetchGroupMessages()
}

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

const confirmDissolve = (group: Group) => {
  ElMessageBox.confirm(
    `确定要解散群组 "${group.name}" 吗？此操作不可恢复！`,
    '解散群组',
    {
      confirmButtonText: '确定解散',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => handleDissolve(group)).catch(() => {})
}

const handleDissolve = async (group: Group) => {
  try {
    await post(`/admin/groups/${group.id}/dissolve`, { reason: '管理员解散' })
    ElMessage.success('群组已解散')
    fetchGroups()
  } catch (error) {
    console.error('Failed to dissolve group:', error)
  }
}

const handleRemoveMember = async (member: Member) => {
  if (!selectedGroupId.value) return
  try {
    await del(`/admin/groups/${selectedGroupId.value}/members/${member.userId}`)
    ElMessage.success('成员已移除')
    viewMembers({ id: selectedGroupId.value } as Group)
  } catch (error) {
    console.error('Failed to remove member:', error)
  }
}

// 搜索用户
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

// 显示创建群组弹窗
const showCreateDialog = () => {
  createForm.name = ''
  createForm.ownerId = null
  createForm.memberIds = []
  userOptions.value = []
  createVisible.value = true
}

// 创建群组
const handleCreate = async () => {
  if (!createFormRef.value) return
  await createFormRef.value.validate(async (valid) => {
    if (!valid) return
    creating.value = true
    try {
      await post('/admin/groups', {
        name: createForm.name,
        ownerId: createForm.ownerId,
        memberIds: createForm.memberIds
      })
      ElMessage.success('群组创建成功')
      createVisible.value = false
      fetchGroups()
    } catch (error: any) {
      console.error('Failed to create group:', error)
      ElMessage.error(error?.message || '创建失败')
    } finally {
      creating.value = false
    }
  })
}

// 显示更换群主弹窗
const showTransferOwner = async (group: Group) => {
  transferGroup.value = group
  newOwnerId.value = null
  try {
    transferMembers.value = await get<Member[]>(`/admin/groups/${group.id}/members`)
    transferVisible.value = true
  } catch (error) {
    console.error('Failed to fetch members:', error)
  }
}

// 更换群主
const handleTransferOwner = async () => {
  if (!transferGroup.value || !newOwnerId.value) {
    ElMessage.warning('请选择新群主')
    return
  }
  transferring.value = true
  try {
    await post(`/admin/groups/${transferGroup.value.id}/transfer-owner`, {
      newOwnerId: newOwnerId.value
    })
    ElMessage.success('群主已更换')
    transferVisible.value = false
    fetchGroups()
  } catch (error: any) {
    console.error('Failed to transfer owner:', error)
    ElMessage.error(error?.message || '更换失败')
  } finally {
    transferring.value = false
  }
}

// 显示添加成员弹窗
const showAddMemberDialog = () => {
  addMemberUserId.value = null
  userOptions.value = []
  addMemberVisible.value = true
}

// 添加成员
const handleAddMember = async () => {
  if (!selectedGroupId.value || !addMemberUserId.value) {
    ElMessage.warning('请选择用户')
    return
  }
  addingMember.value = true
  try {
    await post(`/admin/groups/${selectedGroupId.value}/members`, {
      userId: addMemberUserId.value
    })
    ElMessage.success('成员已添加')
    addMemberVisible.value = false
    viewMembers({ id: selectedGroupId.value } as Group)
  } catch (error: any) {
    console.error('Failed to add member:', error)
    ElMessage.error(error?.message || '添加失败')
  } finally {
    addingMember.value = false
  }
}

const getRoleName = (role: string) => {
  const roles: Record<string, string> = {
    OWNER: '群主',
    ADMIN: '管理员',
    MEMBER: '成员',
  }
  return roles[role] || role
}

const getRoleType = (role: string) => {
  const types: Record<string, string> = {
    OWNER: 'danger',
    ADMIN: 'warning',
    MEMBER: 'info',
  }
  return types[role] || 'info'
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

onMounted(() => {
  fetchGroups()
})
</script>

<style scoped>
.group-cell {
  display: flex;
  align-items: center;
}

.group-avatar {
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.group-info {
  margin-left: 12px;
  min-width: 0;
}

.group-name {
  font-weight: 600;
  color: #1f2937;
  font-size: 14px;
  margin-bottom: 4px;
}

.group-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.group-owner {
  font-size: 12px;
  color: #6b7280;
}

.member-count {
  font-weight: 500;
  color: #409EFF;
}

.text-secondary {
  color: #6b7280;
  font-size: 13px;
}

.text-primary {
  color: #1f2937;
  font-weight: 500;
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: center;
}

.user-cell {
  display: flex;
  align-items: center;
}

.ml-2 {
  margin-left: 8px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.table-toolbar-right {
  margin-left: auto;
}

.members-toolbar {
  margin-bottom: 12px;
}

/* 消息弹窗相关样式 */
.messages-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.sender-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.sender-name {
  color: #374151;
  font-size: 13px;
}

.messages-pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

/* 消息内容样式 */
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
  cursor: pointer;
}

.message-code .code-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 10px;
  background: #2d2d2d;
  border-bottom: 1px solid #3d3d3d;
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

/* 表格行悬浮效果 */
:deep(.el-table__row:hover) {
  background-color: #f8fafc !important;
}
</style>
