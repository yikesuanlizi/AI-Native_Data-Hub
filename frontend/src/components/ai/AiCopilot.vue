<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const visible = ref(false)
const input = ref('')

function open() {
  visible.value = true
}

function handleSend() {
  if (!input.value.trim()) {
    ElMessage.warning('请输入问题')
    return
  }
  // 占位：实际调用 /ai/chat 接口
  ElMessage.info('AI 助手功能即将上线')
  input.value = ''
}

// 暴露 open 方法给父组件调用
defineExpose({ open })
</script>

<template>
  <el-drawer v-model="visible" title="AI 助手" direction="rtl" size="400px">
    <div class="flex flex-col h-full">
      <div class="flex-1 overflow-auto p-2">
        <el-empty description="开始与 AI 助手对话" />
      </div>
      <div class="flex gap-2 p-2 border-t border-gray-200">
        <el-input
          v-model="input"
          placeholder="输入问题..."
          @keyup.enter="handleSend"
        />
        <el-button type="primary" @click="handleSend">发送</el-button>
      </div>
    </div>
  </el-drawer>
</template>

<style scoped></style>
