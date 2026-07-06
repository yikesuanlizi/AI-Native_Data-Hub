<script setup lang="ts">
/**
 * 通用分页组件
 * - props: current / size / total
 * - emit change({ current, size })，由父组件统一拉取数据
 */
const props = withDefaults(
  defineProps<{
    current: number
    total: number
    size?: number
  }>(),
  { size: 10 }
)

const emit = defineEmits<{
  (e: 'change', payload: { current: number; size: number }): void
}>()

function handleSizeChange(size: number) {
  emit('change', { current: 1, size })
}

function handleCurrentChange(current: number) {
  emit('change', { current, size: props.size })
}
</script>

<template>
  <div class="flex justify-end mt-4">
    <el-pagination
      :current-page="current"
      :page-size="size"
      :total="total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<style scoped></style>
