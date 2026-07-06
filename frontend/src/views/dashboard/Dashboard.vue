<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">工作台</h2>
    </div>

    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card">
          <div class="stat-icon blue">
            <el-icon><DataBoard /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.datasourceCount }}</div>
            <div class="stat-label">数据源</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card">
          <div class="stat-icon green">
            <el-icon><Grid /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.tableCount }}</div>
            <div class="stat-label">数据表</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card">
          <div class="stat-icon orange">
            <el-icon><EditPen /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.sqlCount }}</div>
            <div class="stat-label">SQL执行</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card">
          <div class="stat-icon purple">
            <el-icon><Cpu /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.aiCallCount }}</div>
            <div class="stat-label">AI 调用</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :lg="16" :md="24" :sm="24" :xs="24">
        <div class="card-wrapper">
          <div class="card-header">
            <h3>快速入口</h3>
          </div>
          <div class="quick-entries">
            <div class="entry-item" @click="goTo('/datasource')">
              <el-icon size="24" color="#409eff"><DataBoard /></el-icon>
              <span>数据源管理</span>
            </div>
            <div class="entry-item" @click="goTo('/sql-studio')">
              <el-icon size="24" color="#67c23a"><EditPen /></el-icon>
              <span>SQL Studio</span>
            </div>
            <div class="entry-item" @click="goTo('/metadata')">
              <el-icon size="24" color="#e6a23c"><Grid /></el-icon>
              <span>元数据管理</span>
            </div>
            <div class="entry-item" @click="goTo('/ai-center')">
              <el-icon size="24" color="#909399"><Cpu /></el-icon>
              <span>AI 配置中心</span>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :lg="8" :md="24" :sm="24" :xs="24">
        <div class="card-wrapper">
          <div class="card-header">
            <h3>AI 模式状态</h3>
            <el-tag :type="aiModeEnabled ? 'success' : 'info'" size="small">
              {{ aiModeEnabled ? 'AI 模式' : '规则模式' }}
            </el-tag>
          </div>
          <div class="ai-status">
            <div class="status-item">
              <span class="label">缓存层</span>
              <el-tag type="success" size="small">已启用</el-tag>
            </div>
            <div class="status-item">
              <span class="label">规则引擎</span>
              <el-tag type="success" size="small">已启用</el-tag>
            </div>
            <div class="status-item">
              <span class="label">小模型</span>
              <el-tag type="info" size="small">配置中</el-tag>
            </div>
            <div class="status-item">
              <span class="label">大模型</span>
              <el-tag :type="aiModeEnabled ? 'success' : 'info'" size="small">
                {{ aiModeEnabled ? '已启用' : '已关闭' }}
              </el-tag>
            </div>
          </div>
          <div class="ai-tip">
            <el-alert
              title="AI First, Not AI Everywhere"
              type="info"
              :closable="false"
              show-icon
            />
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { DataBoard, Grid, EditPen, Cpu } from '@element-plus/icons-vue'

const router = useRouter()
const appStore = useAppStore()

const aiModeEnabled = computed(() => appStore.aiModeEnabled)

const stats = reactive({
  datasourceCount: 0,
  tableCount: 0,
  sqlCount: 0,
  aiCallCount: 0
})

function goTo(path: string) {
  router.push(path)
}
</script>

<style scoped>
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
}

.stat-icon.blue {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.green {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.stat-icon.orange {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.purple {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  color: #667eea;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.quick-entries {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.entry-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 24px 16px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.entry-item:hover {
  background: #ecf5ff;
  transform: translateY(-2px);
}

.entry-item span {
  font-size: 14px;
  color: #606266;
}

.ai-status {
  margin-bottom: 20px;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f2f5;
}

.status-item:last-child {
  border-bottom: none;
}

.status-item .label {
  font-size: 14px;
  color: #606266;
}

.ai-tip {
  margin-top: 16px;
}

@media (max-width: 768px) {
  .quick-entries {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
