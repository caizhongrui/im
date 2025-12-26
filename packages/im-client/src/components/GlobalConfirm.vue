<template>
  <ConfirmModal
    :visible="visible"
    :title="options.title"
    :message="options.message"
    :type="options.type"
    :confirm-text="options.confirmText"
    :cancel-text="options.cancelText"
    @confirm="handleConfirm"
    @cancel="handleCancel"
  />
</template>

<script setup lang="ts">
import ConfirmModal from './ConfirmModal.vue'
import { useConfirm } from '@/composables/useConfirm'

const { visible, options, handleConfirm, handleCancel } = useConfirm()
</script>
