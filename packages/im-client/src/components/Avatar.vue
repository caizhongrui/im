<template>
  <!-- 预设头像 -->
  <div
    v-if="isPreset"
    :class="sizeClass"
    class="rounded-full flex items-center justify-center select-none"
    :style="{ background: presetConfig.gradient }"
  >
    <span :class="iconSizeClass">{{ presetConfig.icon }}</span>
  </div>
  <!-- 图片头像 -->
  <img
    v-else-if="src"
    :src="src"
    :class="[sizeClass, 'rounded-full object-cover']"
    loading="lazy"
    decoding="async"
    @error="handleError"
  />
  <!-- 默认头像（首字母） -->
  <div
    v-else
    :class="[sizeClass, 'avatar']"
  >
    {{ fallbackText }}
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { isPresetAvatar, getPresetAvatar } from '@/utils/avatar'

const props = withDefaults(defineProps<{
  src?: string | null
  name?: string
  size?: 'xs' | 'sm' | 'md' | 'lg' | 'xl'
}>(), {
  size: 'md'
})

const hasError = ref(false)

const isPreset = computed(() => isPresetAvatar(props.src))

const presetConfig = computed(() => {
  if (isPreset.value && props.src) {
    return getPresetAvatar(props.src)
  }
  return { icon: '', gradient: '' }
})

const sizeClass = computed(() => {
  const sizes: Record<string, string> = {
    xs: 'w-6 h-6',
    sm: 'w-8 h-8',
    md: 'w-9 h-9',
    lg: 'w-11 h-11',
    xl: 'w-24 h-24',
  }
  return sizes[props.size]
})

const iconSizeClass = computed(() => {
  const sizes: Record<string, string> = {
    xs: 'text-xs',
    sm: 'text-sm',
    md: 'text-base',
    lg: 'text-lg',
    xl: 'text-3xl',
  }
  return sizes[props.size]
})

const fallbackText = computed(() => {
  return props.name?.[0] || '?'
})

const handleError = () => {
  hasError.value = true
}
</script>
