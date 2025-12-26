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
      </div>

      <!-- 表格 -->
      <el-table :data="groups" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="群组" min-width="200">
          <template #default="{ row }">
            <div class="group-cell">
              <el-avatar :size="40" :src="row.avatar" shape="square">
                {{ row.name?.[0] }}
              </el-avatar>
              <div class="group-info">
                <div class="group-name">{{ row.name }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="群主" min-width="150">
          <template #default="{ row }">
            {{ row.ownerName }}
          </template>
        </el-table-column>
        <el-table-column prop="memberCount" label="成员数" width="100" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button type="info" link @click="viewMembers(row)">成员</el-button>
            <el-popconfirm title="确定解散该群组?" @confirm="handleDissolve(row)">
              <template #reference>
                <el-button type="danger" link>解散</el-button>
              </template>
            </el-popconfirm>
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
        <el-descriptions-item label="创建时间">{{ currentGroup.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 群成员弹窗 -->
    <el-dialog v-model="membersVisible" title="群成员" width="700px">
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
        <el-table-column prop="joinTime" label="加入时间" width="180" />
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { get, post, del } from '@im/shared/api'

interface Group {
  id: number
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

const fetchGroups = async () => {
  loading.value = true
  try {
    const result = await get<{ list: Group[]; total: number }>('/admin/groups', query)
    groups.value = result.list
    total.value = result.total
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

onMounted(() => {
  fetchGroups()
})
</script>

<style scoped>
.group-cell {
  display: flex;
  align-items: center;
}

.group-info {
  margin-left: 12px;
}

.group-name {
  font-weight: 500;
  color: #303133;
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
</style>
