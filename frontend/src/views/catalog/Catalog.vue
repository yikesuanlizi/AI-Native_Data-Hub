<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">数据目录</h2>
      <div class="header-actions">
        <el-button type="success" :icon="PriceTag" @click="tagDialogVisible = true">
          标签管理
        </el-button>
        <el-button type="primary" :icon="Plus" @click="handleAdd">
          新增资产
        </el-button>
      </div>
    </div>

    <div class="catalog-layout">
      <!-- 左侧分类树 -->
      <div class="category-panel card-wrapper">
        <div class="filter-bar">
          <el-input
            v-model="categoryFilter"
            placeholder="搜索分类"
            clearable
            :prefix-icon="Search"
            size="small"
          />
        </div>
        <el-tree
          ref="treeRef"
          :data="categoryTree"
          :props="{ label: 'categoryName', children: 'children' }"
          node-key="id"
          :filter-node-method="filterCategoryNode"
          highlight-current
          default-expand-all
          @node-click="handleCategoryClick"
        >
          <template #default="{ node, data }">
            <span class="tree-node">
              <span>{{ node.label }}</span>
              <span class="tree-count">({{ data.assetCount || 0 }})</span>
            </span>
          </template>
        </el-tree>
      </div>

      <!-- 右侧资产表格 -->
      <div class="asset-panel card-wrapper">
        <div class="filter-bar">
          <el-input
            v-model="assetQuery.keyword"
            placeholder="搜索资产名称 / 表名"
            clearable
            :prefix-icon="Search"
            style="width: 240px"
            @keyup.enter="fetchAssets"
          />
          <el-select v-model="assetQuery.assetType" placeholder="资产类型" clearable style="width: 140px">
            <el-option label="表" value="table" />
            <el-option label="字段" value="field" />
            <el-option label="API" value="api" />
            <el-option label="指标" value="metric" />
          </el-select>
          <el-select v-model="assetQuery.tagId" placeholder="标签" clearable style="width: 140px">
            <el-option
              v-for="t in tagList"
              :key="t.id"
              :label="t.tagName"
              :value="t.id"
            />
          </el-select>
          <el-button type="primary" :icon="Search" @click="fetchAssets">查询</el-button>
          <el-button :icon="Refresh" @click="resetAssetQuery">重置</el-button>
        </div>

        <el-table :data="assetList" v-loading="assetLoading" stripe>
          <el-table-column prop="assetName" label="资产名称" min-width="160" />
          <el-table-column prop="assetType" label="类型" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="getAssetTypeColor(row.assetType)">
                {{ getAssetTypeLabel(row.assetType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="tableName" label="物理表名" min-width="160" />
          <el-table-column prop="categoryName" label="所属分类" width="140" />
          <el-table-column prop="owner" label="负责人" width="120" />
          <el-table-column label="标签" min-width="180">
            <template #default="{ row }">
              <el-tag
                v-for="(t, idx) in getTagList(row)"
                :key="idx"
                size="small"
                style="margin-right: 4px"
              >
                {{ t }}
              </el-tag>
              <span v-if="getTagList(row).length === 0" class="text-muted">—</span>
            </template>
          </el-table-column>
          <el-table-column prop="updateTime" label="更新时间" width="180" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
              <el-button type="success" link size="small" @click="handleBindTag(row)">打标</el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="assetQuery.pageNum"
            v-model:page-size="assetQuery.pageSize"
            :total="assetTotal"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchAssets"
            @current-change="fetchAssets"
          />
        </div>
      </div>
    </div>

    <!-- 资产弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="640px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="资产名称" prop="assetName">
          <el-input v-model="form.assetName" placeholder="请输入资产名称" />
        </el-form-item>
        <el-form-item label="资产类型" prop="assetType">
          <el-select v-model="form.assetType" placeholder="请选择" style="width: 100%">
            <el-option label="表" value="table" />
            <el-option label="字段" value="field" />
            <el-option label="API" value="api" />
            <el-option label="指标" value="metric" />
          </el-select>
        </el-form-item>
        <el-form-item label="物理表名" prop="tableName">
          <el-input v-model="form.tableName" placeholder="如: ods_user_log" />
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
          <el-tree-select
            v-model="form.categoryId"
            :data="categoryTree"
            :props="{ label: 'categoryName', children: 'children' }"
            node-key="id"
            placeholder="请选择分类"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.owner" placeholder="负责人姓名" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 标签管理弹窗 -->
    <el-dialog v-model="tagDialogVisible" title="标签管理" width="640px" destroy-on-close>
      <div class="filter-bar">
        <el-input
          v-model="tagForm.tagName"
          placeholder="新标签名称"
          style="width: 200px"
          @keyup.enter="handleCreateTag"
        />
        <el-button type="primary" :icon="Plus" @click="handleCreateTag">新增</el-button>
      </div>
      <el-table :data="tagList" v-loading="tagLoading" stripe>
        <el-table-column prop="tagName" label="标签名称" min-width="160" />
        <el-table-column prop="assetCount" label="资产数" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link size="small" @click="handleDeleteTag(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 资产打标弹窗 -->
    <el-dialog v-model="bindTagDialogVisible" title="资产打标" width="480px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="资产名称">
          <span>{{ currentAsset?.assetName }}</span>
        </el-form-item>
        <el-form-item label="选择标签">
          <el-select
            v-model="selectedTagIds"
            multiple
            filterable
            placeholder="请选择标签"
            style="width: 100%"
          >
            <el-option
              v-for="t in tagList"
              :key="t.id"
              :label="t.tagName"
              :value="t.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bindTagDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitBindTag">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Plus, Search, Refresh, PriceTag } from '@element-plus/icons-vue'
import {
  pageCatalogAssets,
  getCatalogAssetDetail,
  createCatalogAsset,
  updateCatalogAsset,
  deleteCatalogAsset,
  listCatalogCategories,
  pageCatalogTags,
  createCatalogTag,
  deleteCatalogTag,
  bindAssetTags
} from '@/api/catalog'

// ============ 分类树 ============
const treeRef = ref()
const categoryTree = ref<any[]>([])
const categoryFilter = ref('')

watch(categoryFilter, (val) => {
  treeRef.value?.filter(val)
})

function filterCategoryNode(value: string, data: any) {
  if (!value) return true
  return data.categoryName?.includes(value)
}

async function fetchCategories() {
  try {
    const res: any = await listCatalogCategories()
    if (res.code === 200 && res.data) {
      categoryTree.value = res.data || []
    }
  } catch (e) {
    // handled by interceptor
  }
}

function handleCategoryClick(data: any) {
  assetQuery.categoryId = data.id
  assetQuery.pageNum = 1
  fetchAssets()
}

// ============ 资产列表 ============
const assetLoading = ref(false)
const assetList = ref<any[]>([])
const assetTotal = ref(0)

const assetQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  assetType: '',
  tagId: '' as number | string,
  categoryId: '' as number | string
})

async function fetchAssets() {
  assetLoading.value = true
  try {
    const res: any = await pageCatalogAssets(assetQuery)
    if (res.code === 200 && res.data) {
      assetList.value = res.data.records || []
      assetTotal.value = res.data.total || 0
    }
  } finally {
    assetLoading.value = false
  }
}

function resetAssetQuery() {
  assetQuery.keyword = ''
  assetQuery.assetType = ''
  assetQuery.tagId = ''
  assetQuery.categoryId = ''
  assetQuery.pageNum = 1
  treeRef.value?.setCurrentKey(null)
  fetchAssets()
}

function getAssetTypeLabel(type: string) {
  const map: Record<string, string> = { table: '表', field: '字段', api: 'API', metric: '指标' }
  return map[type?.toLowerCase()] || type
}

function getAssetTypeColor(type: string) {
  const map: Record<string, string> = { table: 'primary', field: 'success', api: 'warning', metric: 'danger' }
  return map[type?.toLowerCase()] || ''
}

function getTagList(row: any): string[] {
  if (!row) return []
  if (Array.isArray(row.tags)) {
    return row.tags.map((t: any) => typeof t === 'string' ? t : t.tagName || t.name || '')
  }
  if (typeof row.tags === 'string' && row.tags.trim()) {
    return row.tags.split(',').map((t: string) => t.trim()).filter(Boolean)
  }
  if (Array.isArray(row.tagList)) {
    return row.tagList.map((t: any) => t.tagName || t.name || '')
  }
  return []
}

// ============ 资产弹窗 ============
const dialogVisible = ref(false)
const dialogTitle = ref('新增资产')
const formRef = ref<FormInstance>()
const isEdit = ref(false)

const form = reactive({
  id: null as number | null,
  assetName: '',
  assetType: 'table',
  tableName: '',
  categoryId: '' as number | string,
  owner: '',
  description: ''
})

const formRules = {
  assetName: [{ required: true, message: '请输入资产名称', trigger: 'blur' }],
  assetType: [{ required: true, message: '请选择资产类型', trigger: 'change' }],
  tableName: [{ required: true, message: '请输入物理表名', trigger: 'blur' }]
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增资产'
  Object.assign(form, {
    id: null,
    assetName: '',
    assetType: 'table',
    tableName: '',
    categoryId: assetQuery.categoryId || '',
    owner: '',
    description: ''
  })
  dialogVisible.value = true
}

async function handleEdit(row: any) {
  isEdit.value = true
  dialogTitle.value = '编辑资产'
  try {
    const res: any = await getCatalogAssetDetail(row.id)
    if (res.code === 200 && res.data) {
      Object.assign(form, {
        id: res.data.id,
        assetName: res.data.assetName,
        assetType: res.data.assetType,
        tableName: res.data.tableName,
        categoryId: res.data.categoryId,
        owner: res.data.owner || '',
        description: res.data.description || ''
      })
    }
  } catch (e) {
    Object.assign(form, row)
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        const res: any = await updateCatalogAsset(form)
        if (res.code === 200) {
          ElMessage.success('更新成功')
          dialogVisible.value = false
          fetchAssets()
        }
      } else {
        const res: any = await createCatalogAsset(form)
        if (res.code === 200) {
          ElMessage.success('创建成功')
          dialogVisible.value = false
          fetchAssets()
        }
      }
    } catch (e) {
      // handled by interceptor
    }
  })
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除资产 "${row.assetName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res: any = await deleteCatalogAsset(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchAssets()
    }
  } catch {
    // cancelled
  }
}

// ============ 标签管理 ============
const tagDialogVisible = ref(false)
const tagLoading = ref(false)
const tagList = ref<any[]>([])
const tagForm = reactive({ tagName: '' })

async function fetchTags() {
  tagLoading.value = true
  try {
    const res: any = await pageCatalogTags({ pageNum: 1, pageSize: 200 })
    if (res.code === 200 && res.data) {
      tagList.value = res.data.records || res.data || []
    }
  } finally {
    tagLoading.value = false
  }
}

async function handleCreateTag() {
  if (!tagForm.tagName.trim()) {
    ElMessage.warning('请输入标签名称')
    return
  }
  try {
    const res: any = await createCatalogTag({ tagName: tagForm.tagName })
    if (res.code === 200) {
      ElMessage.success('创建成功')
      tagForm.tagName = ''
      fetchTags()
    }
  } catch (e) {
    // handled by interceptor
  }
}

async function handleDeleteTag(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除标签 "${row.tagName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res: any = await deleteCatalogTag(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchTags()
    }
  } catch {
    // cancelled
  }
}

// ============ 资产打标 ============
const bindTagDialogVisible = ref(false)
const currentAsset = ref<any>(null)
const selectedTagIds = ref<number[]>([])

function handleBindTag(row: any) {
  currentAsset.value = row
  selectedTagIds.value = (row.tags || []).map((t: any) => t.id)
  bindTagDialogVisible.value = true
}

async function handleSubmitBindTag() {
  if (!currentAsset.value) return
  try {
    const res: any = await bindAssetTags({
      assetId: currentAsset.value.id,
      tagIds: selectedTagIds.value
    })
    if (res.code === 200) {
      ElMessage.success('打标成功')
      bindTagDialogVisible.value = false
      fetchAssets()
    }
  } catch (e) {
    // handled by interceptor
  }
}

onMounted(() => {
  fetchCategories()
  fetchTags()
  fetchAssets()
})
</script>

<style scoped>
.catalog-layout {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}
.category-panel {
  flex: 0 0 260px;
  width: 260px;
  max-height: 600px;
  overflow: auto;
}
.asset-panel {
  flex: 1;
  min-width: 0;
}
.header-actions {
  display: flex;
  gap: 8px;
}
.tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding-right: 8px;
}
.tree-count {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
.text-muted {
  color: var(--el-text-color-secondary);
}
</style>
