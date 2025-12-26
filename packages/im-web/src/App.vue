<template>
  <div class="min-h-screen">
    <router-view />
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@im/shared/stores'

const router = useRouter()
const userStore = useUserStore()

onMounted(async () => {
  // 尝试获取当前用户信息
  if (userStore.token) {
    try {
      await userStore.fetchCurrentUser()
    } catch (error) {
      router.push('/login')
    }
  }
})
</script>
