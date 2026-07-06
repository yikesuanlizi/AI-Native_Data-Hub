import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref<boolean>(false)
  const aiModeEnabled = ref<boolean>(true)
  const currentDatasourceId = ref<number | null>(null)

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function toggleAiMode() {
    aiModeEnabled.value = !aiModeEnabled.value
    localStorage.setItem('aiModeEnabled', aiModeEnabled.value ? 'true' : 'false')
  }

  function initFromStorage() {
    const savedAiMode = localStorage.getItem('aiModeEnabled')
    if (savedAiMode !== null) {
      aiModeEnabled.value = savedAiMode === 'true'
    }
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
    currentDatasourceId,
    toggleSidebar,
    toggleAiMode,
    initFromStorage,
    setCurrentDatasource
  }
})
