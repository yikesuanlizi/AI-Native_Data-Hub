import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/api/request'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref<boolean>(false)
  const aiModeEnabled = ref<boolean>(true)
  const aiEnabled = ref<boolean>(false)
  const agentReady = ref<boolean>(false)
  const currentDatasourceId = ref<number | null>(null)

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function toggleAiMode() {
    aiModeEnabled.value = !aiModeEnabled.value
    localStorage.setItem('aiModeEnabled', aiModeEnabled.value ? 'true' : 'false')
  }

  function setAiModeEnabled(val: boolean) {
    aiModeEnabled.value = val
    localStorage.setItem('aiModeEnabled', val ? 'true' : 'false')
  }

  async function fetchAiStatus() {
    try {
      const res: any = await request({ url: '/api/ai/strategy/status', method: 'get' })
      if (res.code === 200 && res.data) {
        aiEnabled.value = res.data.aiEnabled ?? false
        agentReady.value = res.data.agentReady ?? false
      }
    } catch {
      aiEnabled.value = false
      agentReady.value = false
    }
  }

  function initFromStorage() {
    const savedAiMode = localStorage.getItem('aiModeEnabled')
    if (savedAiMode !== null) {
      aiModeEnabled.value = savedAiMode === 'true'
    }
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
