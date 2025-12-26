<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">用户管理</h1>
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
      <el-table :data="users" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="用户" min-width="200">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="40" :src="row.avatar">
                {{ row.nickname?.[0] }}
              </el-avatar>
              <div class="user-info">
                <div class="user-name">{{ row.nickname }}</div>
                <div class="user-username">@{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录" width="180" />
        <el-table-column prop="createdAt" label="注册时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 'ACTIVE'"
              type="warning"
              link
              @click="handleDisable(row)"
            >
              禁用
            </el-button>
            <el-button
              v-else
              type="success"
              link
              @click="handleEnable(row)"
            >
              启用
            </el-button>
            <el-popconfirm title="确定重置密码?" @confirm="handleResetPassword(row)">
              <template #reference>
                <el-button type="danger" link>重置密码</el-button>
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { get, post } from '@im/shared/api'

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

const fetchUsers = async () => {
  loading.value = true
  try {
    const result = await get<{ list: User[]; total: number }>('/admin/users', query)
    users.value = result.list
    total.value = result.total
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

const handleResetPassword = async (user: User) => {
  try {
    const result = await post<{ newPassword: string }>(`/admin/users/${user.id}/reset-password`)
    ElMessage.success(`密码已重置为: ${result.newPassword}`)
  } catch (error) {
    console.error('Failed to reset password:', error)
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

.user-info {
  margin-left: 12px;
}

.user-name {
  font-weight: 500;
  color: #303133;
}

.user-username {
  font-size: 12px;
  color: #909399;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
