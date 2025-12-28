<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">Webhook 管理</h1>
    </div>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-input
            v-model="query.url"
            placeholder="Webhook URL"
            style="width: 250px"
            clearable
            @keyup.enter="handleSearch"
          />

          <el-select v-model="query.clientId" placeholder="接入方" clearable style="width: 150px" @change="handleSearch">
            <el-option v-for="client in clients" :key="client.clientId" :label="client.name" :value="client.clientId" />
          </el-select>

          <el-select v-model="query.enabled" placeholder="状态" clearable style="width: 120px" @change="handleSearch">
            <el-option label="启用" :value="true" />
            <el-option label="禁用" :value="false" />
          </el-select>

          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table
        :data="webhooks"
        v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
        :row-style="{ cursor: 'pointer' }"
        @row-click="viewDetail"
      >
        <el-table-column label="接入方" width="140">
          <template #default="{ row }">
            <span class="client-name">{{ row.clientId }}</span>
          </template>
        </el-table-column>
        <el-table-column label="URL" min-width="300">
          <template #default="{ row }">
            <span class="webhook-url">{{ row.url }}</span>
          </template>
        </el-table-column>
        <el-table-column label="事件类型" min-width="200">
          <template #default="{ row }">
            <div class="event-tags">
              <el-tag v-for="event in row.events" :key="event" size="small" effect="light" round class="event-tag">
                {{ formatEvent(event) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'" size="small" effect="light" round>
              {{ row.enabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.createdAt }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons" @click.stop>
              <el-button v-if="row.enabled" type="warning" size="small" plain @click="handleDisable(row)">禁用</el-button>
              <el-button v-else type="success" size="small" plain @click="handleEnable(row)">启用</el-button>
              <el-button type="primary" size="small" plain @click="viewDetail(row)">详情</el-button>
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
          @size-change="fetchWebhooks"
          @current-change="fetchWebhooks"
        />
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="Webhook 详情" width="600px">
      <el-descriptions :column="1" border v-if="currentWebhook">
        <el-descriptions-item label="ID">{{ currentWebhook.id }}</el-descriptions-item>
        <el-descriptions-item label="接入方">{{ currentWebhook.clientId }}</el-descriptions-item>
        <el-descriptions-item label="URL">{{ currentWebhook.url }}</el-descriptions-item>
        <el-descriptions-item label="事件类型">
          <el-tag v-for="event in currentWebhook.events" :key="event" size="small" class="event-tag">
            {{ formatEvent(event) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentWebhook.enabled ? 'success' : 'info'">
            {{ currentWebhook.enabled ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="重试次数">{{ currentWebhook.retryCount }}</el-descriptions-item>
        <el-descriptions-item label="超时时间">{{ currentWebhook.timeout }}秒</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentWebhook.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { get, post } from '@im/shared/api'

interface Webhook {
  id: number
  clientId: string
  url: string
  events: string[]
  enabled: boolean
  retryCount: number
  timeout: number
  createdAt: string
}

interface Client {
  clientId: string
  name: string
}

const loading = ref(false)
const webhooks = ref<Webhook[]>([])
const total = ref(0)
const clients = ref<Client[]>([])

const query = reactive({
  url: '',
  clientId: '',
  enabled: '' as boolean | string,
  page: 1,
  size: 20,
})

const detailVisible = ref(false)
const currentWebhook = ref<Webhook | null>(null)

const fetchWebhooks = async () => {
  loading.value = true
  try {
    const result = await get<{ list: Webhook[]; total: number }>('/admin/webhooks', query)
    webhooks.value = result.list
    total.value = result.total
  } catch (error) {
    console.error('Failed to fetch webhooks:', error)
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
  fetchWebhooks()
}

const viewDetail = (webhook: Webhook) => {
  currentWebhook.value = webhook
  detailVisible.value = true
}

const handleEnable = async (webhook: Webhook) => {
  try {
    await post(`/admin/webhooks/${webhook.id}/enable`)
    ElMessage.success('已启用')
    fetchWebhooks()
  } catch (error) {
    console.error('Failed to enable webhook:', error)
  }
}

const handleDisable = async (webhook: Webhook) => {
  try {
    await post(`/admin/webhooks/${webhook.id}/disable`)
    ElMessage.success('已禁用')
    fetchWebhooks()
  } catch (error) {
    console.error('Failed to disable webhook:', error)
  }
}

const formatEvent = (event: string) => {
  const names: Record<string, string> = {
    'message.created': '消息创建',
    'message.updated': '消息更新',
    'message.deleted': '消息删除',
    'group.created': '群组创建',
    'group.updated': '群组更新',
    'group.member.added': '成员加入',
    'group.member.removed': '成员移除',
    'user.status.changed': '用户状态变更',
  }
  return names[event] || event
}

onMounted(() => {
  fetchWebhooks()
  fetchClients()
})
</script>

<style scoped>
.client-name {
  font-weight: 500;
  color: #1f2937;
}

.webhook-url {
  font-family: 'SF Mono', Monaco, monospace;
  font-size: 13px;
  color: #4b5563;
  word-break: break-all;
}

.event-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.event-tag {
  margin: 0;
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
