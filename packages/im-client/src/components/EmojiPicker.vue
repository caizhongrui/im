<template>
  <div class="emoji-picker bg-white dark:bg-sidebar-light rounded-xl shadow-lg border border-border dark:border-border-dark overflow-hidden">
    <!-- 分类标签 -->
    <div class="flex border-b border-border dark:border-border-dark">
      <button
        v-for="category in categories"
        :key="category.id"
        class="flex-1 py-2 text-lg hover:bg-bg-secondary dark:hover:bg-bg-secondary-dark transition-colors"
        :class="{ 'bg-bg-secondary dark:bg-bg-secondary-dark': activeCategory === category.id }"
        @click="activeCategory = category.id"
        :title="category.name"
      >
        {{ category.icon }}
      </button>
    </div>

    <!-- 表情列表 -->
    <div class="p-2 h-48 overflow-y-auto">
      <div class="grid grid-cols-8 gap-1">
        <button
          v-for="emoji in currentEmojis"
          :key="emoji"
          class="w-8 h-8 flex items-center justify-center text-xl hover:bg-bg-secondary dark:hover:bg-bg-secondary-dark rounded transition-colors"
          @click="selectEmoji(emoji)"
        >
          {{ emoji }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

const emit = defineEmits<{
  (e: 'select', emoji: string): void
}>()

const categories = [
  { id: 'smileys', name: '表情', icon: '😀' },
  { id: 'gestures', name: '手势', icon: '👍' },
  { id: 'animals', name: '动物', icon: '🐱' },
  { id: 'food', name: '食物', icon: '🍎' },
  { id: 'activities', name: '活动', icon: '⚽' },
  { id: 'objects', name: '物品', icon: '💡' },
  { id: 'symbols', name: '符号', icon: '❤️' },
]

const emojiMap: Record<string, string[]> = {
  smileys: [
    '😀', '😃', '😄', '😁', '😆', '😅', '🤣', '😂',
    '🙂', '🙃', '😉', '😊', '😇', '🥰', '😍', '🤩',
    '😘', '😗', '😚', '😙', '🥲', '😋', '😛', '😜',
    '🤪', '😝', '🤑', '🤗', '🤭', '🤫', '🤔', '🤐',
    '🤨', '😐', '😑', '😶', '😏', '😒', '🙄', '😬',
    '🤥', '😌', '😔', '😪', '🤤', '😴', '😷', '🤒',
    '🤕', '🤢', '🤮', '🤧', '🥵', '🥶', '🥴', '😵',
    '🤯', '🤠', '🥳', '🥸', '😎', '🤓', '🧐', '😕',
  ],
  gestures: [
    '👍', '👎', '👌', '🤌', '🤏', '✌️', '🤞', '🤟',
    '🤘', '🤙', '👈', '👉', '👆', '👇', '☝️', '✋',
    '🤚', '🖐️', '🖖', '👋', '🤝', '👏', '🙌', '👐',
    '🤲', '🤜', '🤛', '✊', '👊', '🖕', '🙏', '💪',
  ],
  animals: [
    '🐱', '🐶', '🐭', '🐹', '🐰', '🦊', '🐻', '🐼',
    '🐨', '🐯', '🦁', '🐮', '🐷', '🐸', '🐵', '🐔',
    '🐧', '🐦', '🐤', '🦆', '🦅', '🦉', '🦇', '🐺',
    '🐗', '🐴', '🦄', '🐝', '🐛', '🦋', '🐌', '🐞',
  ],
  food: [
    '🍎', '🍐', '🍊', '🍋', '🍌', '🍉', '🍇', '🍓',
    '🫐', '🍈', '🍒', '🍑', '🥭', '🍍', '🥥', '🥝',
    '🍅', '🍆', '🥑', '🥦', '🥬', '🥒', '🌶️', '🫑',
    '🍔', '🍟', '🍕', '🌭', '🥪', '🌮', '🍜', '🍣',
  ],
  activities: [
    '⚽', '🏀', '🏈', '⚾', '🥎', '🎾', '🏐', '🏉',
    '🥏', '🎱', '🪀', '🏓', '🏸', '🏒', '🥊', '🥋',
    '🥅', '⛳', '⛸️', '🎣', '🤿', '🎿', '🛷', '🥌',
    '🎯', '🪁', '🎮', '🎲', '🧩', '🎭', '🎨', '🎬',
  ],
  objects: [
    '💡', '🔦', '🏮', '📱', '💻', '🖥️', '🖨️', '⌨️',
    '🖱️', '💾', '💿', '📷', '📹', '🎥', '📽️', '📺',
    '📻', '🎙️', '🎚️', '🎛️', '⏱️', '⏰', '🔔', '📢',
    '📣', '✉️', '📧', '📦', '📋', '📌', '📍', '🔑',
  ],
  symbols: [
    '❤️', '🧡', '💛', '💚', '💙', '💜', '🖤', '🤍',
    '🤎', '💔', '❣️', '💕', '💞', '💓', '💗', '💖',
    '💘', '💝', '✨', '⭐', '🌟', '💫', '🔥', '💯',
    '✅', '❌', '❓', '❗', '💬', '👁️‍🗨️', '🔴', '🟢',
  ],
}

const activeCategory = ref('smileys')

const currentEmojis = computed(() => emojiMap[activeCategory.value] || [])

const selectEmoji = (emoji: string) => {
  emit('select', emoji)
}
</script>

<style scoped>
.emoji-picker {
  width: 320px;
}
</style>
