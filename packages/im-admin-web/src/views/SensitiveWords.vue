<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">敏感词管理</h1>
    </div>

    <div class="card">
      <!-- 搜索工具栏 -->
      <div class="table-toolbar">
        <div class="table-toolbar-left">
          <el-input
            v-model="query.keyword"
            placeholder="搜索敏感词"
            style="width: 200px"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select v-model="query.category" placeholder="分类" clearable style="width: 120px" @change="handleSearch">
            <el-option label="政治" value="politics" />
            <el-option label="色情" value="porn" />
            <el-option label="广告" value="ads" />
            <el-option label="辱骂" value="abuse" />
            <el-option label="其他" value="other" />
          </el-select>

          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>

        <div class="table-toolbar-right">
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            添加敏感词
          </el-button>
          <el-button @click="showBatchDialog">
            <el-icon><Upload /></el-icon>
            批量导入
          </el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table
        :data="words"
        v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#374151', fontWeight: '600' }"
      >
        <el-table-column label="敏感词" min-width="200">
          <template #default="{ row }">
            <span class="word-text">{{ row.word }}</span>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getCategoryType(row.category)" size="small" effect="light" round>
              {{ getCategoryName(row.category) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="处理方式" width="100" align="center">
          <template #default="{ row }">
            <span class="handle-type">{{ getHandleTypeName(row.handleType) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="替换内容" width="120">
          <template #default="{ row }">
            <span class="replacement-text">{{ row.replacement || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.enabled" @change="toggleEnabled(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" size="small" plain @click="editWord(row)">编辑</el-button>
              <el-popconfirm title="确定删除该敏感词?" @confirm="handleDelete(row)">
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
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchWords"
          @current-change="fetchWords"
        />
      </div>
    </div>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑敏感词' : '添加敏感词'" width="500px">
      <el-form :model="wordForm" label-width="100px">
        <el-form-item label="敏感词" required>
          <el-input v-model="wordForm.word" placeholder="请输入敏感词" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="wordForm.category" style="width: 100%">
            <el-option label="政治" value="politics" />
            <el-option label="色情" value="porn" />
            <el-option label="广告" value="ads" />
            <el-option label="辱骂" value="abuse" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理方式">
          <el-select v-model="wordForm.handleType" style="width: 100%">
            <el-option label="替换" value="replace" />
            <el-option label="阻止" value="block" />
            <el-option label="警告" value="warn" />
          </el-select>
        </el-form-item>
        <el-form-item label="替换内容" v-if="wordForm.handleType === 'replace'">
          <el-input v-model="wordForm.replacement" placeholder="默认: ***" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="wordForm.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveWord">确定</el-button>
      </template>
    </el-dialog>

    <!-- 批量导入弹窗 -->
    <el-dialog v-model="batchDialogVisible" title="批量导入敏感词" width="600px">
      <el-form label-width="100px">
        <el-form-item label="敏感词列表">
          <el-input
            v-model="batchText"
            type="textarea"
            :rows="10"
            placeholder="每行一个敏感词"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="batchCategory" style="width: 200px">
            <el-option label="政治" value="politics" />
            <el-option label="色情" value="porn" />
            <el-option label="广告" value="ads" />
            <el-option label="辱骂" value="abuse" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="batchImport">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus, Upload } from '@element-plus/icons-vue'
import { get, post, put, del } from '@im/shared/api'

interface SensitiveWord {
  id: number
  word: string
  category: string
  handleType: string
  replacement: string
  enabled: boolean
}

const loading = ref(false)
const words = ref<SensitiveWord[]>([])
const total = ref(0)

const query = reactive({
  keyword: '',
  category: '',
  page: 1,
  size: 20,
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref<number | null>(null)

const wordForm = reactive({
  word: '',
  category: 'other',
  handleType: 'replace',
  replacement: '***',
  enabled: true,
})

const batchDialogVisible = ref(false)
const batchText = ref('')
const batchCategory = ref('other')

const fetchWords = async () => {
  loading.value = true
  try {
    const result = await get<{ list: SensitiveWord[]; total: number }>('/sensitive-words', query)
    words.value = result.list
    total.value = result.total
  } catch (error) {
    console.error('Failed to fetch words:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  fetchWords()
}

const showAddDialog = () => {
  isEdit.value = false
  editingId.value = null
  Object.assign(wordForm, {
    word: '',
    category: 'other',
    handleType: 'replace',
    replacement: '***',
    enabled: true,
  })
  dialogVisible.value = true
}

const editWord = (word: SensitiveWord) => {
  isEdit.value = true
  editingId.value = word.id
  Object.assign(wordForm, word)
  dialogVisible.value = true
}

const saveWord = async () => {
  if (!wordForm.word) {
    ElMessage.warning('请输入敏感词')
    return
  }

  try {
    if (isEdit.value && editingId.value) {
      await put(`/sensitive-words/${editingId.value}`, wordForm)
      ElMessage.success('已更新')
    } else {
      await post('/sensitive-words', wordForm)
      ElMessage.success('已添加')
    }
    dialogVisible.value = false
    fetchWords()
  } catch (error) {
    console.error('Failed to save word:', error)
  }
}

const handleDelete = async (word: SensitiveWord) => {
  try {
    await del(`/sensitive-words/${word.id}`)
    ElMessage.success('已删除')
    fetchWords()
  } catch (error) {
    console.error('Failed to delete word:', error)
  }
}

const toggleEnabled = async (word: SensitiveWord) => {
  try {
    if (word.enabled) {
      await post(`/sensitive-words/${word.id}/enable`)
    } else {
      await post(`/sensitive-words/${word.id}/disable`)
    }
  } catch (error) {
    console.error('Failed to toggle enabled:', error)
    word.enabled = !word.enabled
  }
}

const showBatchDialog = () => {
  batchText.value = ''
  batchCategory.value = 'other'
  batchDialogVisible.value = true
}

const batchImport = async () => {
  const lines = batchText.value.split('\n').filter(line => line.trim())
  if (lines.length === 0) {
    ElMessage.warning('请输入敏感词')
    return
  }

  try {
    const requests = lines.map(word => ({
      word: word.trim(),
      category: batchCategory.value,
      handleType: 'replace',
      replacement: '***',
      enabled: true,
    }))

    await post('/sensitive-words/batch', requests)
    ElMessage.success(`已导入 ${lines.length} 个敏感词`)
    batchDialogVisible.value = false
    fetchWords()
  } catch (error) {
    console.error('Failed to batch import:', error)
  }
}

const getCategoryName = (category: string) => {
  const names: Record<string, string> = {
    politics: '政治',
    porn: '色情',
    ads: '广告',
    abuse: '辱骂',
    other: '其他',
  }
  return names[category] || category
}

const getCategoryType = (category: string) => {
  const types: Record<string, string> = {
    politics: 'danger',
    porn: 'warning',
    ads: 'info',
    abuse: '',
    other: 'info',
  }
  return types[category] || ''
}

const getHandleTypeName = (type: string) => {
  const names: Record<string, string> = {
    replace: '替换',
    block: '阻止',
    warn: '警告',
  }
  return names[type] || type
}

onMounted(() => {
  fetchWords()
})
</script>

<style scoped>
.word-text {
  font-weight: 500;
  color: #1f2937;
}

.handle-type {
  font-size: 13px;
  color: #4b5563;
}

.replacement-text {
  font-size: 13px;
  color: #6b7280;
  font-family: 'SF Mono', Monaco, monospace;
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
