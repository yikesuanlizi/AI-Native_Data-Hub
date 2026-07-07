import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/api/request'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref<boolean>(false)
  const aiModeEnabled = ref<boolean>(false)
  const aiEnabled = ref<boolean>(false)
  const agentReady = ref<boolean>(false)
  const currentDatasourceId = ref<number | null>(null)

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function toggleAiMode() {
    if (!aiEnabled.value) return
    aiModeEnabled.value = !aiModeEnabled.value
    localStorage.setItem('aiModeEnabled', aiModeEnabled.value ? 'true' : 'false')
  }

  function setAiModeEnabled(val: boolean) {
    if (!aiEnabled.value) {
      aiModeEnabled.value = false
      return
    }
    aiModeEnabled.value = val
    localStorage.setItem('aiModeEnabled', val ? 'true' : 'false')
  }

  async function fetchAiStatus() {
    try {
      const res: any = await request({ url: '/api/ai/strategy/status', method: 'get' })
      if (res.code === 200 && res.data) {
        aiEnabled.value = res.data.aiEnabled ?? false
        agentReady.value = res.data.agentReady ?? false
        // AI 模式开关跟随后端状态：后端未启用则强制关闭
        if (!aiEnabled.value) {
          aiModeEnabled.value = false
          localStorage.removeItem('aiModeEnabled')
        } else {
          // 后端启用时，读取用户上次选择
          const saved = localStorage.getItem('aiModeEnabled')
          aiModeEnabled.value = saved === null ? true : saved === 'true'
        }
      }
    } catch {
      aiEnabled.value = false
      agentReady.value = false
      aiModeEnabled.value = false
    }
  }

  function initFromStorage() {
    fetchAiStatus()
  }

  function setCurrentDatasource(id: number | null) {
    currentDatasourceId.value = id
    if (id) {
      localStorage.setItem('currentDatasourceId', String(id))
    } else {
      localStorage.removeItem('currentDatasourceId')
    }
  }

  return {
    sidebarCollapsed,
    aiModeEnabled,
    aiEnabled,
    agentReady,
    currentDatasourceId,
    toggleSidebar,
    toggleAiMode,
    setAiModeEnabled,
    fetchAiStatus,
    initFromStorage,
    setCurrentDatasource
  }
})
