<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  pageTenants,
  createTenant,
  updateTenant,
  deleteTenant,
  type SysTenant,
  type TenantForm
} from '@/api/tenant'

const loading = ref(false)
const tableData = ref<SysTenant[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '' })

// 新增 / 编辑弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增租户')
const isEdit = ref(false)
const formRef = ref<FormInstance>()
const submitLoading = ref(false)
const form = reactive<TenantForm>({
  id: undefined,
  tenantCode: '',
  tenantName: '',
  contact: '',
  phone: '',
  email: '',
  quotaUser: 100,
  quotaDatasource: 10,
  expireTime: '',
  status: 1
})

const rules = {
  tenantCode: [{ required: true, message: '请输入租户编码', trigger: 'blur' }],
  tenantName: [{ required: true, message: '请输入租户名称', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await pageTenants(query)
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
  dialogTitle.value = '新增租户'
  Object.assign(form, {
    id: undefined,
    tenantCode: '',
    tenantName: '',
    contact: '',
    phone: '',
    email: '',
    quotaUser: 100,
    quotaDatasource: 10,
    expireTime: '',
    status: 1
  })
  dialogVisible.value = true
}

function handleEdit(row: SysTenant) {
  isEdit.value = true
  dialogTitle.value = '编辑租户'
  Object.assign(form, {
    id: row.id,
    tenantCode: row.tenantCode,
    tenantName: row.tenantName,
    contact: row.contact || '',
    phone: row.phone || '',
    email: row.email || '',
    quotaUser: row.quotaUser,
    quotaDatasource: row.quotaDatasource,
    expireTime: row.expireTime || '',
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
        const res = await updateTenant(form)
        if (res.code === 200) {
          ElMessage.success('更新成功')
          dialogVisible.value = false
          loadData()
        }
      } else {
        const res = await createTenant(form)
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

async function handleDelete(row: SysTenant) {
  try {
    await ElMessageBox.confirm(`确认删除租户 [${row.tenantName}] 吗？`, '危险操作', {
      type: 'warning'
    })
    const res = await deleteTenant(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  } catch {
    // 用户取消
  }
}

/** 配额进度条百分比 */
function userPercent(row: SysTenant) {
  if (!row.quotaUser) return 0
  return Math.min(100, Math.round(((row.usedUser || 0) / row.quotaUser) * 100))
}

function dsPercent(row: SysTenant) {
  if (!row.quotaDatasource) return 0
  return Math.min(100, Math.round(((row.usedDatasource || 0) / row.quotaDatasource) * 100))
}

onMounted(loadData)
</script>

<template>
  <div class="p-6">
    <el-card>
      <div class="flex justify-between items-center mb-4">
        <h2 class="text-xl font-semibold">租户管理</h2>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增租户</el-button>
      </div>

      <div class="flex gap-2 mb-4">
        <el-input
          v-model="query.keyword"
          placeholder="租户名称 / 编码"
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
        <el-table-column prop="tenantCode" label="租户编码" min-width="120" />
        <el-table-column prop="tenantName" label="租户名称" min-width="160" />
        <el-table-column prop="contact" label="联系人" min-width="100" />
        <el-table-column prop="phone" label="手机" min-width="120" />
        <el-table-column label="用户配额" min-width="180">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <el-progress
                :percentage="userPercent(row)"
                :status="userPercent(row) >= 90 ? 'exception' : ''"
                style="flex: 1"
              />
              <span class="text-xs text-gray-500">
                {{ row.usedUser || 0 }} / {{ row.quotaUser || 0 }}
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="数据源配额" min-width="180">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <el-progress
                :percentage="dsPercent(row)"
                :status="dsPercent(row) >= 90 ? 'exception' : ''"
                style="flex: 1"
              />
              <span class="text-xs text-gray-500">
                {{ row.usedDatasource || 0 }} / {{ row.quotaDatasource || 0 }}
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="expireTime" label="到期时间" min-width="160" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="租户编码" prop="tenantCode">
          <el-input v-model="form.tenantCode" :disabled="isEdit" placeholder="如 tenant_001" />
        </el-form-item>
        <el-form-item label="租户名称" prop="tenantName">
          <el-input v-model="form.tenantName" placeholder="请输入租户名称" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contact" placeholder="联系人姓名" />
        </el-form-item>
        <el-form-item label="手机">
          <el-input v-model="form.phone" placeholder="联系人手机" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="联系人邮箱" />
        </el-form-item>
        <el-form-item label="用户配额">
          <el-input-number v-model="form.quotaUser" :min="0" :max="100000" />
        </el-form-item>
        <el-form-item label="数据源配额">
          <el-input-number v-model="form.quotaDatasource" :min="0" :max="10000" />
        </el-form-item>
        <el-form-item label="到期时间">
          <el-date-picker
            v-model="form.expireTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择到期时间"
            style="width: 100%"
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
  </div>
</template>

<style scoped></style>
