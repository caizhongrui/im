<template>
  <div class="flex flex-col h-screen bg-gradient-to-br from-primary-500 via-primary-600 to-primary-700 relative">
    <!-- 主内容 -->
    <div class="flex-1 flex items-center justify-center p-8">
      <div class="flex w-full max-w-4xl bg-white dark:bg-sidebar rounded-2xl shadow-2xl overflow-hidden">
        <!-- 左侧：产品介绍 -->
        <div class="hidden md:flex flex-col justify-center w-1/2 p-12 bg-gradient-to-br from-primary-600 to-primary-800 text-white">
          <div class="mb-8">
            <div class="w-16 h-16 bg-white/20 backdrop-blur-sm rounded-2xl flex items-center justify-center mb-6 overflow-hidden">
              <img src="/logo.png" alt="Logo" class="w-12 h-12 object-contain" />
            </div>
            <h1 class="text-3xl font-bold mb-4">天和·灵通</h1>
            <p class="text-white/80 text-lg leading-relaxed">
              高效、安全、现代化的团队协作通信工具
            </p>
          </div>

          <div class="space-y-6">
            <div class="flex items-start gap-4">
              <div class="w-10 h-10 rounded-lg bg-white/20 flex items-center justify-center shrink-0">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                </svg>
              </div>
              <div>
                <h3 class="font-semibold mb-1">实时消息</h3>
                <p class="text-sm text-white/70">支持文本、图片、文件、代码片段等多种消息类型</p>
              </div>
            </div>

            <div class="flex items-start gap-4">
              <div class="w-10 h-10 rounded-lg bg-white/20 flex items-center justify-center shrink-0">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
                </svg>
              </div>
              <div>
                <h3 class="font-semibold mb-1">团队协作</h3>
                <p class="text-sm text-white/70">创建群组、项目讨论，高效管理团队沟通</p>
              </div>
            </div>

            <div class="flex items-start gap-4">
              <div class="w-10 h-10 rounded-lg bg-white/20 flex items-center justify-center shrink-0">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
                </svg>
              </div>
              <div>
                <h3 class="font-semibold mb-1">安全可靠</h3>
                <p class="text-sm text-white/70">端到端加密，保障通信安全与隐私</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧：登录表单 -->
        <div class="flex-1 p-8 md:p-12">
          <div class="max-w-sm mx-auto">
            <div class="text-center mb-8">
              <div class="md:hidden inline-flex items-center justify-center w-16 h-16 bg-primary-500 rounded-2xl mb-4 overflow-hidden">
                <img src="/logo.png" alt="Logo" class="w-12 h-12 object-contain" />
              </div>
              <h2 class="text-2xl font-bold text-text-primary dark:text-text-primary-dark">欢迎回来</h2>
              <p class="text-text-secondary dark:text-text-secondary-dark mt-2">登录您的账户以继续</p>
            </div>

            <form @submit.prevent="handleLogin" class="space-y-5">
              <div>
                <label class="block text-sm font-medium text-text-primary dark:text-text-primary-dark mb-2">用户名</label>
                <input
                  v-model="form.username"
                  type="text"
                  class="input selectable"
                  placeholder="请输入用户名"
                  required
                />
              </div>

              <div>
                <label class="block text-sm font-medium text-text-primary dark:text-text-primary-dark mb-2">密码</label>
                <div class="relative">
                  <input
                    v-model="form.password"
                    :type="showPassword ? 'text' : 'password'"
                    class="input pr-10 selectable"
                    placeholder="请输入密码"
                    required
                  />
                  <button
                    type="button"
                    class="absolute right-3 top-1/2 -translate-y-1/2 text-text-muted hover:text-text-secondary transition-colors"
                    @click="showPassword = !showPassword"
                  >
                    <svg v-if="showPassword" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                    </svg>
                    <svg v-else class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21" />
                    </svg>
                  </button>
                </div>
              </div>

              <button
                type="submit"
                class="btn btn-primary w-full py-3 text-base"
                :disabled="loading"
              >
                <svg v-if="loading" class="animate-spin -ml-1 mr-2 h-5 w-5" fill="none" viewBox="0 0 24 24">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                </svg>
                {{ loading ? '登录中...' : '登录' }}
              </button>
            </form>

            <!-- 错误提示 -->
            <Transition name="fade">
              <div v-if="error" class="mt-4 p-3 bg-danger/10 border border-danger/20 text-danger rounded-lg text-sm flex items-center gap-2">
                <svg class="w-5 h-5 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                {{ error }}
              </div>
            </Transition>

            <p class="text-center text-sm text-text-muted mt-6">
              首次使用？请联系管理员获取账户
            </p>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部版权 -->
    <div class="text-center text-white/60 text-sm py-4">
      天和·灵通 &copy; 2024
    </div>

    <!-- 右下角设置按钮 -->
    <button
      class="absolute bottom-4 right-4 w-10 h-10 rounded-full bg-white/20 hover:bg-white/30 backdrop-blur-sm flex items-center justify-center text-white transition-all hover:scale-110"
      title="服务器配置"
      @click="showServerConfig = true"
    >
      <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
      </svg>
    </button>

    <!-- 服务器配置弹窗 -->
    <Transition name="fade">
      <div v-if="showServerConfig" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50" @click.self="showServerConfig = false">
        <div class="bg-white dark:bg-sidebar rounded-xl shadow-2xl w-80 overflow-hidden">
          <div class="px-5 py-4 border-b border-border dark:border-border-dark flex items-center justify-between">
            <h3 class="font-semibold text-text-primary dark:text-text-primary-dark">服务器配置</h3>
            <button class="text-text-muted hover:text-text-secondary" @click="showServerConfig = false">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>
          <div class="p-5">
            <label class="block text-sm font-medium text-text-primary dark:text-text-primary-dark mb-2">服务器地址</label>
            <input
              v-model="form.serverUrl"
              type="text"
              class="input selectable"
              placeholder="http://localhost:8080"
            />
            <p class="text-xs text-text-muted mt-2">设置后端 API 服务器地址</p>
          </div>
          <div class="px-5 py-4 bg-gray-50 dark:bg-sidebar-light flex justify-end">
            <button class="btn btn-primary btn-sm" @click="saveServerConfig">保存</button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@im/shared/stores'
import { userApi, initApiClient } from '@im/shared/api'
import { initDatabase } from '@im/shared/db'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({
  username: '',
  password: '',
  serverUrl: localStorage.getItem('serverUrl') || 'http://localhost:8080',
})

const loading = ref(false)
const error = ref('')
const showPassword = ref(false)
const showServerConfig = ref(false)

const saveServerConfig = () => {
  localStorage.setItem('serverUrl', form.serverUrl)
  showServerConfig.value = false
}

const handleLogin = async () => {
  loading.value = true
  error.value = ''

  try {
    localStorage.setItem('serverUrl', form.serverUrl)
    initApiClient(`${form.serverUrl}/api`)

    const result = await userApi.login({
      username: form.username,
      password: form.password,
    })

    userStore.setToken(result.accessToken, result.refreshToken)
    const user = await userStore.fetchCurrentUser()

    // 使用用户 ID 初始化数据库（数据隔离）
    try {
      await initDatabase(user.id)
      console.log('Local database initialized for user:', user.id)
    } catch (dbError) {
      console.error('Failed to initialize database:', dbError)
    }

    router.push('/')
  } catch (err: any) {
    error.value = err.message || '登录失败，请检查用户名和密码'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
