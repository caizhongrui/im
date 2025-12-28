<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">接入方管理</h1>
    </div>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-input
            v-model="query.keyword"
            placeholder="搜索应用名称/Client ID"
            style="width: 250px"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="handleSearch">
            <el-option label="待审核" :value="0" />
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="2" />
          </el-select>

          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table
        :data="clients"
        v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
        :row-style="{ cursor: 'pointer' }"
        @row-click="viewDetail"
      >
        <el-table-column label="应用信息" min-width="280">
          <template #default="{ row }">
            <div class="app-cell">
              <el-avatar :size="44" :src="row.logo" shape="square" class="app-avatar">
                {{ row.name?.[0] }}
              </el-avatar>
              <div class="app-info">
                <div class="app-name">{{ row.name }}</div>
                <div class="app-meta">
                  <span class="app-id">{{ row.clientId }}</span>
                  <span class="app-owner">{{ row.ownerName }}</span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small" effect="light" round>
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="API调用" width="100" align="center">
          <template #default="{ row }">
            <span class="api-count">{{ row.apiCallCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.createdAt }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons" @click.stop>
              <template v-if="row.status === 0">
                <el-button type="success" size="small" plain @click="handleApprove(row)">通过</el-button>
                <el-button type="danger" size="small" plain @click="handleReject(row)">拒绝</el-button>
              </template>
              <template v-else-if="row.status === 1">
                <el-button type="warning" size="small" plain @click="handleDisable(row)">禁用</el-button>
              </template>
              <template v-else-if="row.status === 2">
                <el-button type="success" size="small" plain @click="handleEnable(row)">启用</el-button>
              </template>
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
                    <el-dropdown-item divided @click="confirmResetSecret(row)">
                      <el-icon><Key /></el-icon>
                      重置密钥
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
          @size-change="fetchClients"
          @current-change="fetchClients"
        />
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="接入方详情" width="700px">
      <el-descriptions :column="2" border v-if="currentClient">
        <el-descriptions-item label="ID">{{ currentClient.id }}</el-descriptions-item>
        <el-descriptions-item label="Client ID">{{ currentClient.clientId }}</el-descriptions-item>
        <el-descriptions-item label="应用名称">{{ currentClient.name }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentClient.status)">{{ currentClient.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="所有者">{{ currentClient.ownerName }}</el-descriptions-item>
        <el-descriptions-item label="主页URL">{{ currentClient.homepageUrl }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ currentClient.description }}</el-descriptions-item>
        <el-descriptions-item label="回调URL" :span="2">
          <div v-for="url in currentClient.callbackUrls" :key="url">{{ url }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="权限范围" :span="2">
          <el-tag v-for="scope in currentClient.scopes" :key="scope" class="mr-1">{{ scope }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="API调用总数">{{ currentClient.apiCallCount }}</el-descriptions-item>
        <el-descriptions-item label="今日调用">{{ currentClient.todayCallCount }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ currentClient.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, ArrowDown, View, Key } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { get, post } from '@im/shared/api'

interface Client {
  id: number
  clientId: string
  name: string
  description: string
  logo: string
  homepageUrl: string
  callbackUrls: string[]
  ownerId: number
  ownerName: string
  status: number
  statusText: string
  scopes: string[]
  apiCallCount: number
  todayCallCount: number
  createdAt: string
}

const loading = ref(false)
const clients = ref<Client[]>([])
const total = ref(0)

const query = reactive({
  keyword: '',
  status: '' as number | string,
  page: 1,
  size: 20,
})

const detailVisible = ref(false)
const currentClient = ref<Client | null>(null)

const fetchClients = async () => {
  loading.value = true
  try {
    const result = await get<{ list: Client[]; total: number }>('/admin/clients', query)
    clients.value = result.list
    total.value = result.total
  } catch (error) {
    console.error('Failed to fetch clients:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  fetchClients()
}

const viewDetail = (client: Client) => {
  currentClient.value = client
  detailVisible.value = true
}

const handleApprove = async (client: Client) => {
  try {
    await post(`/admin/clients/${client.id}/approve`)
    ElMessage.success('已通过审核')
    fetchClients()
  } catch (error) {
    console.error('Failed to approve client:', error)
  }
}

const handleReject = async (client: Client) => {
  try {
    await post(`/admin/clients/${client.id}/reject`, { reason: '不符合接入标准' })
    ElMessage.success('已拒绝')
    fetchClients()
  } catch (error) {
    console.error('Failed to reject client:', error)
  }
}

const handleDisable = async (client: Client) => {
  try {
    await post(`/admin/clients/${client.id}/disable`, { reason: '管理员禁用' })
    ElMessage.success('已禁用')
    fetchClients()
  } catch (error) {
    console.error('Failed to disable client:', error)
  }
}

const handleEnable = async (client: Client) => {
  try {
    await post(`/admin/clients/${client.id}/enable`)
    ElMessage.success('已启用')
    fetchClients()
  } catch (error) {
    console.error('Failed to enable client:', error)
  }
}

const confirmResetSecret = (client: Client) => {
  ElMessageBox.confirm(
    `确定要重置应用 "${client.name}" 的密钥吗？`,
    '重置密钥',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => handleResetSecret(client)).catch(() => {})
}

const handleResetSecret = async (client: Client) => {
  try {
    const result = await post<{ clientSecret: string }>(`/admin/clients/${client.id}/reset-secret`)
    ElMessageBox.alert(
      `新密钥: <strong style="color: #409EFF; font-size: 14px;">${result.clientSecret}</strong><br/><small style="color: #909399;">请妥善保管，此密钥只显示一次</small>`,
      '密钥重置成功',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '我已记录',
      }
    )
  } catch (error) {
    console.error('Failed to reset secret:', error)
  }
}

const getStatusType = (status: number) => {
  const types: Record<number, string> = {
    0: 'warning',
    1: 'success',
    2: 'danger',
  }
  return types[status] || ''
}

onMounted(() => {
  fetchClients()
})
</script>

<style scoped>
.app-cell {
  display: flex;
  align-items: center;
}

.app-avatar {
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.app-info {
  margin-left: 12px;
  min-width: 0;
}

.app-name {
  font-weight: 600;
  color: #1f2937;
  font-size: 14px;
  margin-bottom: 4px;
}

.app-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.app-id {
  font-size: 12px;
  color: #6b7280;
  font-family: monospace;
}

.app-owner {
  font-size: 12px;
  color: #9ca3af;
}

.app-owner::before {
  content: '·';
  margin-right: 12px;
  color: #d1d5db;
}

.api-count {
  font-weight: 500;
  color: #409EFF;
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

.mr-1 {
  margin-right: 4px;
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
