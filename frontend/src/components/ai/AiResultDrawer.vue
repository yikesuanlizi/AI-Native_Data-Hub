<script setup lang="ts">
import { computed } from 'vue'

/**
 * AI 结果展示抽屉
 * - props: visible / title / content / loading
 * - 简化用 <pre> 渲染（保留换行 / 缩进，等宽字体）
 * - 通过 v-model:visible 双向绑定
 */
const props = withDefaults(
  defineProps<{
    visible: boolean
    title?: string
    content?: string
    loading?: boolean
  }>(),
  { title: 'AI 分析结果', content: '', loading: false }
)

const emit = defineEmits<{
  (e: 'update:visible', val: boolean): void
}>()

const innerVisible = computed({
  get: () => props.visible,
  set: (v: boolean) => emit('update:visible', v)
})
</script>

<template>
  <el-drawer
    v-model="innerVisible"
    :title="title"
    direction="rtl"
    size="480px"
  >
    <div v-loading="loading" class="p-2 h-full overflow-auto">
      <pre
        v-if="content"
        class="ai-content whitespace-pre-wrap break-words text-sm leading-relaxed font-mono text-gray-800 bg-gray-50 p-3 rounded"
      >{{ content }}</pre>
      <el-empty v-else description="暂无内容" />
    </div>
  </el-drawer>
</template>

<style scoped>
.ai-content {
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
