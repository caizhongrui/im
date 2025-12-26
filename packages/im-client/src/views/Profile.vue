<template>
  <div class="flex-1 p-8 overflow-y-auto">
    <div class="max-w-xl">
      <h1 class="text-2xl font-bold text-gray-900 dark:text-white mb-8">个人资料</h1>

      <!-- 头像区域 -->
      <section class="bg-white dark:bg-gray-800 rounded-xl p-6 mb-6">
        <h2 class="text-lg font-medium text-gray-900 dark:text-white mb-4">头像</h2>

        <div class="flex items-center gap-6 mb-6">
          <div class="relative group">
            <!-- 预设头像 -->
            <div
              v-if="currentPresetAvatar"
              class="w-24 h-24 rounded-full flex items-center justify-center text-3xl border-4 border-white dark:border-gray-700 shadow-lg"
              :style="{ background: currentPresetAvatar.gradient }"
            >
              {{ currentPresetAvatar.icon }}
            </div>
            <!-- 上传的头像 -->
            <img
              v-else-if="userStore.user?.avatar"
              :src="userStore.user.avatar"
              class="w-24 h-24 rounded-full object-cover border-4 border-white dark:border-gray-700 shadow-lg"
            />
            <!-- 默认头像 -->
            <div v-else class="w-24 h-24 rounded-full bg-gradient-to-br from-primary-400 to-primary-600 flex items-center justify-center text-white text-3xl font-bold shadow-lg">
              {{ userStore.user?.nickname?.[0] || userStore.user?.username?.[0] || '?' }}
            </div>
            <!-- 上传遮罩 -->
            <div
              class="absolute inset-0 rounded-full bg-black/50 opacity-0 group-hover:opacity-100 flex items-center justify-center cursor-pointer transition-opacity"
              @click="triggerAvatarUpload"
            >
              <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 9a2 2 0 012-2h.93a2 2 0 001.664-.89l.812-1.22A2 2 0 0110.07 4h3.86a2 2 0 011.664.89l.812 1.22A2 2 0 0018.07 7H19a2 2 0 012 2v9a2 2 0 01-2 2H5a2 2 0 01-2-2V9z" />
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 13a3 3 0 11-6 0 3 3 0 016 0z" />
              </svg>
            </div>
            <!-- 上传中遮罩 -->
            <div
              v-if="uploading"
              class="absolute inset-0 rounded-full bg-black/50 flex items-center justify-center"
            >
              <div class="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
            </div>
          </div>
          <div>
            <p class="text-sm text-gray-500 dark:text-gray-400">点击头像上传自定义图片</p>
            <p class="text-xs text-gray-400 mt-1">支持 JPG、PNG 格式，最大 2MB</p>
          </div>
        </div>

        <!-- 预设头像 -->
        <div>
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-3">或选择预设头像：</p>
          <div class="flex flex-wrap gap-3">
            <button
              v-for="(avatar, index) in PRESET_AVATARS"
              :key="index"
              class="w-12 h-12 rounded-full overflow-hidden transition-all hover:scale-110 hover:ring-2 hover:ring-offset-2 hover:ring-primary-500 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary-500"
              :class="{ 'ring-2 ring-offset-2 ring-primary-500': userStore.user?.avatar === avatar.url }"
              :title="avatar.name"
              @click="selectPresetAvatar(avatar.url)"
            >
              <div
                class="w-full h-full flex items-center justify-center text-white text-lg font-bold"
                :style="{ background: avatar.gradient }"
              >
                {{ avatar.icon }}
              </div>
            </button>
          </div>
        </div>

        <input
          ref="avatarInput"
          type="file"
          accept="image/jpeg,image/png,image/gif,image/webp"
          class="hidden"
          @change="handleAvatarUpload"
        />
      </section>

      <!-- 基本信息 -->
      <section class="bg-white dark:bg-gray-800 rounded-xl p-6 mb-6">
        <h2 class="text-lg font-medium text-gray-900 dark:text-white mb-4">基本信息</h2>

        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">用户名</label>
            <input
              :value="userStore.user?.username"
              type="text"
              class="input bg-gray-50 dark:bg-gray-700/50"
              disabled
            />
            <p class="text-xs text-gray-400 mt-1">用户名不可修改</p>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">昵称</label>
            <input
              v-model="form.nickname"
              type="text"
              class="input"
              placeholder="请输入昵称"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">邮箱</label>
            <input
              v-model="form.email"
              type="email"
              class="input"
              placeholder="请输入邮箱"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">手机号</label>
            <input
              v-model="form.phone"
              type="tel"
              class="input"
              placeholder="请输入手机号"
            />
          </div>

          <button
            type="button"
            class="btn btn-primary"
            :disabled="saving"
            @click="saveProfile"
          >
            <span v-if="saving" class="flex items-center gap-2">
              <div class="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
              保存中...
            </span>
            <span v-else>保存修改</span>
          </button>
        </div>
      </section>

      <!-- 修改密码 -->
      <section class="bg-white dark:bg-gray-800 rounded-xl p-6">
        <h2 class="text-lg font-medium text-gray-900 dark:text-white mb-4">修改密码</h2>

        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">当前密码</label>
            <input
              v-model="passwordForm.oldPassword"
              type="password"
              class="input"
              placeholder="请输入当前密码"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">新密码</label>
            <input
              v-model="passwordForm.newPassword"
              type="password"
              class="input"
              placeholder="请输入新密码（至少6位）"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">确认新密码</label>
            <input
              v-model="passwordForm.confirmPassword"
              type="password"
              class="input"
              placeholder="请再次输入新密码"
            />
          </div>

          <button
            type="button"
            class="btn btn-outline"
            :disabled="changingPassword"
            @click="changePassword"
          >
            <span v-if="changingPassword" class="flex items-center gap-2">
              <div class="w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin"></div>
              修改中...
            </span>
            <span v-else>修改密码</span>
          </button>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '@im/shared/stores'
import { userApi } from '@im/shared/api'
import { useToast } from '@/composables/useToast'
import { isPresetAvatar, getPresetAvatar } from '@/utils/avatar'

// 预设头像列表
const PRESET_AVATARS = [
  { name: '天空蓝', icon: '😊', gradient: 'linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%)', url: 'preset:blue' },
  { name: '薄荷绿', icon: '🌿', gradient: 'linear-gradient(135deg, #10b981 0%, #059669 100%)', url: 'preset:green' },
  { name: '暖阳橙', icon: '🌅', gradient: 'linear-gradient(135deg, #f97316 0%, #ea580c 100%)', url: 'preset:orange' },
  { name: '樱花粉', icon: '🌸', gradient: 'linear-gradient(135deg, #ec4899 0%, #db2777 100%)', url: 'preset:pink' },
  { name: '神秘紫', icon: '🔮', gradient: 'linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%)', url: 'preset:purple' },
  { name: '热情红', icon: '❤️', gradient: 'linear-gradient(135deg, #ef4444 0%, #dc2626 100%)', url: 'preset:red' },
  { name: '星空靛', icon: '🌌', gradient: 'linear-gradient(135deg, #6366f1 0%, #4f46e5 100%)', url: 'preset:indigo' },
  { name: '青碧色', icon: '🐬', gradient: 'linear-gradient(135deg, #06b6d4 0%, #0891b2 100%)', url: 'preset:cyan' },
  { name: '琥珀黄', icon: '🌻', gradient: 'linear-gradient(135deg, #eab308 0%, #ca8a04 100%)', url: 'preset:yellow' },
  { name: '石板灰', icon: '🪨', gradient: 'linear-gradient(135deg, #64748b 0%, #475569 100%)', url: 'preset:slate' },
  { name: '玫瑰金', icon: '🌹', gradient: 'linear-gradient(135deg, #f43f5e 0%, #e11d48 100%)', url: 'preset:rose' },
  { name: '森林绿', icon: '🌲', gradient: 'linear-gradient(135deg, #22c55e 0%, #16a34a 100%)', url: 'preset:forest' },
]

const userStore = useUserStore()
const toast = useToast()

// 判断当前是否使用预设头像
const currentPresetAvatar = computed(() => {
  const avatar = userStore.user?.avatar
  if (avatar && isPresetAvatar(avatar)) {
    return getPresetAvatar(avatar)
  }
  return null
})

const avatarInput = ref<HTMLInputElement>()
const uploading = ref(false)
const saving = ref(false)
const changingPassword = ref(false)

const form = reactive({
  nickname: '',
  email: '',
  phone: '',
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

onMounted(() => {
  // 初始化表单数据
  if (userStore.user) {
    form.nickname = userStore.user.nickname || ''
    form.email = userStore.user.email || ''
    form.phone = userStore.user.phone || ''
  }
})

const triggerAvatarUpload = () => {
  avatarInput.value?.click()
}

const selectPresetAvatar = async (url: string) => {
  uploading.value = true
  try {
    await userApi.updateUser({ avatar: url })
    await userStore.fetchCurrentUser()
    toast.success('头像已更新')
  } catch (error: any) {
    console.error('设置头像失败:', error)
    toast.error(error.response?.data?.message || '设置头像失败')
  } finally {
    uploading.value = false
  }
}

const handleAvatarUpload = async (e: Event) => {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    toast.error('请选择图片文件')
    return
  }

  // 验证文件大小 (2MB)
  if (file.size > 2 * 1024 * 1024) {
    toast.error('图片大小不能超过 2MB')
    return
  }

  uploading.value = true
  try {
    const { url } = await userApi.uploadAvatar(file)
    // 更新用户信息
    await userApi.updateUser({ avatar: url })
    // 刷新用户数据
    await userStore.fetchCurrentUser()
    toast.success('头像已更新')
  } catch (error: any) {
    console.error('上传头像失败:', error)
    toast.error(error.response?.data?.message || '上传头像失败')
  } finally {
    uploading.value = false
    input.value = ''
  }
}

const saveProfile = async () => {
  if (!form.nickname.trim()) {
    toast.warning('昵称不能为空')
    return
  }

  saving.value = true
  try {
    await userApi.updateUser({
      nickname: form.nickname.trim(),
      email: form.email.trim() || undefined,
      phone: form.phone.trim() || undefined,
    })
    // 刷新用户数据
    await userStore.fetchCurrentUser()
    toast.success('资料已更新')
  } catch (error: any) {
    console.error('更新资料失败:', error)
    toast.error(error.response?.data?.message || '更新资料失败')
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  if (!passwordForm.oldPassword) {
    toast.warning('请输入当前密码')
    return
  }
  if (!passwordForm.newPassword) {
    toast.warning('请输入新密码')
    return
  }
  if (passwordForm.newPassword.length < 6) {
    toast.warning('新密码至少需要6位')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    toast.warning('两次输入的密码不一致')
    return
  }

  changingPassword.value = true
  try {
    await userApi.updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
    })
    toast.success('密码已修改')
    // 清空表单
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error: any) {
    console.error('修改密码失败:', error)
    toast.error(error.response?.data?.message || '修改密码失败')
  } finally {
    changingPassword.value = false
  }
}
</script>
