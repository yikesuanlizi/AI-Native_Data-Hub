import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface Message {
  role: 'user' | 'assistant'
  content: string
  sources?: any[]
  time: string
}

export interface KnowledgeBase {
  id: number | string
  name: string
}

export const useChatStore = defineStore('chat', () => {
  const messages = ref<Message[]>([])
  const currentKbId = ref<number | string>(1)
  const isOpen = ref<boolean>(false)
  const knowledgeBaseList = ref<KnowledgeBase[]>([
    { id: 1, name: '企业数据资产知识库' },
    { id: 2, name: 'SQL语法知识库' },
    { id: 3, name: '产品文档知识库' }
  ])

  function togglePanel() {
    isOpen.value = !isOpen.value
  }

  function openPanel() {
    isOpen.value = true
  }

  function closePanel() {
    isOpen.value = false
  }

  function setCurrentKb(id: number | string) {
    currentKbId.value = id
  }

  function addMessage(msg: Message) {
    messages.value.push(msg)
  }

  function clearMessages() {
    messages.value = []
  }

  return {
    messages,
    currentKbId,
    isOpen,
    knowledgeBaseList,
    togglePanel,
    openPanel,
    closePanel,
    setCurrentKb,
    addMessage,
    clearMessages
  }
})
