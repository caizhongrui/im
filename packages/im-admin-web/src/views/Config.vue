<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">系统配置</h1>
    </div>

    <el-tabs v-model="activeGroup" @tab-change="handleGroupChange">
      <el-tab-pane
        v-for="group in groups"
        :key="group"
        :label="getGroupLabel(group)"
        :name="group"
      />
    </el-tabs>

    <div class="card">
      <el-form label-width="160px" :model="configForm">
        <el-form-item
          v-for="config in groupConfigs"
          :key="config.configKey"
          :label="config.description || config.configKey"
        >
          <!-- 布尔类型 -->
          <el-switch
            v-if="config.valueType === 'boolean'"
            v-model="configForm[config.configKey]"
            active-value="true"
            inactive-value="false"
          />
          <!-- 数字类型 -->
          <el-input-number
            v-else-if="config.valueType === 'number'"
            v-model.number="configForm[config.configKey]"
            :min="0"
          />
          <!-- JSON 类型 -->
          <el-input
            v-else-if="config.valueType === 'json'"
            v-model="configForm[config.configKey]"
            type="textarea"
            :rows="4"
          />
          <!-- 字符串类型 -->
          <el-input
            v-else
            v-model="configForm[config.configKey]"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="saveConfigs">
            保存配置
          </el-button>
          <el-button @click="fetchConfigs">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 添加配置 -->
    <div class="card">
      <h3 class="card-title">添加新配置</h3>
      <el-form :model="newConfig" label-width="120px" inline>
        <el-form-item label="配置键">
          <el-input v-model="newConfig.key" placeholder="例如: site.title" />
        </el-form-item>
        <el-form-item label="配置值">
          <el-input v-model="newConfig.value" placeholder="配置值" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="newConfig.valueType" style="width: 120px">
            <el-option label="字符串" value="string" />
            <el-option label="数字" value="number" />
            <el-option label="布尔" value="boolean" />
            <el-option label="JSON" value="json" />
          </el-select>
        </el-form-item>
        <el-form-item label="分组">
          <el-input v-model="newConfig.group" placeholder="配置分组" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="newConfig.description" placeholder="配置描述" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addConfig">添加</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '@im/shared/api'

interface SystemConfig {
  id: number
  configKey: string
  configValue: string
  valueType: string
  configGroup: string
  description: string
  isSystem: boolean
}

const configs = ref<SystemConfig[]>([])
const groups = ref<string[]>([])
const activeGroup = ref('site')
const saving = ref(false)

const configForm = reactive<Record<string, any>>({})

const newConfig = reactive({
  key: '',
  value: '',
  valueType: 'string',
  group: '',
  description: '',
})

const groupConfigs = computed(() => {
  return configs.value.filter(c => c.configGroup === activeGroup.value)
})

const getGroupLabel = (group: string) => {
  const labels: Record<string, string> = {
    site: '站点设置',
    message: '消息设置',
    file: '文件设置',
    group: '群组设置',
    sensitive: '敏感词设置',
    notification: '通知设置',
    general: '通用设置',
  }
  return labels[group] || group
}

const fetchConfigs = async () => {
  try {
    configs.value = await get<SystemConfig[]>('/config')

    // 获取分组
    const groupSet = new Set(configs.value.map(c => c.configGroup))
    groups.value = Array.from(groupSet)

    // 初始化表单
    configs.value.forEach(c => {
      configForm[c.configKey] = c.configValue
    })
  } catch (error) {
    console.error('Failed to fetch configs:', error)
  }
}

const handleGroupChange = () => {
  // 切换分组时重新初始化表单值
  groupConfigs.value.forEach(c => {
    configForm[c.configKey] = c.configValue
  })
}

const saveConfigs = async () => {
  saving.value = true
  try {
    const requests = groupConfigs.value.map(c => ({
      key: c.configKey,
      value: String(configForm[c.configKey]),
      valueType: c.valueType,
      group: c.configGroup,
      description: c.description,
    }))

    await post('/config/batch', requests)
    ElMessage.success('配置已保存')
    fetchConfigs()
  } catch (error) {
    console.error('Failed to save configs:', error)
  } finally {
    saving.value = false
  }
}

const addConfig = async () => {
  if (!newConfig.key || !newConfig.value) {
    ElMessage.warning('请填写配置键和配置值')
    return
  }

  try {
    await post('/config', {
      key: newConfig.key,
      value: newConfig.value,
      valueType: newConfig.valueType,
      group: newConfig.group || 'general',
      description: newConfig.description,
    })
    ElMessage.success('配置已添加')

    // 重置表单
    newConfig.key = ''
    newConfig.value = ''
    newConfig.description = ''

    fetchConfigs()
  } catch (error) {
    console.error('Failed to add config:', error)
  }
}

onMounted(() => {
  fetchConfigs()
})
</script>

<style scoped>
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}
</style>
