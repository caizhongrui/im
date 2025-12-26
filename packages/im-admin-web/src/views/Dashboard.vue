<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon blue">
            <el-icon :size="28"><User /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalUsers }}</div>
            <div class="stat-label">用户总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon green">
            <el-icon :size="28"><UserFilled /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.onlineUsers }}</div>
            <div class="stat-label">在线用户</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon orange">
            <el-icon :size="28"><ChatDotRound /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalMessages }}</div>
            <div class="stat-label">消息总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon red">
            <el-icon :size="28"><Connection /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalGroups }}</div>
            <div class="stat-label">群组总数</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 今日统计 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-content">
            <div class="stat-value text-blue">{{ stats.todayNewUsers }}</div>
            <div class="stat-label">今日新增用户</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-content">
            <div class="stat-value text-green">{{ stats.activeUsers }}</div>
            <div class="stat-label">活跃用户(7天)</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-content">
            <div class="stat-value text-orange">{{ stats.todayMessages }}</div>
            <div class="stat-label">今日消息</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-content">
            <div class="stat-value text-red">{{ stats.todayNewGroups }}</div>
            <div class="stat-label">今日新建群组</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="card">
          <h3 class="card-title">消息趋势</h3>
          <div ref="messageChartRef" class="chart"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card">
          <h3 class="card-title">用户增长</h3>
          <div ref="userChartRef" class="chart"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 消息类型分布 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="card">
          <h3 class="card-title">消息类型分布</h3>
          <div ref="messageTypeChartRef" class="chart"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card">
          <h3 class="card-title">系统资源</h3>
          <div class="system-info">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="JVM 内存使用">
                {{ formatBytes(systemStats.heapUsed) }} / {{ formatBytes(systemStats.heapMax) }}
              </el-descriptions-item>
              <el-descriptions-item label="内存使用率">
                <el-progress :percentage="systemStats.heapUsage" :stroke-width="12" />
              </el-descriptions-item>
              <el-descriptions-item label="CPU 负载">
                {{ systemStats.systemLoadAverage?.toFixed(2) || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="处理器核心">
                {{ systemStats.availableProcessors }}
              </el-descriptions-item>
              <el-descriptions-item label="运行时间">
                {{ formatUptime(systemStats.uptimeMillis) }}
              </el-descriptions-item>
              <el-descriptions-item label="线程数">
                {{ systemStats.threadCount }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { User, UserFilled, ChatDotRound, Connection } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { get } from '@im/shared/api'

const messageChartRef = ref<HTMLElement>()
const userChartRef = ref<HTMLElement>()
const messageTypeChartRef = ref<HTMLElement>()

let messageChart: echarts.ECharts | null = null
let userChart: echarts.ECharts | null = null
let messageTypeChart: echarts.ECharts | null = null

const stats = reactive({
  totalUsers: 0,
  todayNewUsers: 0,
  onlineUsers: 0,
  activeUsers: 0,
  totalMessages: 0,
  todayMessages: 0,
  totalGroups: 0,
  todayNewGroups: 0,
  messagesByType: {} as Record<string, number>,
  messagesTrend: [] as { date: string; count: number }[],
  usersTrend: [] as { date: string; count: number }[],
})

const systemStats = reactive({
  heapUsed: 0,
  heapMax: 0,
  heapUsage: 0,
  systemLoadAverage: 0,
  availableProcessors: 0,
  uptimeMillis: 0,
  threadCount: 0,
})

const formatBytes = (bytes: number) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const formatUptime = (ms: number) => {
  const hours = Math.floor(ms / 1000 / 60 / 60)
  const days = Math.floor(hours / 24)
  if (days > 0) {
    return `${days} 天 ${hours % 24} 小时`
  }
  return `${hours} 小时`
}

const initCharts = () => {
  // 消息趋势图
  if (messageChartRef.value) {
    messageChart = echarts.init(messageChartRef.value)
    messageChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: stats.messagesTrend.map(t => t.date),
      },
      yAxis: { type: 'value' },
      series: [{
        data: stats.messagesTrend.map(t => t.count),
        type: 'line',
        smooth: true,
        areaStyle: { opacity: 0.3 },
        lineStyle: { color: '#409EFF' },
        itemStyle: { color: '#409EFF' },
      }],
    })
  }

  // 用户增长图
  if (userChartRef.value) {
    userChart = echarts.init(userChartRef.value)
    userChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: stats.usersTrend.map(t => t.date),
      },
      yAxis: { type: 'value' },
      series: [{
        data: stats.usersTrend.map(t => t.count),
        type: 'bar',
        itemStyle: { color: '#67C23A' },
      }],
    })
  }

  // 消息类型分布
  if (messageTypeChartRef.value) {
    messageTypeChart = echarts.init(messageTypeChartRef.value)
    const typeData = Object.entries(stats.messagesByType).map(([name, value]) => ({
      name: getTypeName(name),
      value,
    }))

    messageTypeChart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: typeData,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)',
          },
        },
      }],
    })
  }
}

const getTypeName = (type: string) => {
  const names: Record<string, string> = {
    text: '文本',
    image: '图片',
    file: '文件',
    code: '代码',
    system: '系统',
  }
  return names[type] || type
}

const fetchStats = async () => {
  try {
    const data = await get<any>('/admin/stats/dashboard')
    Object.assign(stats, data)
    initCharts()
  } catch (error) {
    console.error('Failed to fetch stats:', error)
  }
}

const fetchSystemStats = async () => {
  try {
    const data = await get<any>('/admin/stats/system-resources')
    Object.assign(systemStats, data)
  } catch (error) {
    console.error('Failed to fetch system stats:', error)
  }
}

onMounted(() => {
  fetchStats()
  fetchSystemStats()

  window.addEventListener('resize', () => {
    messageChart?.resize()
    userChart?.resize()
    messageTypeChart?.resize()
  })
})

onUnmounted(() => {
  messageChart?.dispose()
  userChart?.dispose()
  messageTypeChart?.dispose()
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

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.chart {
  height: 300px;
}

.system-info {
  padding: 10px 0;
}
</style>
