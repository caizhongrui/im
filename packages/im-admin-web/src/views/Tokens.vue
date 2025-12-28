<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">授权管理</h1>
      <div class="page-actions">
        <el-button type="danger" :loading="cleanupLoading" @click="handleCleanup">
          清理过期 Token
        </el-button>
      </div>
    </div>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-select v-model="query.clientId" placeholder="接入方" clearable style="width: 150px" @change="handleSearch">
            <el-option v-for="client in clients" :key="client.clientId" :label="client.name" :value="client.clientId" />
          </el-select>

          <el-input
            v-model="query.userId"
            placeholder="用户 ID"
            style="width: 150px"
            clearable
            @keyup.enter="handleSearch"
          />

          <el-switch v-model="query.validOnly" active-text="仅有效" @change="handleSearch" />

          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table
        :data="tokens"
        v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
      >
        <el-table-column label="Token" width="200">
          <template #default="{ row }">
            <span class="token-value">{{ row.accessToken }}</span>
          </template>
        </el-table-column>
        <el-table-column label="接入方" width="140">
          <template #default="{ row }">
            <span class="client-name">{{ row.clientName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="用户" width="120">
          <template #default="{ row }">
            <span class="username">{{ row.username }}</span>
          </template>
        </el-table-column>
        <el-table-column label="权限范围" min-width="150">
          <template #default="{ row }">
            <span class="scope-text">{{ row.scope }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.revoked" type="info" size="small" effect="light" round>已撤销</el-tag>
            <el-tag v-else-if="row.expired" type="warning" size="small" effect="light" round>已过期</el-tag>
            <el-tag v-else type="success" size="small" effect="light" round>有效</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="过期时间" width="160">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.expiresAt }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.createdAt }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right" align="center">
          <template #default="{ row }">
            <el-popconfirm
              v-if="!row.revoked"
              title="确定撤销此 Token?"
              @confirm="handleRevoke(row)"
            >
              <template #reference>
                <el-button type="danger" size="small" plain>撤销</el-button>
              </template>
            </el-popconfirm>
            <span v-else class="text-secondary">-</span>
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
          @size-change="fetchTokens"
          @current-change="fetchTokens"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { get, del, post } from '@im/shared/api'

interface Token {
  id: number
  accessToken: string
  clientId: string
  clientName: string
  userId: number
  username: string
  scope: string
  expiresAt: string
  createdAt: string
  revoked: boolean
  expired: boolean
}

interface Client {
  clientId: string
  name: string
}

const loading = ref(false)
const cleanupLoading = ref(false)
const tokens = ref<Token[]>([])
const total = ref(0)
const clients = ref<Client[]>([])

const query = reactive({
  clientId: '',
  userId: '' as number | string,
  validOnly: true,
  page: 1,
  size: 20,
})

const fetchTokens = async () => {
  loading.value = true
  try {
    const result = await get<{ list: Token[]; total: number }>('/admin/oauth/tokens', query)
    tokens.value = result.list
    total.value = result.total
  } catch (error) {
    console.error('Failed to fetch tokens:', error)
  } finally {
    loading.value = false
  }
}

const fetchClients = async () => {
  try {
    const result = await get<{ list: Client[] }>('/admin/clients', { size: 100 })
    clients.value = result.list
  } catch (error) {
    console.error('Failed to fetch clients:', error)
  }
}

const handleSearch = () => {
  query.page = 1
  fetchTokens()
}

const handleRevoke = async (token: Token) => {
  try {
    await del(`/admin/oauth/tokens/${token.id}`)
    ElMessage.success('已撤销')
    fetchTokens()
  } catch (error) {
    console.error('Failed to revoke token:', error)
  }
}

const handleCleanup = async () => {
  cleanupLoading.value = true
  try {
    const result = await post<number>('/admin/oauth/tokens/cleanup')
    ElMessage.success(`已清理 ${result} 个过期 Token`)
    fetchTokens()
  } catch (error) {
    console.error('Failed to cleanup tokens:', error)
  } finally {
    cleanupLoading.value = false
  }
}

onMounted(() => {
  fetchTokens()
  fetchClients()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.token-value {
  font-family: 'SF Mono', Monaco, monospace;
  font-size: 12px;
  color: #6b7280;
  word-break: break-all;
}

.client-name {
  font-weight: 500;
  color: #1f2937;
}

.username {
  font-weight: 500;
  color: #374151;
}

.scope-text {
  font-size: 13px;
  color: #4b5563;
}

.text-secondary {
  color: #6b7280;
  font-size: 13px;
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
