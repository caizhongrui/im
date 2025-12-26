/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        // HuLa 风格主色调
        primary: {
          50: '#f0f7ff',
          100: '#e0efff',
          200: '#b9dfff',
          300: '#7cc4ff',
          400: '#36a5ff',
          500: '#0b88f5',
          600: '#006bd4',
          700: '#0055ab',
          800: '#00478d',
          900: '#003b74',
        },
        // 侧边栏深色
        sidebar: {
          DEFAULT: '#2b2b2b',
          light: '#3a3a3a',
          dark: '#1e1e1e',
        },
        // 会话列表背景
        panel: {
          DEFAULT: '#f5f5f5',
          dark: '#2d2d2d',
        },
        // 聊天区域背景
        chat: {
          DEFAULT: '#eaeaea',
          dark: '#1a1a1a',
        },
        // 消息气泡颜色
        bubble: {
          self: '#0b88f5',
          other: '#ffffff',
          'other-dark': '#3a3a3a',
        },
        // 成功/警告/危险色
        success: '#52c41a',
        warning: '#faad14',
        danger: '#ff4d4f',
        // 文字颜色
        text: {
          primary: '#1f1f1f',
          secondary: '#8c8c8c',
          muted: '#bfbfbf',
          'primary-dark': '#ffffff',
          'secondary-dark': '#a0a0a0',
        },
        // 边框颜色
        border: {
          DEFAULT: '#e8e8e8',
          dark: '#404040',
        },
      },
      boxShadow: {
        'soft': '0 2px 8px rgba(0, 0, 0, 0.08)',
        'card': '0 1px 3px rgba(0, 0, 0, 0.1)',
        'dropdown': '0 4px 12px rgba(0, 0, 0, 0.15)',
      },
      animation: {
        'fade-in': 'fadeIn 0.2s ease-out',
        'slide-up': 'slideUp 0.3s ease-out',
        'slide-right': 'slideRight 0.3s ease-out',
        'pulse-soft': 'pulseSoft 2s ease-in-out infinite',
      },
      keyframes: {
        fadeIn: {
          '0%': { opacity: '0' },
          '100%': { opacity: '1' },
        },
        slideUp: {
          '0%': { opacity: '0', transform: 'translateY(10px)' },
          '100%': { opacity: '1', transform: 'translateY(0)' },
        },
        slideRight: {
          '0%': { opacity: '0', transform: 'translateX(-10px)' },
          '100%': { opacity: '1', transform: 'translateX(0)' },
        },
        pulseSoft: {
          '0%, 100%': { opacity: '1' },
          '50%': { opacity: '0.6' },
        },
      },
      transitionTimingFunction: {
        'bounce-in': 'cubic-bezier(0.68, -0.55, 0.265, 1.55)',
      },
    },
  },
  plugins: [],
}
