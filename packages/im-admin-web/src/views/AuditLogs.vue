<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">操作日志</h1>
    </div>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-input
            v-model="query.operatorName"
            placeholder="操作者"
            style="width: 150px"
            clearable
            @keyup.enter="handleSearch"
          />

          <el-select v-model="query.action" placeholder="操作类型" clearable style="width: 120px" @change="handleSearch">
            <el-option label="创建" value="CREATE" />
            <el-option label="更新" value="UPDATE" />
            <el-option label="删除" value="DELETE" />
            <el-option label="禁用" value="DISABLE" />
            <el-option label="启用" value="ENABLE" />
            <el-option label="登录" value="LOGIN" />
          </el-select>

          <el-select v-model="query.module" placeholder="模块" clearable style="width: 120px" @change="handleSearch">
            <el-option label="用户" value="USER" />
            <el-option label="群组" value="GROUP" />
            <el-option label="消息" value="MESSAGE" />
            <el-option label="接入方" value="CLIENT" />
            <el-option label="Webhook" value="WEBHOOK" />
            <el-option label="配置" value="CONFIG" />
            <el-option label="敏感词" value="SENSITIVE_WORD" />
            <el-option label="管理员" value="ADMIN" />
            <el-option label="文件" value="FILE" />
          </el-select>

          <el-select v-model="query.result" placeholder="结果" clearable style="width: 120px" @change="handleSearch">
            <el-option label="成功" value="SUCCESS" />
            <el-option label="失败" value="FAILED" />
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
        :row-style="{ cursor: 'pointer' }"
        @row-click="viewDetail"
      >
        <el-table-column label="时间" width="160">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.createdAt }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作者" width="120">
          <template #default="{ row }">
            <span class="operator-name">{{ row.operatorName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getActionType(row.action)" size="small" effect="light" round>
              {{ formatAction(row.action) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="模块" width="90" align="center">
          <template #default="{ row }">
            <span class="module-name">{{ formatModule(row.module) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="详情" min-width="200">
          <template #default="{ row }">
            <span class="detail-text">{{ row.detail }}</span>
          </template>
        </el-table-column>
        <el-table-column label="结果" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.result === 'SUCCESS' ? 'success' : 'danger'" size="small" effect="light" round>
              {{ row.result === 'SUCCESS' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="IP" width="130">
          <template #default="{ row }">
            <span class="ip-address">{{ row.ipAddress }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right" align="center">
          <template #default="{ row }">
            <div @click.stop>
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
          @size-change="fetchLogs"
          @current-change="fetchLogs"
        />
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="操作日志详情" width="600px">
      <el-descriptions :column="2" border v-if="currentLog">
        <el-descriptions-item label="ID">{{ currentLog.id }}</el-descriptions-item>
        <el-descriptions-item label="操作者">{{ currentLog.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ formatAction(currentLog.action) }}</el-descriptions-item>
        <el-descriptions-item label="模块">{{ formatModule(currentLog.module) }}</el-descriptions-item>
        <el-descriptions-item label="目标类型">{{ currentLog.targetType }}</el-descriptions-item>
        <el-descriptions-item label="目标ID">{{ currentLog.targetId }}</el-descriptions-item>
        <el-descriptions-item label="结果" :span="2">
          <el-tag :type="currentLog.result === 'SUCCESS' ? 'success' : 'danger'">
            {{ currentLog.result === 'SUCCESS' ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="详情" :span="2">{{ currentLog.detail }}</el-descriptions-item>
        <el-descriptions-item v-if="currentLog.errorMessage" label="错误信息" :span="2">
          <span class="error-message">{{ currentLog.errorMessage }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="IP 地址">{{ currentLog.ipAddress }}</el-descriptions-item>
        <el-descriptions-item label="时间">{{ currentLog.createdAt }}</el-descriptions-item>
        <el-descriptions-item v-if="currentLog.requestParams" label="请求参数" :span="2">
          <pre class="params-json">{{ formatJson(currentLog.requestParams) }}</pre>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { get } from '@im/shared/api'

interface AuditLog {
  id: number
  operatorId: number
  operatorName: string
  action: string
  module: string
  targetType: string
  targetId: number
  detail: string
  requestParams: string
  result: string
  errorMessage: string
  ipAddress: string
  userAgent: string
  createdAt: string
}

const loading = ref(false)
const logs = ref<AuditLog[]>([])
const total = ref(0)

const query = reactive({
  operatorName: '',
  action: '',
  module: '',
  result: '',
  page: 1,
  size: 20,
})

const detailVisible = ref(false)
const currentLog = ref<AuditLog | null>(null)

const fetchLogs = async () => {
  loading.value = true
  try {
    const result = await get<{ list: AuditLog[]; total: number }>('/admin/audit-logs', query)
    logs.value = result.list
    total.value = result.total
  } catch (error) {
    console.error('Failed to fetch audit logs:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  fetchLogs()
}

const viewDetail = (log: AuditLog) => {
  currentLog.value = log
  detailVisible.value = true
}

const formatAction = (action: string) => {
  const names: Record<string, string> = {
    CREATE: '创建',
    UPDATE: '更新',
    DELETE: '删除',
    DISABLE: '禁用',
    ENABLE: '启用',
    LOGIN: '登录',
    LOGOUT: '登出',
    EXPORT: '导出',
    IMPORT: '导入',
  }
  return names[action] || action
}

const formatModule = (module: string) => {
  const names: Record<string, string> = {
    USER: '用户',
    GROUP: '群组',
    MESSAGE: '消息',
    CLIENT: '接入方',
    WEBHOOK: 'Webhook',
    CONFIG: '配置',
    SENSITIVE_WORD: '敏感词',
    ADMIN: '管理员',
    FILE: '文件',
    AUTH: '认证',
  }
  return names[module] || module
}

const getActionType = (action: string) => {
  const types: Record<string, string> = {
    CREATE: 'success',
    UPDATE: 'primary',
    DELETE: 'danger',
    DISABLE: 'warning',
    ENABLE: 'success',
    LOGIN: 'info',
  }
  return types[action] || 'info'
}

const formatJson = (json: string) => {
  try {
    return JSON.stringify(JSON.parse(json), null, 2)
  } catch {
    return json
  }
}

onMounted(() => {
  fetchLogs()
})
</script>

<style scoped>
.text-secondary {
  color: #6b7280;
  font-size: 13px;
}

.operator-name {
  font-weight: 500;
  color: #1f2937;
}

.module-name {
  font-size: 13px;
  color: #4b5563;
}

.detail-text {
  font-size: 13px;
  color: #4b5563;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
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

.error-message {
  color: #F56C6C;
}

.params-json {
  margin: 0;
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
  max-height: 200px;
  overflow: auto;
}

/* 表格行悬浮效果 */
:deep(.el-table__row:hover) {
  background-color: #f8fafc !important;
}
</style>
