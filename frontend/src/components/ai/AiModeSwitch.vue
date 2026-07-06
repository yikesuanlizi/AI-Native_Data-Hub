<script setup lang="ts">
import { useAppStore } from '@/stores/app'

const appStore = useAppStore()
</script>

<template>
  <div class="flex items-center gap-2">
    <el-switch v-model="appStore.aiMode" />
    <span class="text-sm text-gray-600">AI 模式</span>
  </div>
</template>

<style scoped></style>
