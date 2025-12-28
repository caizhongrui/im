<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">API 调用日志</h1>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value text-blue">{{ stats.todayCalls }}</div>
          <div class="stat-label">今日调用</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value text-green">{{ stats.monthCalls }}</div>
          <div class="stat-label">本月调用</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value text-orange">{{ stats.avgResponseTime }}ms</div>
          <div class="stat-label">平均响应时间</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value text-red">{{ stats.errorRate }}%</div>
          <div class="stat-label">错误率</div>
        </div>
      </el-col>
    </el-row>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-input
            v-model="query.apiPath"
            placeholder="API 路径"
            style="width: 200px"
            clearable
            @keyup.enter="handleSearch"
          />

          <el-select v-model="query.clientId" placeholder="接入方" clearable style="width: 150px" @change="handleSearch">
            <el-option v-for="client in clients" :key="client.clientId" :label="client.name" :value="client.clientId" />
          </el-select>

          <el-select v-model="query.method" placeholder="请求方法" clearable style="width: 120px" @change="handleSearch">
            <el-option label="GET" value="GET" />
            <el-option label="POST" value="POST" />
            <el-option label="PUT" value="PUT" />
            <el-option label="DELETE" value="DELETE" />
          </el-select>

          <el-select v-model="query.responseCode" placeholder="状态码" clearable style="width: 120px" @change="handleSearch">
            <el-option label="200 成功" :value="200" />
            <el-option label="400 错误" :value="400" />
            <el-option label="401 未授权" :value="401" />
            <el-option label="403 禁止" :value="403" />
            <el-option label="500 服务器错误" :value="500" />
          </el-select>

          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table
        :data="logs"
        v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
      >
        <el-table-column label="时间" width="160">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.createdAt }}</span>
          </template>
        </el-table-column>
        <el-table-column label="接入方" width="140">
          <template #default="{ row }">
            <span class="client-name">{{ row.clientId }}</span>
          </template>
        </el-table-column>
        <el-table-column label="API" min-width="280">
          <template #default="{ row }">
            <div class="api-cell">
              <el-tag :type="getMethodType(row.method)" size="small" effect="dark" class="method-tag">
                {{ row.method }}
              </el-tag>
              <span class="api-path">{{ row.apiPath }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.responseCode)" size="small" effect="light" round>
              {{ row.responseCode }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="耗时" width="100" align="center">
          <template #default="{ row }">
            <span :class="['response-time', { 'slow-request': row.responseTime > 1000 }]">
              {{ row.responseTime }}ms
            </span>
          </template>
        </el-table-column>
        <el-table-column label="IP" width="140">
          <template #default="{ row }">
            <span class="ip-address">{{ row.ipAddress }}</span>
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
          @size-change="fetchLogs"
          @current-change="fetchLogs"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { get } from '@im/shared/api'

interface ApiLog {
  id: number
  clientId: string
  userId: number
  apiPath: string
  method: string
  responseCode: number
  responseTime: number
  ipAddress: string
  createdAt: string
}

interface Stats {
  todayCalls: number
  monthCalls: number
  avgResponseTime: number
  errorRate: number
}

interface Client {
  clientId: string
  name: string
}

const loading = ref(false)
const logs = ref<ApiLog[]>([])
const total = ref(0)
const clients = ref<Client[]>([])

const stats = reactive<Stats>({
  todayCalls: 0,
  monthCalls: 0,
  avgResponseTime: 0,
  errorRate: 0,
})

const query = reactive({
  apiPath: '',
  clientId: '',
  method: '',
  responseCode: '' as number | string,
  page: 1,
  size: 20,
})

const fetchLogs = async () => {
  loading.value = true
  try {
    const result = await get<{ list: ApiLog[]; total: number }>('/admin/api/logs', query)
    logs.value = result.list
    total.value = result.total
  } catch (error) {
    console.error('Failed to fetch API logs:', error)
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const result = await get<Stats>('/admin/api/stats')
    Object.assign(stats, result)
  } catch (error) {
    console.error('Failed to fetch stats:', error)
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
  fetchLogs()
}

const getMethodType = (method: string) => {
  const types: Record<string, string> = {
    GET: 'success',
    POST: 'primary',
    PUT: 'warning',
    DELETE: 'danger',
  }
  return types[method] || 'info'
}

const getStatusType = (code: number) => {
  if (code >= 200 && code < 300) return 'success'
  if (code >= 400 && code < 500) return 'warning'
  if (code >= 500) return 'danger'
  return 'info'
}

onMounted(() => {
  fetchLogs()
  fetchStats()
  fetchClients()
})
</script>

<style scoped>
.stat-row {
  margin-bottom: 20px;
}

.text-blue { color: #409EFF; }
.text-green { color: #67C23A; }
.text-orange { color: #E6A23C; }
.text-red { color: #F56C6C; }

.text-secondary {
  color: #6b7280;
  font-size: 13px;
}

.client-name {
  font-weight: 500;
  color: #1f2937;
}

.api-cell {
  display: flex;
  align-items: center;
}

.method-tag {
  margin-right: 10px;
  min-width: 60px;
  text-align: center;
}

.api-path {
  font-family: 'SF Mono', Monaco, monospace;
  font-size: 13px;
  color: #4b5563;
}

.response-time {
  font-weight: 500;
  color: #10b981;
}

.slow-request {
  color: #F56C6C !important;
  font-weight: 600;
}

.ip-address {
  font-family: 'SF Mono', Monaco, monospace;
  font-size: 12px;
  color: #6b7280;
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
