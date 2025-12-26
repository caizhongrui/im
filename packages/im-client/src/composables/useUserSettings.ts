import { ref, computed, watch } from 'vue'
import { userApi } from '@im/shared/api'
import { useUserStore } from '@im/shared/stores'
import type { UserSettings, DisplayMode, ThemeMode } from '@im/shared/types'
import { DEFAULT_USER_SETTINGS } from '@im/shared/types'

// 全局设置状态
const settings = ref<UserSettings>({ ...DEFAULT_USER_SETTINGS })
const isLoaded = ref(false)
const isSaving = ref(false)

// 预设主题色（用于快速选择）
export const PRESET_COLORS = [
  { name: '天空蓝', color: '#3b82f6' },
  { name: '优雅紫', color: '#8b5cf6' },
  { name: '生机绿', color: '#22c55e' },
  { name: '活力橙', color: '#f97316' },
  { name: '浪漫粉', color: '#ec4899' },
  { name: '热情红', color: '#ef4444' },
  { name: '青色', color: '#06b6d4' },
  { name: '靛蓝', color: '#6366f1' },
]

// 颜色工具函数
const hexToHsl = (hex: string): [number, number, number] => {
  const result = /^#?([a-f\d]{2})([a-f\d]{2})([a-f\d]{2})$/i.exec(hex)
  if (!result) return [0, 0, 50]

  let r = parseInt(result[1], 16) / 255
  let g = parseInt(result[2], 16) / 255
  let b = parseInt(result[3], 16) / 255

  const max = Math.max(r, g, b)
  const min = Math.min(r, g, b)
  let h = 0, s = 0
  const l = (max + min) / 2

  if (max !== min) {
    const d = max - min
    s = l > 0.5 ? d / (2 - max - min) : d / (max + min)
    switch (max) {
      case r: h = ((g - b) / d + (g < b ? 6 : 0)) / 6; break
      case g: h = ((b - r) / d + 2) / 6; break
      case b: h = ((r - g) / d + 4) / 6; break
    }
  }

  return [h * 360, s * 100, l * 100]
}

const hslToHex = (h: number, s: number, l: number): string => {
  s /= 100
  l /= 100
  const a = s * Math.min(l, 1 - l)
  const f = (n: number) => {
    const k = (n + h / 30) % 12
    const color = l - a * Math.max(Math.min(k - 3, 9 - k, 1), -1)
    return Math.round(255 * color).toString(16).padStart(2, '0')
  }
  return `#${f(0)}${f(8)}${f(4)}`
}

// 生成浅色和深色变体
const generateColorVariants = (hex: string) => {
  const [h, s, l] = hexToHsl(hex)
  return {
    primary: hex,
    primaryLight: hslToHex(h, Math.min(s + 10, 100), Math.min(l + 12, 85)),
    primaryDark: hslToHex(h, Math.min(s + 5, 100), Math.max(l - 10, 25)),
  }
}

// 显示模式配置
export const DISPLAY_MODES = {
  normal: {
    name: '正常',
    description: '标准显示，完整信息',
  },
  compact: {
    name: '精简',
    description: '紧凑布局，显示更多会话',
  },
  minimal: {
    name: '极简',
    description: '最小化布局，最大化信息密度',
  },
} as const

// 旧主题名到新颜色的映射（用于迁移）
const LEGACY_THEME_MAP: Record<string, string> = {
  blue: '#3b82f6',
  purple: '#8b5cf6',
  green: '#22c55e',
  orange: '#f97316',
  pink: '#ec4899',
  red: '#ef4444',
  cyan: '#06b6d4',
  indigo: '#6366f1',
}

// 验证是否为有效的 hex 颜色
const isValidHex = (color: string): boolean => {
  return /^#[0-9A-Fa-f]{6}$/.test(color)
}

// 应用主题色（支持任意 hex 颜色）
const applyTheme = (theme: string) => {
  // 兼容旧的主题名，转换为 hex 颜色
  let hexColor = theme
  if (!isValidHex(theme)) {
    hexColor = LEGACY_THEME_MAP[theme] || '#3b82f6'
  }

  const color = generateColorVariants(hexColor)
  const root = document.documentElement

  root.style.setProperty('--color-primary', color.primary)
  root.style.setProperty('--color-primary-light', color.primaryLight)
  root.style.setProperty('--color-primary-dark', color.primaryDark)

  // 更新 Tailwind 的 primary 颜色
  root.style.setProperty('--tw-primary-500', color.primary)
  root.style.setProperty('--tw-primary-400', color.primaryLight)
  root.style.setProperty('--tw-primary-600', color.primaryDark)
}

// 主题模式配置
export const THEME_MODES = {
  light: {
    name: '浅色',
    icon: '☀️',
  },
  dark: {
    name: '深色',
    icon: '🌙',
  },
  system: {
    name: '跟随系统',
    icon: '💻',
  },
} as const

// 系统主题媒体查询
let systemThemeMediaQuery: MediaQueryList | null = null
let systemThemeListener: ((e: MediaQueryListEvent) => void) | null = null

// 获取系统是否为深色模式
const getSystemDarkMode = (): boolean => {
  return window.matchMedia('(prefers-color-scheme: dark)').matches
}

// 应用深色模式到 DOM
const setDarkClass = (isDark: boolean) => {
  if (isDark) {
    document.documentElement.classList.add('dark')
  } else {
    document.documentElement.classList.remove('dark')
  }
}

// 应用主题模式
const applyThemeMode = (themeMode: ThemeMode) => {
  // 清除之前的系统主题监听器
  if (systemThemeMediaQuery && systemThemeListener) {
    systemThemeMediaQuery.removeEventListener('change', systemThemeListener)
    systemThemeListener = null
  }

  if (themeMode === 'system') {
    // 跟随系统：先应用当前系统主题，然后监听变化
    setDarkClass(getSystemDarkMode())

    // 添加系统主题变化监听
    systemThemeMediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
    systemThemeListener = (e: MediaQueryListEvent) => {
      // 只有当前模式是 system 时才响应
      if (settings.value.themeMode === 'system') {
        setDarkClass(e.matches)
      }
    }
    systemThemeMediaQuery.addEventListener('change', systemThemeListener)
  } else {
    // 手动模式：直接设置
    setDarkClass(themeMode === 'dark')
  }
}

// 应用显示模式
const applyDisplayMode = (displayMode: DisplayMode) => {
  const body = document.body
  // 移除所有显示模式类
  body.classList.remove('display-normal', 'display-compact', 'display-minimal')
  // 添加当前模式类
  body.classList.add(`display-${displayMode}`)
}

// 应用所有设置
const applySettings = (s: UserSettings) => {
  applyTheme(s.theme)
  applyThemeMode(s.themeMode)
  applyDisplayMode(s.displayMode)
}

// 保存设置到服务器（防抖）
let saveTimer: ReturnType<typeof setTimeout> | null = null
const saveToServer = async () => {
  if (saveTimer) {
    clearTimeout(saveTimer)
  }

  saveTimer = setTimeout(async () => {
    const userStore = useUserStore()
    if (!userStore.isLoggedIn) return

    isSaving.value = true
    try {
      await userApi.updateSettings(JSON.stringify(settings.value))
      console.log('[Settings] Saved to server')
    } catch (error) {
      console.error('[Settings] Failed to save:', error)
    } finally {
      isSaving.value = false
    }
  }, 500)
}

export function useUserSettings() {
  const userStore = useUserStore()

  // 迁移旧设置到新格式
  const migrateSettings = (parsed: any): Partial<UserSettings> => {
    // 迁移旧的 compactMode 到 displayMode
    if ('compactMode' in parsed && !('displayMode' in parsed)) {
      parsed.displayMode = parsed.compactMode ? 'compact' : 'normal'
      delete parsed.compactMode
    }
    // 迁移旧的 darkMode (boolean) 到 themeMode
    if ('darkMode' in parsed && !('themeMode' in parsed)) {
      parsed.themeMode = parsed.darkMode ? 'dark' : 'light'
      delete parsed.darkMode
    }
    return parsed
  }

  // 从服务器加载设置
  const loadSettings = async () => {
    if (!userStore.isLoggedIn) return

    try {
      // 优先使用用户信息中的设置
      const userSettings = userStore.user?.settings
      if (userSettings) {
        const parsed = migrateSettings(JSON.parse(userSettings))
        settings.value = { ...DEFAULT_USER_SETTINGS, ...parsed }
      } else {
        // 尝试从 API 获取
        const data = await userApi.getSettings()
        if (data) {
          const parsed = migrateSettings(JSON.parse(data))
          settings.value = { ...DEFAULT_USER_SETTINGS, ...parsed }
        }
      }
      applySettings(settings.value)
      isLoaded.value = true
      console.log('[Settings] Loaded:', settings.value)
    } catch (error) {
      console.error('[Settings] Failed to load:', error)
      // 使用默认设置
      settings.value = { ...DEFAULT_USER_SETTINGS }
      applySettings(settings.value)
      isLoaded.value = true
    }
  }

  // 更新单个设置
  const updateSetting = <K extends keyof UserSettings>(key: K, value: UserSettings[K]) => {
    settings.value[key] = value

    // 立即应用UI变化
    if (key === 'theme') {
      applyTheme(value as string)
    } else if (key === 'themeMode') {
      applyThemeMode(value as ThemeMode)
    } else if (key === 'displayMode') {
      applyDisplayMode(value as DisplayMode)
    }

    // 保存到服务器
    saveToServer()
  }

  // 批量更新设置
  const updateSettings = (updates: Partial<UserSettings>) => {
    settings.value = { ...settings.value, ...updates }
    applySettings(settings.value)
    saveToServer()
  }

  // 重置设置
  const resetSettings = () => {
    settings.value = { ...DEFAULT_USER_SETTINGS }
    applySettings(settings.value)
    saveToServer()
  }

  // 计算属性
  const theme = computed(() => settings.value.theme)
  const themeMode = computed(() => settings.value.themeMode)
  const displayMode = computed(() => settings.value.displayMode)
  const notification = computed(() => settings.value.notification)
  const sound = computed(() => settings.value.sound)

  // 当前是否为深色模式（考虑跟随系统的情况）
  const isDarkMode = computed(() => {
    if (settings.value.themeMode === 'system') {
      return getSystemDarkMode()
    }
    return settings.value.themeMode === 'dark'
  })

  // 便捷判断方法
  const isCompact = computed(() => settings.value.displayMode === 'compact' || settings.value.displayMode === 'minimal')
  const isMinimal = computed(() => settings.value.displayMode === 'minimal')

  return {
    settings,
    isLoaded,
    isSaving,
    theme,
    themeMode,
    isDarkMode,
    displayMode,
    isCompact,
    isMinimal,
    notification,
    sound,
    loadSettings,
    updateSetting,
    updateSettings,
    resetSettings,
    PRESET_COLORS,
    DISPLAY_MODES,
    THEME_MODES,
  }
}
