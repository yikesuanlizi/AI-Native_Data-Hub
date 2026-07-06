<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElTree, type FormInstance } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  pageRoles,
  createRole,
  updateRole,
  deleteRole,
  getRolePermissions,
  updateRolePermissions,
  type SysRole,
  type RoleForm
} from '@/api/role'
import { getPermissionTree, type PermissionNode } from '@/api/permission'

const loading = ref(false)
const tableData = ref<SysRole[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '' })

// 新增 / 编辑弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const isEdit = ref(false)
const formRef = ref<FormInstance>()
const submitLoading = ref(false)
const form = reactive<RoleForm>({
  id: undefined,
  roleCode: '',
  roleName: '',
  description: '',
  status: 1
})

const rules = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

// 分配权限弹窗
const permDialogVisible = ref(false)
const currentRole = ref<SysRole | null>(null)
const permTree = ref<PermissionNode[]>([])
const treeRef = ref<InstanceType<typeof ElTree>>()
const permLoading = ref(false)

async function loadData() {
  loading.value = true
  try {
    const res = await pageRoles(query)
    if (res.code === 200 && res.data) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.current = 1
  loadData()
}

function handleReset() {
  query.keyword = ''
  query.current = 1
  loadData()
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增角色'
  Object.assign(form, {
    id: undefined,
    roleCode: '',
    roleName: '',
    description: '',
    status: 1
  })
  dialogVisible.value = true
}

function handleEdit(row: SysRole) {
  isEdit.value = true
  dialogTitle.value = '编辑角色'
  Object.assign(form, {
    id: row.id,
    roleCode: row.roleCode,
    roleName: row.roleName,
    description: row.description || '',
    status: row.status ?? 1
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (isEdit.value) {
        const res = await updateRole(form)
        if (res.code === 200) {
          ElMessage.success('更新成功')
          dialogVisible.value = false
          loadData()
        }
      } else {
        const res = await createRole(form)
        if (res.code === 200) {
          ElMessage.success('创建成功')
          dialogVisible.value = false
          loadData()
        }
      }
    } finally {
      submitLoading.value = false
    }
  })
}

async function handleDelete(row: SysRole) {
  try {
    await ElMessageBox.confirm(`确认删除角色 [${row.roleName}] 吗？`, '危险操作', {
      type: 'warning'
    })
    const res = await deleteRole(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  } catch {
    // 用户取消
  }
}

async function handleAssignPermissions(row: SysRole) {
  currentRole.value = row
  permDialogVisible.value = true
  if (permTree.value.length === 0) {
    try {
      const res = await getPermissionTree()
      if (res.code === 200) {
        permTree.value = res.data || []
      }
    } catch {
      // 忽略
    }
  }
  // 加载角色已有权限
  permLoading.value = true
  try {
    const res = await getRolePermissions(row.id)
    if (res.code === 200 && res.data && treeRef.value) {
      // 仅叶子节点设置为选中，父节点由 el-tree 自动半选
      treeRef.value.setCheckedKeys(res.data)
    }
  } finally {
    permLoading.value = false
  }
}

async function handleSavePermissions() {
  if (!treeRef.value || !currentRole.value) return
  const checkedKeys = treeRef.value.getCheckedKeys() as number[]
  const halfCheckedKeys = treeRef.value.getHalfCheckedKeys() as number[]
  const permissionIds = [...checkedKeys, ...halfCheckedKeys]
  try {
    const res = await updateRolePermissions(currentRole.value.id, permissionIds)
    if (res.code === 200) {
      ElMessage.success('权限保存成功')
      permDialogVisible.value = false
    }
  } catch {
    // 忽略
  }
}

onMounted(loadData)
</script>

<template>
  <div class="p-6">
    <el-card>
      <div class="flex justify-between items-center mb-4">
        <h2 class="text-xl font-semibold">角色管理</h2>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增角色</el-button>
      </div>

      <div class="flex gap-2 mb-4">
        <el-input
          v-model="query.keyword"
          placeholder="角色名称 / 编码"
          clearable
          style="width: 260px"
          @keyup.enter="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="roleCode" label="角色编码" min-width="140" />
        <el-table-column prop="roleName" label="角色名称" min-width="140" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" @click="handleAssignPermissions(row)">分配权限</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="flex justify-end mt-4">
        <el-pagination
          v-model:current-page="query.current"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" :disabled="isEdit" placeholder="如 ROLE_ADMIN" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="角色描述"
          />
        </el-form-item>
        <el-form-item v-if="isEdit" label="状态">
          <el-switch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="permDialogVisible"
      :title="`分配权限 - ${currentRole?.roleName || ''}`"
      width="560px"
    >
      <div v-loading="permLoading" style="min-height: 200px; max-height: 480px; overflow: auto">
        <el-tree
          ref="treeRef"
          :data="permTree"
          show-checkbox
          node-key="id"
          :props="{ label: 'name', children: 'children' }"
          default-expand-all
        />
        <el-empty v-if="permTree.length === 0 && !permLoading" description="暂无权限数据" />
      </div>
      <template #footer>
        <el-button @click="permDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePermissions">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped></style>
