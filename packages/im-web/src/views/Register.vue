<template>
  <div class="min-h-screen flex items-center justify-center bg-gradient-to-br from-primary-500 to-primary-700 py-12 px-4">
    <div class="max-w-md w-full bg-white dark:bg-gray-800 rounded-2xl shadow-xl p-8">
      <!-- Logo -->
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-16 h-16 bg-primary-500 rounded-2xl mb-4">
          <span class="text-2xl font-bold text-white">IM</span>
        </div>
        <h1 class="text-2xl font-bold text-gray-900 dark:text-white">创建账户</h1>
        <p class="text-gray-500 mt-2">注册一个新账户开始使用</p>
      </div>

      <!-- 注册表单 -->
      <form @submit.prevent="handleRegister" class="space-y-5">
        <div>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            用户名
          </label>
          <input
            v-model="form.username"
            type="text"
            class="input"
            placeholder="请输入用户名 (4-20个字符)"
            required
            minlength="4"
            maxlength="20"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            昵称
          </label>
          <input
            v-model="form.nickname"
            type="text"
            class="input"
            placeholder="请输入昵称"
            required
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            邮箱
          </label>
          <input
            v-model="form.email"
            type="email"
            class="input"
            placeholder="请输入邮箱"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            密码
          </label>
          <input
            v-model="form.password"
            type="password"
            class="input"
            placeholder="请输入密码 (至少6个字符)"
            required
            minlength="6"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            确认密码
          </label>
          <input
            v-model="form.confirmPassword"
            type="password"
            class="input"
            placeholder="请再次输入密码"
            required
          />
        </div>

        <button
          type="submit"
          class="btn btn-primary w-full py-3"
          :disabled="loading"
        >
          <span v-if="loading">注册中...</span>
          <span v-else>注册</span>
        </button>
      </form>

      <!-- 错误提示 -->
      <div v-if="error" class="mt-4 p-3 bg-red-100 text-red-600 rounded-lg text-sm">
        {{ error }}
      </div>

      <!-- 登录链接 -->
      <p class="mt-6 text-center text-gray-600 dark:text-gray-400">
        已有账户？
        <router-link to="/login" class="text-primary-500 hover:text-primary-600 font-medium">
          立即登录
        </router-link>
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '@im/shared/api'

const router = useRouter()

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
  confirmPassword: '',
})

const loading = ref(false)
const error = ref('')

const handleRegister = async () => {
  // 验证密码
  if (form.password !== form.confirmPassword) {
    error.value = '两次输入的密码不一致'
    return
  }

  loading.value = true
  error.value = ''

  try {
    await userApi.register({
      username: form.username,
      nickname: form.nickname,
      email: form.email,
      password: form.password,
    })

    // 注册成功，跳转到登录页
    router.push('/login')
  } catch (err: any) {
    error.value = err.message || '注册失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>
