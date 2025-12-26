<template>
  <Teleport to="body">
    <TransitionGroup
      name="toast"
      tag="div"
      class="fixed top-5 right-5 z-[9999] flex flex-col gap-3 pointer-events-none"
    >
      <div
        v-for="toast in toasts"
        :key="toast.id"
        class="pointer-events-auto flex items-center gap-3 px-4 py-3.5 rounded-2xl min-w-[300px] max-w-[420px]"
        :class="toastClass(toast.type)"
      >
        <!-- 图标容器 -->
        <div class="shrink-0 w-8 h-8 rounded-full flex items-center justify-center" :class="iconBgClass(toast.type)">
          <!-- 成功 -->
          <svg v-if="toast.type === 'success'" class="w-4.5 h-4.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7" />
          </svg>
          <!-- 错误 -->
          <svg v-else-if="toast.type === 'error'" class="w-4.5 h-4.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M6 18L18 6M6 6l12 12" />
          </svg>
          <!-- 警告 -->
          <svg v-else-if="toast.type === 'warning'" class="w-4.5 h-4.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 9v2m0 4h.01" />
          </svg>
          <!-- 信息 -->
          <svg v-else class="w-4.5 h-4.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M13 16h-1v-4h-1m1-4h.01" />
          </svg>
        </div>
        <!-- 消息 -->
        <p class="flex-1 text-sm font-medium leading-snug">{{ toast.message }}</p>
        <!-- 关闭按钮 -->
        <button
          class="shrink-0 w-7 h-7 rounded-full flex items-center justify-center opacity-60 hover:opacity-100 transition-opacity"
          :class="closeBtnClass(toast.type)"
          @click="removeToast(toast.id)"
        >
          <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </div>
    </TransitionGroup>
  </Teleport>
</template>

<script setup lang="ts">
import { useToast } from '@/composables/useToast'

const { toasts, removeToast } = useToast()

const toastClass = (type: string) => {
  switch (type) {
    case 'success':
      return 'bg-gradient-to-r from-emerald-500 to-green-500 text-white shadow-lg shadow-emerald-500/25'
    case 'error':
      return 'bg-gradient-to-r from-red-500 to-rose-500 text-white shadow-lg shadow-red-500/25'
    case 'warning':
      return 'bg-gradient-to-r from-amber-500 to-orange-500 text-white shadow-lg shadow-amber-500/25'
    default:
      return 'bg-gradient-to-r from-slate-700 to-slate-800 text-white shadow-lg shadow-slate-500/25 dark:from-slate-600 dark:to-slate-700'
  }
}

const iconBgClass = (type: string) => {
  switch (type) {
    case 'success':
      return 'bg-white/20'
    case 'error':
      return 'bg-white/20'
    case 'warning':
      return 'bg-white/20'
    default:
      return 'bg-white/15'
  }
}

const closeBtnClass = (type: string) => {
  return 'hover:bg-white/20'
}
</script>

<style scoped>
.toast-enter-active {
  animation: toast-in 0.35s cubic-bezier(0.21, 1.02, 0.73, 1);
}
.toast-leave-active {
  animation: toast-out 0.25s cubic-bezier(0.06, 0.71, 0.55, 1);
}
.toast-move {
  transition: transform 0.35s cubic-bezier(0.21, 1.02, 0.73, 1);
}

@keyframes toast-in {
  0% {
    opacity: 0;
    transform: translateX(100%) scale(0.9);
  }
  100% {
    opacity: 1;
    transform: translateX(0) scale(1);
  }
}

@keyframes toast-out {
  0% {
    opacity: 1;
    transform: translateX(0) scale(1);
  }
  100% {
    opacity: 0;
    transform: translateX(100%) scale(0.9);
  }
}
</style>
