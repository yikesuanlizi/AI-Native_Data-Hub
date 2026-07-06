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
        // 与 Element Plus 默认主题色对齐
        primary: {
          DEFAULT: '#409eff',
          light: '#79bbff',
          dark: '#337ecc',
          darker: '#2a6db5'
        }
      }
    }
  },
  plugins: []
}
