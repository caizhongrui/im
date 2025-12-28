<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">文件管理</h1>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value text-blue">{{ stats.totalFiles }}</div>
          <div class="stat-label">文件总数</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value text-green">{{ formatSize(stats.totalSize) }}</div>
          <div class="stat-label">总存储</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value text-orange">{{ stats.todayUploads }}</div>
          <div class="stat-label">今日上传</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value text-purple">{{ stats.byType?.image || 0 }}</div>
          <div class="stat-label">图片数量</div>
        </div>
      </el-col>
    </el-row>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-input
            v-model="query.originalName"
            placeholder="文件名"
            style="width: 200px"
            clearable
            @keyup.enter="handleSearch"
          />

          <el-select v-model="query.type" placeholder="文件类型" clearable style="width: 120px" @change="handleSearch">
            <el-option label="图片" value="image/" />
            <el-option label="视频" value="video/" />
            <el-option label="音频" value="audio/" />
            <el-option label="文档" value="application/pdf" />
          </el-select>

          <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="handleSearch">
            <el-option label="已上传" value="UPLOADED" />
            <el-option label="上传中" value="UPLOADING" />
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
        :data="files"
        v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
        :row-style="{ cursor: 'pointer' }"
        @row-click="viewDetail"
      >
        <el-table-column label="预览" width="80" align="center">
          <template #default="{ row }">
            <div class="preview-cell" @click.stop>
              <el-image
                v-if="row.previewUrl"
                :src="row.previewUrl"
                :preview-src-list="[row.previewUrl]"
                class="file-preview"
                fit="cover"
              />
              <div v-else class="file-icon-wrapper">
                <el-icon :size="24" class="file-icon"><Document /></el-icon>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="文件信息" min-width="220">
          <template #default="{ row }">
            <div class="file-info">
              <div class="file-name">{{ row.originalName }}</div>
              <div class="file-meta">
                <span class="file-type">{{ getFileType(row.type) }}</span>
                <span class="file-size">{{ formatSize(row.size) }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="上传者" width="120">
          <template #default="{ row }">
            <span class="uploader-name">{{ row.uploaderName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small" effect="light" round>
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上传时间" width="160">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.createdAt }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons" @click.stop>
              <el-button type="primary" size="small" plain @click="viewDetail(row)">详情</el-button>
              <el-popconfirm title="确定删除此文件?" @confirm="handleDelete(row)">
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
          @size-change="fetchFiles"
          @current-change="fetchFiles"
        />
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="文件详情" width="600px">
      <el-descriptions :column="2" border v-if="currentFile">
        <el-descriptions-item label="ID">{{ currentFile.id }}</el-descriptions-item>
        <el-descriptions-item label="原始文件名">{{ currentFile.originalName }}</el-descriptions-item>
        <el-descriptions-item label="存储文件名">{{ currentFile.name }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ currentFile.type }}</el-descriptions-item>
        <el-descriptions-item label="大小">{{ formatSize(currentFile.size) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentFile.status)">
            {{ getStatusText(currentFile.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="存储桶">{{ currentFile.bucket }}</el-descriptions-item>
        <el-descriptions-item label="路径">{{ currentFile.path }}</el-descriptions-item>
        <el-descriptions-item label="上传者">{{ currentFile.uploaderName }}</el-descriptions-item>
        <el-descriptions-item label="上传时间">{{ currentFile.createdAt }}</el-descriptions-item>
        <el-descriptions-item v-if="currentFile.previewUrl" label="预览" :span="2">
          <el-image :src="currentFile.previewUrl" style="max-width: 100%" />
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Document } from '@element-plus/icons-vue'
import { get, del } from '@im/shared/api'

interface FileItem {
  id: number
  name: string
  originalName: string
  size: number
  type: string
  path: string
  bucket: string
  uploaderId: number
  uploaderName: string
  status: string
  createdAt: string
  previewUrl: string
}

interface Stats {
  totalFiles: number
  totalSize: number
  todayUploads: number
  byType: Record<string, number>
}

const loading = ref(false)
const files = ref<FileItem[]>([])
const total = ref(0)

const stats = reactive<Stats>({
  totalFiles: 0,
  totalSize: 0,
  todayUploads: 0,
  byType: {},
})

const query = reactive({
  originalName: '',
  type: '',
  status: '',
  page: 1,
  size: 20,
})

const detailVisible = ref(false)
const currentFile = ref<FileItem | null>(null)

const fetchFiles = async () => {
  loading.value = true
  try {
    const result = await get<{ list: FileItem[]; total: number }>('/admin/files', query)
    files.value = result.list
    total.value = result.total
  } catch (error) {
    console.error('Failed to fetch files:', error)
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const result = await get<Stats>('/admin/files/stats')
    Object.assign(stats, result)
  } catch (error) {
    console.error('Failed to fetch stats:', error)
  }
}

const handleSearch = () => {
  query.page = 1
  fetchFiles()
}

const viewDetail = (file: FileItem) => {
  currentFile.value = file
  detailVisible.value = true
}

const handleDelete = async (file: FileItem) => {
  try {
    await del(`/admin/files/${file.id}`)
    ElMessage.success('已删除')
    fetchFiles()
    fetchStats()
  } catch (error) {
    console.error('Failed to delete file:', error)
  }
}

const formatSize = (bytes: number) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const getFileType = (mimeType: string) => {
  if (mimeType.startsWith('image/')) return '图片'
  if (mimeType.startsWith('video/')) return '视频'
  if (mimeType.startsWith('audio/')) return '音频'
  if (mimeType.includes('pdf')) return 'PDF'
  if (mimeType.includes('document') || mimeType.includes('word')) return '文档'
  return '其他'
}

const getStatusType = (status: string) => {
  const types: Record<string, string> = {
    UPLOADED: 'success',
    UPLOADING: 'warning',
    FAILED: 'danger',
  }
  return types[status] || 'info'
}

const getStatusText = (status: string) => {
  const texts: Record<string, string> = {
    UPLOADED: '已上传',
    UPLOADING: '上传中',
    FAILED: '失败',
  }
  return texts[status] || status
}

onMounted(() => {
  fetchFiles()
  fetchStats()
})
</script>

<style scoped>
.stat-row {
  margin-bottom: 20px;
}

.text-blue { color: #409EFF; }
.text-green { color: #67C23A; }
.text-orange { color: #E6A23C; }
.text-purple { color: #9b59b6; }

.preview-cell {
  display: flex;
  justify-content: center;
}

.file-preview {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.file-icon-wrapper {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.file-icon {
  color: #909399;
}

.file-info {
  min-width: 0;
}

.file-name {
  font-weight: 500;
  color: #1f2937;
  font-size: 14px;
  margin-bottom: 4px;
  word-break: break-all;
}

.file-meta {
  display: flex;
  gap: 12px;
}

.file-type {
  font-size: 12px;
  color: #6b7280;
}

.file-size {
  font-size: 12px;
  color: #9ca3af;
}

.uploader-name {
  font-weight: 500;
  color: #374151;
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
