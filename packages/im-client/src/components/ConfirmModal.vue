<template>
  <Teleport to="body">
    <Transition name="modal">
      <div
        v-if="visible"
        class="fixed inset-0 z-[9998] flex items-center justify-center"
        @click.self="handleCancel"
      >
        <!-- 背景遮罩 -->
        <div class="absolute inset-0 bg-black/40 backdrop-blur-sm" />

        <!-- 弹窗内容 -->
        <div class="relative bg-white dark:bg-[#1e1e2d] rounded-2xl shadow-2xl w-[340px] overflow-hidden animate-modal-in">
          <!-- 图标区域 -->
          <div class="pt-8 pb-4 flex justify-center">
            <div
              class="w-16 h-16 rounded-full flex items-center justify-center"
              :class="iconContainerClass"
            >
              <div class="w-12 h-12 rounded-full flex items-center justify-center" :class="iconBgClass">
                <!-- 警告 -->
                <svg v-if="type === 'warning'" class="w-6 h-6" :class="iconColorClass" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
                </svg>
                <!-- 危险 -->
                <svg v-else-if="type === 'danger'" class="w-6 h-6" :class="iconColorClass" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                </svg>
                <!-- 信息 -->
                <svg v-else class="w-6 h-6" :class="iconColorClass" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8.228 9c.549-1.165 2.03-2 3.772-2 2.21 0 4 1.343 4 3 0 1.4-1.278 2.575-3.006 2.907-.542.104-.994.54-.994 1.093m0 3h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
            </div>
          </div>

          <!-- 标题 -->
          <h3 class="text-center text-lg font-semibold text-gray-900 dark:text-white px-6">
            {{ title }}
          </h3>

          <!-- 消息 -->
          <p class="text-center text-sm text-gray-500 dark:text-gray-400 px-8 py-4 leading-relaxed">
            {{ message }}
          </p>

          <!-- 按钮区域 -->
          <div class="flex gap-3 px-6 pb-6">
            <button
              class="flex-1 py-2.5 text-sm font-medium rounded-xl transition-all duration-200 border border-gray-200 dark:border-gray-600 text-gray-600 dark:text-gray-300 hover:bg-gray-50 dark:hover:bg-gray-700 active:scale-[0.98]"
              @click="handleCancel"
            >
              {{ cancelText }}
            </button>
            <button
              class="flex-1 py-2.5 text-sm font-medium rounded-xl transition-all duration-200 text-white active:scale-[0.98]"
              :class="confirmButtonClass"
              @click="handleConfirm"
            >
              {{ confirmText }}
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  visible: boolean
  title?: string
  message: string
  type?: 'info' | 'warning' | 'danger'
  confirmText?: string
  cancelText?: string
}>(), {
  title: '提示',
  type: 'info',
  confirmText: '确定',
  cancelText: '取消'
})

const emit = defineEmits<{
  (e: 'confirm'): void
  (e: 'cancel'): void
  (e: 'update:visible', value: boolean): void
}>()

const iconContainerClass = computed(() => {
  switch (props.type) {
    case 'warning':
      return 'bg-amber-50 dark:bg-amber-900/20'
    case 'danger':
      return 'bg-red-50 dark:bg-red-900/20'
    default:
      return 'bg-blue-50 dark:bg-blue-900/20'
  }
})

const iconBgClass = computed(() => {
  switch (props.type) {
    case 'warning':
      return 'bg-gradient-to-br from-amber-400 to-orange-500'
    case 'danger':
      return 'bg-gradient-to-br from-red-400 to-rose-500'
    default:
      return 'bg-gradient-to-br from-blue-400 to-blue-600'
  }
})

const iconColorClass = computed(() => {
  return 'text-white'
})

const confirmButtonClass = computed(() => {
  switch (props.type) {
    case 'danger':
      return 'bg-gradient-to-r from-red-500 to-rose-500 hover:from-red-600 hover:to-rose-600 shadow-lg shadow-red-500/25'
    case 'warning':
      return 'bg-gradient-to-r from-amber-500 to-orange-500 hover:from-amber-600 hover:to-orange-600 shadow-lg shadow-amber-500/25'
    default:
      return 'bg-gradient-to-r from-blue-500 to-blue-600 hover:from-blue-600 hover:to-blue-700 shadow-lg shadow-blue-500/25'
  }
})

const handleConfirm = () => {
  emit('confirm')
  emit('update:visible', false)
}

const handleCancel = () => {
  emit('cancel')
  emit('update:visible', false)
}
</script>

<style scoped>
.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.25s ease;
}
.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}
.modal-enter-active .animate-modal-in {
  animation: modal-in 0.3s cubic-bezier(0.21, 1.02, 0.73, 1);
}
.modal-leave-active .animate-modal-in {
  animation: modal-out 0.2s ease-in;
}

@keyframes modal-in {
  0% {
    opacity: 0;
    transform: scale(0.9) translateY(10px);
  }
  100% {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

@keyframes modal-out {
  0% {
    opacity: 1;
    transform: scale(1);
  }
  100% {
    opacity: 0;
    transform: scale(0.9);
  }
}
</style>
