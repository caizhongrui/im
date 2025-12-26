import { ref } from 'vue'

export interface ConfirmOptions {
  title?: string
  message: string
  type?: 'info' | 'warning' | 'danger'
  confirmText?: string
  cancelText?: string
}

const visible = ref(false)
const options = ref<ConfirmOptions>({
  title: '提示',
  message: '',
  type: 'info',
  confirmText: '确定',
  cancelText: '取消'
})

let resolvePromise: ((value: boolean) => void) | null = null

export function useConfirm() {
  const confirm = (opts: ConfirmOptions | string): Promise<boolean> => {
    if (typeof opts === 'string') {
      options.value = {
        title: '提示',
        message: opts,
        type: 'info',
        confirmText: '确定',
        cancelText: '取消'
      }
    } else {
      options.value = {
        title: opts.title || '提示',
        message: opts.message,
        type: opts.type || 'info',
        confirmText: opts.confirmText || '确定',
        cancelText: opts.cancelText || '取消'
      }
    }

    visible.value = true

    return new Promise((resolve) => {
      resolvePromise = resolve
    })
  }

  const handleConfirm = () => {
    visible.value = false
    resolvePromise?.(true)
    resolvePromise = null
  }

  const handleCancel = () => {
    visible.value = false
    resolvePromise?.(false)
    resolvePromise = null
  }

  return {
    visible,
    options,
    confirm,
    handleConfirm,
    handleCancel
  }
}
