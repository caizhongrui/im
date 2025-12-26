// 预设头像配置
export const PRESET_AVATAR_MAP: Record<string, { icon: string; gradient: string }> = {
  'preset:blue': { icon: '😊', gradient: 'linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%)' },
  'preset:green': { icon: '🌿', gradient: 'linear-gradient(135deg, #10b981 0%, #059669 100%)' },
  'preset:orange': { icon: '🌅', gradient: 'linear-gradient(135deg, #f97316 0%, #ea580c 100%)' },
  'preset:pink': { icon: '🌸', gradient: 'linear-gradient(135deg, #ec4899 0%, #db2777 100%)' },
  'preset:purple': { icon: '🔮', gradient: 'linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%)' },
  'preset:red': { icon: '❤️', gradient: 'linear-gradient(135deg, #ef4444 0%, #dc2626 100%)' },
  'preset:indigo': { icon: '🌌', gradient: 'linear-gradient(135deg, #6366f1 0%, #4f46e5 100%)' },
  'preset:cyan': { icon: '🐬', gradient: 'linear-gradient(135deg, #06b6d4 0%, #0891b2 100%)' },
  'preset:yellow': { icon: '🌻', gradient: 'linear-gradient(135deg, #eab308 0%, #ca8a04 100%)' },
  'preset:slate': { icon: '🪨', gradient: 'linear-gradient(135deg, #64748b 0%, #475569 100%)' },
  'preset:rose': { icon: '🌹', gradient: 'linear-gradient(135deg, #f43f5e 0%, #e11d48 100%)' },
  'preset:forest': { icon: '🌲', gradient: 'linear-gradient(135deg, #22c55e 0%, #16a34a 100%)' },
}

// 检查是否是预设头像
export const isPresetAvatar = (url: string | undefined | null): boolean => {
  return !!url && url.startsWith('preset:')
}

// 获取预设头像配置
export const getPresetAvatar = (url: string) => {
  return PRESET_AVATAR_MAP[url] || PRESET_AVATAR_MAP['preset:blue']
}
