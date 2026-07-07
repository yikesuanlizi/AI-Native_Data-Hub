/** @type {import('tailwindcss').Config} */
export default {
  // 关闭 preflight，避免 Tailwind 基础重置样式覆盖 Element Plus 的默认样式
  // 这样 EP 的按钮、输入框、表格等组件不会出现边框/字号被重置的问题
  corePlugins: {
    preflight: false
  },
  content: ['./index.html', './src/**/*.{vue,js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        // 数据中台专业配色：深海蓝体系
        primary: {
          DEFAULT: '#0284c7',
          light: '#0ea5e9',
          dark: '#0369a1',
          darker: '#075985'
        },
        // AI 强调色：青色，区别于主色
        accent: {
          DEFAULT: '#0891b2',
          light: '#06b6d4',
          dark: '#0e7490'
        }
      }
    }
  },
  plugins: []
}
