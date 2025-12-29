<template>
  <div class="pagination">
    <span class="pagination-total">共 {{ total }} 条</span>
    <el-button-group>
      <el-button :disabled="currentPage <= 1" @click="handlePageChange(currentPage - 1)">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <el-button disabled class="page-indicator">{{ currentPage }} / {{ totalPages }}</el-button>
      <el-button :disabled="currentPage >= totalPages" @click="handlePageChange(currentPage + 1)">
        <el-icon><ArrowRight /></el-icon>
      </el-button>
    </el-button-group>
    <el-select v-model="internalPageSize" class="pagination-size" @change="handleSizeChange">
      <el-option v-for="size in pageSizes" :key="size" :value="size" :label="`${size}条/页`" />
    </el-select>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'

const props = withDefaults(defineProps<{
  total: number
  currentPage: number
  pageSize: number
  pageSizes?: number[]
}>(), {
  pageSizes: () => [10, 20, 50, 100]
})

const emit = defineEmits<{
  'update:currentPage': [page: number]
  'update:pageSize': [size: number]
  'change': []
}>()

const internalPageSize = ref(props.pageSize)

watch(() => props.pageSize, (val) => {
  internalPageSize.value = val
})

const totalPages = computed(() => Math.max(1, Math.ceil(props.total / props.pageSize)))

const handlePageChange = (page: number) => {
  emit('update:currentPage', page)
  emit('change')
}

const handleSizeChange = (size: number) => {
  emit('update:pageSize', size)
  emit('update:currentPage', 1)
  emit('change')
}
</script>

<style scoped>
.pagination {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.pagination-total {
  margin-right: 16px;
  color: #606266;
  font-size: 13px;
}

.page-indicator {
  min-width: 80px;
  font-variant-numeric: tabular-nums;
}

.pagination-size {
  width: 110px;
  margin-left: 16px;
}
</style>
