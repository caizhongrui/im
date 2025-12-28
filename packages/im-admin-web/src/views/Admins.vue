<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">管理员管理</h1>
      <div class="page-actions">
        <el-button type="primary" @click="openCreateDialog">
          <el-icon><Plus /></el-icon>
          新增管理员
        </el-button>
      </div>
    </div>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-input
            v-model="query.username"
            placeholder="用户名"
            style="width: 150px"
            clearable
            @keyup.enter="handleSearch"
          />

          <el-select v-model="query.role" placeholder="角色" clearable style="width: 120px" @change="handleSearch">
            <el-option label="超级管理员" value="SUPER_ADMIN" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>

          <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="handleSearch">
            <el-option label="正常" value="ACTIVE" />
            <el-option label="禁用" value="DISABLED" />
          </el-select>

          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table
        :data="admins"
        v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
      >
        <el-table-column label="管理员信息" min-width="280">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="44" :src="row.avatar" class="user-avatar">
                {{ row.nickname?.[0] || row.username?.[0] }}
              </el-avatar>
              <div class="user-info">
                <div class="user-name">{{ row.nickname || row.username }}</div>
                <div class="user-meta">
                  <span class="username">@{{ row.username }}</span>
                  <span v-if="row.email" class="user-email">{{ row.email }}</span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.role === 'SUPER_ADMIN' ? 'danger' : 'primary'" size="small" effect="light" round>
              {{ row.role === 'SUPER_ADMIN' ? '超级管理员' : '管理员' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'" size="small" effect="light" round>
              {{ row.status === 'ACTIVE' ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最后登录" width="160">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.lastLoginTime || '从未登录' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.createdAt }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" size="small" plain @click="openEditDialog(row)">编辑</el-button>
              <el-button
                v-if="row.status === 'ACTIVE' && row.role !== 'SUPER_ADMIN'"
                type="warning" size="small" plain
                @click="handleDisable(row)"
              >禁用</el-button>
              <el-button
                v-if="row.status === 'DISABLED'"
                type="success" size="small" plain
                @click="handleEnable(row)"
              >启用</el-button>
              <el-popconfirm
                v-if="row.role !== 'SUPER_ADMIN'"
                title="确定删除此管理员?"
                @confirm="handleDelete(row)"
              >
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
          :page-sizes="[20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchAdmins"
          @current-change="fetchAdmins"
        />
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editMode ? '编辑管理员' : '新增管理员'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username" v-if="!editMode">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" :prop="editMode ? '' : 'password'">
          <el-input v-model="form.password" type="password" :placeholder="editMode ? '留空则不修改' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" style="width: 100%">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="超级管理员" value="SUPER_ADMIN" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { get, post, put, del } from '@im/shared/api'

interface Admin {
  id: number
  username: string
  nickname: string
  avatar: string
  email: string
  phone: string
  role: string
  status: string
  lastLoginTime: string
  createdAt: string
}

const loading = ref(false)
const submitLoading = ref(false)
const admins = ref<Admin[]>([])
const total = ref(0)

const query = reactive({
  username: '',
  role: '',
  status: '',
  page: 1,
  size: 20,
})

const dialogVisible = ref(false)
const editMode = ref(false)
const currentAdmin = ref<Admin | null>(null)
const formRef = ref<FormInstance>()

const form = reactive({
  username: '',
  password: '',
  nickname: '',
  email: '',
  phone: '',
  role: 'ADMIN',
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度 3-50 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度 6-100 个字符', trigger: 'blur' },
  ],
}

const fetchAdmins = async () => {
  loading.value = true
  try {
    const result = await get<{ list: Admin[]; total: number }>('/admin/admins', query)
    admins.value = result.list
    total.value = result.total
  } catch (error) {
    console.error('Failed to fetch admins:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  fetchAdmins()
}

const openCreateDialog = () => {
  editMode.value = false
  currentAdmin.value = null
  Object.assign(form, {
    username: '',
    password: '',
    nickname: '',
    email: '',
    phone: '',
    role: 'ADMIN',
  })
  dialogVisible.value = true
}

const openEditDialog = (admin: Admin) => {
  editMode.value = true
  currentAdmin.value = admin
  Object.assign(form, {
    username: admin.username,
    password: '',
    nickname: admin.nickname,
    email: admin.email,
    phone: admin.phone,
    role: admin.role,
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitLoading.value = true
  try {
    if (editMode.value && currentAdmin.value) {
      await put(`/admin/admins/${currentAdmin.value.id}`, form)
      ElMessage.success('更新成功')
    } else {
      await post('/admin/admins', form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchAdmins()
  } catch (error) {
    console.error('Failed to save admin:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleDisable = async (admin: Admin) => {
  try {
    await post(`/admin/admins/${admin.id}/disable`)
    ElMessage.success('已禁用')
    fetchAdmins()
  } catch (error) {
    console.error('Failed to disable admin:', error)
  }
}

const handleEnable = async (admin: Admin) => {
  try {
    await post(`/admin/admins/${admin.id}/enable`)
    ElMessage.success('已启用')
    fetchAdmins()
  } catch (error) {
    console.error('Failed to enable admin:', error)
  }
}

const handleDelete = async (admin: Admin) => {
  try {
    await del(`/admin/admins/${admin.id}`)
    ElMessage.success('已删除')
    fetchAdmins()
  } catch (error) {
    console.error('Failed to delete admin:', error)
  }
}

onMounted(() => {
  fetchAdmins()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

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
  margin-bottom: 4px;
}

.user-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.username {
  font-size: 12px;
  color: #6b7280;
}

.user-email {
  font-size: 12px;
  color: #9ca3af;
}

.user-email::before {
  content: '·';
  margin-right: 12px;
  color: #d1d5db;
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
