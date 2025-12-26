<template>
  <div class="h-screen">
    <router-view />
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@im/shared/stores'
import { initDatabase } from '@im/shared/db'

const router = useRouter()
const userStore = useUserStore()

onMounted(async () => {
  // 尝试获取当前用户信息
  if (userStore.token) {
    try {
      const user = await userStore.fetchCurrentUser()
      // 用户登录成功后，使用用户 ID 初始化数据库（数据隔离）
      try {
        await initDatabase(user.id)
        console.log('Local database initialized for user:', user.id)
      } catch (error) {
        console.error('Failed to initialize database:', error)
      }
    } catch (error) {
      router.push('/login')
    }
  }

  // 应用保存的主题
  const theme = localStorage.getItem('theme')
  if (theme === 'dark') {
    document.documentElement.classList.add('dark')
  }
})
</script>
