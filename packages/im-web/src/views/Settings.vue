<template>
  <div class="flex-1 p-8 overflow-y-auto">
    <div class="max-w-2xl mx-auto">
      <h1 class="text-2xl font-bold text-gray-900 dark:text-white mb-8">设置</h1>

      <!-- 个人资料 -->
      <section class="bg-white dark:bg-gray-800 rounded-xl p-6 mb-6">
        <h2 class="text-lg font-medium text-gray-900 dark:text-white mb-4">个人资料</h2>

        <div class="flex items-center mb-6">
          <div class="relative">
            <img
              v-if="userStore.user?.avatar"
              :src="userStore.user.avatar"
              class="w-20 h-20 rounded-full"
            />
            <div v-else class="w-20 h-20 rounded-full bg-primary-100 dark:bg-primary-900 flex items-center justify-center text-2xl text-primary-600 dark:text-primary-300">
              {{ userStore.user?.nickname?.[0] || '?' }}
            </div>
            <button class="absolute bottom-0 right-0 w-8 h-8 bg-primary-500 rounded-full flex items-center justify-center text-white hover:bg-primary-600">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 9a2 2 0 012-2h.93a2 2 0 001.664-.89l.812-1.22A2 2 0 0110.07 4h3.86a2 2 0 011.664.89l.812 1.22A2 2 0 0018.07 7H19a2 2 0 012 2v9a2 2 0 01-2 2H5a2 2 0 01-2-2V9z" />
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 13a3 3 0 11-6 0 3 3 0 016 0z" />
              </svg>
            </button>
          </div>
          <div class="ml-6">
            <p class="text-lg font-medium text-gray-900 dark:text-white">
              {{ userStore.user?.nickname }}
            </p>
            <p class="text-gray-500">@{{ userStore.user?.username }}</p>
          </div>
        </div>

        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
              昵称
            </label>
            <input
              v-model="profile.nickname"
              type="text"
              class="input"
              placeholder="请输入昵称"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
              邮箱
            </label>
            <input
              v-model="profile.email"
              type="email"
              class="input"
              placeholder="请输入邮箱"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
              手机号
            </label>
            <input
              v-model="profile.phone"
              type="tel"
              class="input"
              placeholder="请输入手机号"
            />
          </div>

          <button class="btn btn-primary" @click="saveProfile">
            保存修改
          </button>
        </div>
      </section>

      <!-- 通知设置 -->
      <section class="bg-white dark:bg-gray-800 rounded-xl p-6 mb-6">
        <h2 class="text-lg font-medium text-gray-900 dark:text-white mb-4">通知设置</h2>

        <div class="space-y-4">
          <div class="flex items-center justify-between">
            <div>
              <p class="font-medium text-gray-900 dark:text-white">消息通知</p>
              <p class="text-sm text-gray-500">接收新消息时显示通知</p>
            </div>
            <label class="toggle">
              <input type="checkbox" v-model="settings.notification" />
              <span class="toggle-slider"></span>
            </label>
          </div>

          <div class="flex items-center justify-between">
            <div>
              <p class="font-medium text-gray-900 dark:text-white">消息提示音</p>
              <p class="text-sm text-gray-500">接收新消息时播放提示音</p>
            </div>
            <label class="toggle">
              <input type="checkbox" v-model="settings.sound" />
              <span class="toggle-slider"></span>
            </label>
          </div>

          <div class="flex items-center justify-between">
            <div>
              <p class="font-medium text-gray-900 dark:text-white">桌面通知</p>
              <p class="text-sm text-gray-500">在桌面显示通知弹窗</p>
            </div>
            <label class="toggle">
              <input type="checkbox" v-model="settings.desktopNotification" />
              <span class="toggle-slider"></span>
            </label>
          </div>
        </div>
      </section>

      <!-- 外观设置 -->
      <section class="bg-white dark:bg-gray-800 rounded-xl p-6 mb-6">
        <h2 class="text-lg font-medium text-gray-900 dark:text-white mb-4">外观设置</h2>

        <div class="space-y-4">
          <div class="flex items-center justify-between">
            <div>
              <p class="font-medium text-gray-900 dark:text-white">深色模式</p>
              <p class="text-sm text-gray-500">使用深色主题</p>
            </div>
            <label class="toggle">
              <input type="checkbox" v-model="settings.darkMode" @change="toggleDarkMode" />
              <span class="toggle-slider"></span>
            </label>
          </div>
        </div>
      </section>

      <!-- 安全设置 -->
      <section class="bg-white dark:bg-gray-800 rounded-xl p-6 mb-6">
        <h2 class="text-lg font-medium text-gray-900 dark:text-white mb-4">安全设置</h2>

        <div class="space-y-4">
          <button class="btn btn-secondary w-full justify-center" @click="showChangePassword = true">
            修改密码
          </button>
        </div>
      </section>

      <!-- 关于 -->
      <section class="bg-white dark:bg-gray-800 rounded-xl p-6">
        <h2 class="text-lg font-medium text-gray-900 dark:text-white mb-4">关于</h2>

        <div class="text-gray-500">
          <p>IM 即时通信系统 v1.0.0</p>
          <p class="mt-2">一个现代化的即时通信解决方案</p>
        </div>
      </section>
    </div>
  </div>

  <!-- 修改密码弹窗 -->
  <div v-if="showChangePassword" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
    <div class="bg-white dark:bg-gray-800 rounded-xl p-6 w-full max-w-md">
      <h3 class="text-lg font-medium text-gray-900 dark:text-white mb-4">修改密码</h3>

      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            当前密码
          </label>
          <input
            v-model="passwordForm.oldPassword"
            type="password"
            class="input"
            placeholder="请输入当前密码"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            新密码
          </label>
          <input
            v-model="passwordForm.newPassword"
            type="password"
            class="input"
            placeholder="请输入新密码"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            确认新密码
          </label>
          <input
            v-model="passwordForm.confirmPassword"
            type="password"
            class="input"
            placeholder="请再次输入新密码"
          />
        </div>
      </div>

      <div class="flex justify-end space-x-3 mt-6">
        <button class="btn btn-secondary" @click="showChangePassword = false">
          取消
        </button>
        <button class="btn btn-primary" @click="changePassword">
          确定
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@im/shared/stores'
import { userApi } from '@im/shared/api'

const userStore = useUserStore()

const profile = reactive({
  nickname: '',
  email: '',
  phone: '',
})

const settings = reactive({
  notification: true,
  sound: true,
  desktopNotification: true,
  darkMode: false,
})

const showChangePassword = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

onMounted(() => {
  if (userStore.user) {
    profile.nickname = userStore.user.nickname
    profile.email = userStore.user.email
    profile.phone = userStore.user.phone
  }

  // 检查当前主题
  settings.darkMode = document.documentElement.classList.contains('dark')
})

const saveProfile = async () => {
  try {
    await userApi.updateProfile(profile)
    // 更新本地用户信息
    if (userStore.user) {
      userStore.setUser({
        ...userStore.user,
        ...profile,
      })
    }
    alert('保存成功')
  } catch (error) {
    console.error('Failed to save profile:', error)
    alert('保存失败')
  }
}

const toggleDarkMode = () => {
  if (settings.darkMode) {
    document.documentElement.classList.add('dark')
    localStorage.setItem('theme', 'dark')
  } else {
    document.documentElement.classList.remove('dark')
    localStorage.setItem('theme', 'light')
  }
}

const changePassword = async () => {
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    alert('两次输入的密码不一致')
    return
  }

  try {
    await userApi.changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
    })
    showChangePassword.value = false
    alert('密码修改成功')
  } catch (error) {
    console.error('Failed to change password:', error)
    alert('密码修改失败')
  }
}
</script>

<style scoped>
.toggle {
  @apply relative inline-block w-12 h-6;
}

.toggle input {
  @apply opacity-0 w-0 h-0;
}

.toggle-slider {
  @apply absolute cursor-pointer top-0 left-0 right-0 bottom-0
         bg-gray-300 dark:bg-gray-600 rounded-full transition-colors;
}

.toggle-slider::before {
  content: '';
  @apply absolute h-5 w-5 left-0.5 bottom-0.5 bg-white rounded-full transition-transform;
}

.toggle input:checked + .toggle-slider {
  @apply bg-primary-500;
}

.toggle input:checked + .toggle-slider::before {
  transform: translateX(24px);
}
</style>
