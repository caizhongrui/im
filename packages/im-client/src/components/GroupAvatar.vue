<template>
  <!-- 群头像组合 - 微信风格 -->
  <div
    :class="[containerClass, 'group-avatar']"
    :style="containerStyle"
  >
    <div
      v-for="(avatar, index) in displayAvatars"
      :key="index"
      class="avatar-item"
      :style="getAvatarStyle(index)"
    >
      <img
        v-if="avatar && !errorIndexes.has(index)"
        :src="avatar"
        class="w-full h-full object-cover"
        loading="lazy"
        @error="handleError(index)"
      />
      <div
        v-else
        class="w-full h-full flex items-center justify-center bg-gradient-to-br from-gray-400 to-gray-500 text-white"
        :style="{ fontSize: avatarFontSize }"
      >
        {{ name?.[0] || '?' }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'

const props = withDefaults(defineProps<{
  avatars?: string[]
  name?: string
  size?: 'xs' | 'sm' | 'md' | 'lg' | 'xl'
}>(), {
  avatars: () => [],
  size: 'md'
})

const errorIndexes = ref<Set<number>>(new Set())

const handleError = (index: number) => {
  errorIndexes.value.add(index)
}

// 容器尺寸
const sizeMap: Record<string, number> = {
  xs: 24,
  sm: 32,
  md: 36,
  lg: 44,
  xl: 96
}

const containerSize = computed(() => sizeMap[props.size])

const containerClass = computed(() => {
  const sizes: Record<string, string> = {
    xs: 'w-6 h-6',
    sm: 'w-8 h-8',
    md: 'w-9 h-9',
    lg: 'w-11 h-11',
    xl: 'w-24 h-24',
  }
  return sizes[props.size]
})

const containerStyle = computed(() => ({
  borderRadius: '50%',
  overflow: 'hidden',
  backgroundColor: '#e5e5e5',
}))

// 限制最多显示9个头像
const displayAvatars = computed(() => {
  const avatars = props.avatars || []
  return avatars.slice(0, 9)
})

const count = computed(() => displayAvatars.value.length)

// 字体大小
const avatarFontSize = computed(() => {
  const size = containerSize.value
  if (count.value === 1) return `${size * 0.4}px`
  if (count.value <= 4) return `${size * 0.25}px`
  return `${size * 0.18}px`
})

// 布局配置：定义每种数量的行布局
const layouts: Record<number, number[]> = {
  1: [1],
  2: [2],
  3: [1, 2],
  4: [2, 2],
  5: [2, 3],
  6: [3, 3],
  7: [1, 3, 3],
  8: [2, 3, 3],
  9: [3, 3, 3],
}

// 获取当前布局
const currentLayout = computed(() => {
  return layouts[count.value] || layouts[Math.min(count.value, 9)]
})

// 计算每个头像的样式
const getAvatarStyle = (index: number) => {
  const layout = currentLayout.value
  const size = containerSize.value
  const gap = size * 0.03 // 间距
  const totalGapH = gap * (layout.length + 1)
  const rowHeight = (size - totalGapH) / layout.length

  // 找出当前头像在哪一行、哪一列
  let currentIndex = 0
  for (let row = 0; row < layout.length; row++) {
    const cols = layout[row]
    if (index < currentIndex + cols) {
      const col = index - currentIndex
      const totalGapW = gap * (cols + 1)
      const colWidth = (size - totalGapW) / cols

      const left = gap + col * (colWidth + gap)
      const top = gap + row * (rowHeight + gap)

      return {
        position: 'absolute' as const,
        left: `${left}px`,
        top: `${top}px`,
        width: `${colWidth}px`,
        height: `${rowHeight}px`,
        borderRadius: '2px',
        overflow: 'hidden',
      }
    }
    currentIndex += cols
  }

  return { display: 'none' }
}
</script>

<style scoped>
.group-avatar {
  position: relative;
  flex-shrink: 0;
}

.avatar-item {
  overflow: hidden;
}
</style>
