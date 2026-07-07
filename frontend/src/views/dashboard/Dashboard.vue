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
              <el-icon size="24" color="#0284c7"><DataBoard /></el-icon>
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
            <h3>AI 服务状态</h3>
            <el-tag :type="appStore.aiEnabled ? 'success' : 'danger'" size="small">
              {{ appStore.aiEnabled ? (appStore.agentReady ? '运行中' : '已启用·待配置模型') : '未启用' }}
            </el-tag>
          </div>
          <div class="ai-status">
            <div class="status-item">
              <span class="label">AI 总开关</span>
              <el-tag :type="appStore.aiEnabled ? 'success' : 'danger'" size="small">
                {{ appStore.aiEnabled ? '已开启' : '已关闭' }}
              </el-tag>
            </div>
            <div class="status-item">
              <span class="label">Agent 就绪</span>
              <el-tag :type="appStore.agentReady ? 'success' : 'warning'" size="small">
                {{ appStore.agentReady ? '就绪' : '未就绪' }}
              </el-tag>
            </div>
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
              <el-tag type="info" size="small">未启用</el-tag>
            </div>
          </div>
          <div class="ai-tip">
            <el-alert
              :title="appStore.aiEnabled ? 'AI 服务已启用，可通过顶部开关切换 AI/规则模式' : 'AI 服务未启用，请在后端配置 datahub.ai.enabled=true'"
              :type="appStore.aiEnabled ? 'success' : 'warning'"
              :closable="false"
              show-icon
            />
          </div>
        </div>
      </el-col>
    </el-row>

    <div class="section-title">
      <h3>数据资产全景</h3>
    </div>

    <el-row :gutter="20" class="er-row">
      <el-col :lg="12" :md="24" :sm="24" :xs="24">
        <div class="card-wrapper er-card">
          <div class="card-header">
            <h3>核心业务实体关系</h3>
            <span class="card-desc">用户、商品、订单、支付四大核心域</span>
          </div>
          <div class="er-svg-container">
            <svg viewBox="0 0 500 260" class="er-svg">
              <defs>
                <marker id="arrow1" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
                  <path d="M 0 0 L 10 5 L 0 10 z" fill="#909399" />
                </marker>
              </defs>

              <line x1="100" y1="70" x2="200" y2="110" stroke="#c0c4cc" stroke-width="1.5" marker-end="url(#arrow1)" />
              <text x="135" y="82" class="relation-text">1:N</text>

              <line x1="100" y1="100" x2="100" y2="170" stroke="#c0c4cc" stroke-width="1.5" />
              <line x1="100" y1="170" x2="200" y2="140" stroke="#c0c4cc" stroke-width="1.5" marker-end="url(#arrow1)" />
              <text x="78" y="140" class="relation-text">1:N</text>

              <line x1="400" y1="70" x2="300" y2="110" stroke="#c0c4cc" stroke-width="1.5" marker-end="url(#arrow1)" />
              <text x="338" y="82" class="relation-text">N:1</text>

              <line x1="400" y1="100" x2="400" y2="130" stroke="#c0c4cc" stroke-width="1.5" />
              <line x1="400" y1="130" x2="300" y2="140" stroke="#c0c4cc" stroke-width="1.5" marker-end="url(#arrow1)" />
              <text x="355" y="122" class="relation-text">1:N</text>

              <line x1="400" y1="160" x2="300" y2="170" stroke="#c0c4cc" stroke-width="1.5" marker-end="url(#arrow1)" />
              <text x="338" y="162" class="relation-text">N:1</text>

              <g class="er-node" data-table="t_user">
                <rect x="30" y="30" width="140" height="80" rx="6" class="node-rect" />
                <text x="100" y="52" class="node-title">t_user</text>
                <line x1="36" y1="62" x2="164" y2="62" stroke="#e4e7ed" stroke-width="1" />
                <text x="42" y="80" class="node-field">id</text>
                <text x="42" y="100" class="node-field">username</text>
              </g>

              <g class="er-node" data-table="t_address">
                <rect x="30" y="170" width="140" height="70" rx="6" class="node-rect" />
                <text x="100" y="192" class="node-title">t_address</text>
                <line x1="36" y1="202" x2="164" y2="202" stroke="#e4e7ed" stroke-width="1" />
                <text x="42" y="220" class="node-field">id</text>
                <text x="42" y="238" class="node-field">user_id</text>
              </g>

              <g class="er-node" data-table="t_product">
                <rect x="330" y="30" width="140" height="80" rx="6" class="node-rect" />
                <text x="400" y="52" class="node-title">t_product</text>
                <line x1="336" y1="62" x2="464" y2="62" stroke="#e4e7ed" stroke-width="1" />
                <text x="342" y="80" class="node-field">id</text>
                <text x="342" y="100" class="node-field">name</text>
              </g>

              <g class="er-node" data-table="t_order">
                <rect x="180" y="90" width="140" height="80" rx="6" class="node-rect" />
                <text x="250" y="112" class="node-title">t_order</text>
                <line x1="186" y1="122" x2="314" y2="122" stroke="#e4e7ed" stroke-width="1" />
                <text x="192" y="140" class="node-field">id</text>
                <text x="192" y="160" class="node-field">user_id</text>
              </g>

              <g class="er-node" data-table="t_order_item">
                <rect x="180" y="190" width="140" height="70" rx="6" class="node-rect" />
                <text x="250" y="212" class="node-title">t_order_item</text>
                <line x1="186" y1="222" x2="314" y2="222" stroke="#e4e7ed" stroke-width="1" />
                <text x="192" y="240" class="node-field">id</text>
                <text x="192" y="258" class="node-field">order_id</text>
              </g>

              <g class="er-node" data-table="t_payment">
                <rect x="330" y="140" width="140" height="70" rx="6" class="node-rect" />
                <text x="400" y="162" class="node-title">t_payment</text>
                <line x1="336" y1="172" x2="464" y2="172" stroke="#e4e7ed" stroke-width="1" />
                <text x="342" y="190" class="node-field">id</text>
                <text x="342" y="208" class="node-field">order_id</text>
              </g>
            </svg>
          </div>
        </div>
      </el-col>

      <el-col :lg="12" :md="24" :sm="24" :xs="24">
        <div class="card-wrapper er-card">
          <div class="card-header">
            <h3>数仓分层架构</h3>
            <span class="card-desc">ODS → DWD → DWS → ADS 四层数据流向</span>
          </div>
          <div class="er-svg-container">
            <svg viewBox="0 0 500 260" class="er-svg">
              <defs>
                <marker id="arrow-down" viewBox="0 0 10 10" refX="5" refY="9" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
                  <path d="M 0 0 L 5 10 L 10 0 z" fill="#909399" />
                </marker>
                <linearGradient id="ods-grad" x1="0%" y1="0%" x2="100%" y2="0%">
                  <stop offset="0%" style="stop-color:#0284c7;stop-opacity:1" />
                  <stop offset="100%" style="stop-color:#0369a1;stop-opacity:1" />
                </linearGradient>
                <linearGradient id="dwd-grad" x1="0%" y1="0%" x2="100%" y2="0%">
                  <stop offset="0%" style="stop-color:#0891b2;stop-opacity:1" />
                  <stop offset="100%" style="stop-color:#0e7490;stop-opacity:1" />
                </linearGradient>
                <linearGradient id="dws-grad" x1="0%" y1="0%" x2="100%" y2="0%">
                  <stop offset="0%" style="stop-color:#059669;stop-opacity:1" />
                  <stop offset="100%" style="stop-color:#047857;stop-opacity:1" />
                </linearGradient>
                <linearGradient id="ads-grad" x1="0%" y1="0%" x2="100%" y2="0%">
                  <stop offset="0%" style="stop-color:#d97706;stop-opacity:1" />
                  <stop offset="100%" style="stop-color:#b45309;stop-opacity:1" />
                </linearGradient>
              </defs>

              <g class="layer-group">
                <rect x="30" y="15" width="440" height="45" rx="6" fill="url(#ods-grad)" opacity="0.15" />
                <rect x="30" y="15" width="440" height="45" rx="6" fill="none" stroke="#0284c7" stroke-width="1.5" />
                <text x="50" y="43" class="layer-title">ODS 层</text>
                <g class="mini-table">
                  <rect x="180" y="23" width="70" height="28" rx="4" fill="#fff" stroke="#0284c7" stroke-width="1" />
                  <text x="215" y="41" class="mini-table-text">ods_user</text>
                </g>
                <g class="mini-table">
                  <rect x="270" y="23" width="70" height="28" rx="4" fill="#fff" stroke="#0284c7" stroke-width="1" />
                  <text x="305" y="41" class="mini-table-text">ods_order</text>
                </g>
                <g class="mini-table">
                  <rect x="360" y="23" width="80" height="28" rx="4" fill="#fff" stroke="#0284c7" stroke-width="1" />
                  <text x="400" y="41" class="mini-table-text">ods_product</text>
                </g>
              </g>

              <line x1="250" y1="60" x2="250" y2="78" stroke="#c0c4cc" stroke-width="2" stroke-dasharray="4 3" class="flow-line" marker-end="url(#arrow-down)" />

              <g class="layer-group">
                <rect x="30" y="78" width="440" height="45" rx="6" fill="url(#dwd-grad)" opacity="0.15" />
                <rect x="30" y="78" width="440" height="45" rx="6" fill="none" stroke="#0891b2" stroke-width="1.5" />
                <text x="50" y="106" class="layer-title">DWD 层</text>
                <g class="mini-table">
                  <rect x="180" y="86" width="90" height="28" rx="4" fill="#fff" stroke="#0891b2" stroke-width="1" />
                  <text x="225" y="104" class="mini-table-text">dwd_user_order</text>
                </g>
                <g class="mini-table">
                  <rect x="290" y="86" width="90" height="28" rx="4" fill="#fff" stroke="#0891b2" stroke-width="1" />
                  <text x="335" y="104" class="mini-table-text">dwd_product</text>
                </g>
                <g class="mini-table">
                  <rect x="400" y="86" width="60" height="28" rx="4" fill="#fff" stroke="#0891b2" stroke-width="1" />
                  <text x="430" y="104" class="mini-table-text">dwd_pay</text>
                </g>
              </g>

              <line x1="250" y1="123" x2="250" y2="141" stroke="#c0c4cc" stroke-width="2" stroke-dasharray="4 3" class="flow-line" marker-end="url(#arrow-down)" />

              <g class="layer-group">
                <rect x="30" y="141" width="440" height="45" rx="6" fill="url(#dws-grad)" opacity="0.15" />
                <rect x="30" y="141" width="440" height="45" rx="6" fill="none" stroke="#059669" stroke-width="1.5" />
                <text x="50" y="169" class="layer-title">DWS 层</text>
                <g class="mini-table">
                  <rect x="170" y="149" width="100" height="28" rx="4" fill="#fff" stroke="#059669" stroke-width="1" />
                  <text x="220" y="167" class="mini-table-text">dws_user_summary</text>
                </g>
                <g class="mini-table">
                  <rect x="290" y="149" width="100" height="28" rx="4" fill="#fff" stroke="#059669" stroke-width="1" />
                  <text x="340" y="167" class="mini-table-text">dws_product_stat</text>
                </g>
                <g class="mini-table">
                  <rect x="410" y="149" width="50" height="28" rx="4" fill="#fff" stroke="#059669" stroke-width="1" />
                  <text x="435" y="167" class="mini-table-text">dws_...</text>
                </g>
              </g>

              <line x1="250" y1="186" x2="250" y2="204" stroke="#c0c4cc" stroke-width="2" stroke-dasharray="4 3" class="flow-line" marker-end="url(#arrow-down)" />

              <g class="layer-group">
                <rect x="30" y="204" width="440" height="45" rx="6" fill="url(#ads-grad)" opacity="0.15" />
                <rect x="30" y="204" width="440" height="45" rx="6" fill="none" stroke="#d97706" stroke-width="1.5" />
                <text x="50" y="232" class="layer-title">ADS 层</text>
                <g class="mini-table">
                  <rect x="180" y="212" width="100" height="28" rx="4" fill="#fff" stroke="#d97706" stroke-width="1" />
                  <text x="230" y="230" class="mini-table-text">ads_user_profile</text>
                </g>
                <g class="mini-table">
                  <rect x="300" y="212" width="100" height="28" rx="4" fill="#fff" stroke="#d97706" stroke-width="1" />
                  <text x="350" y="230" class="mini-table-text">ads_sales_report</text>
                </g>
                <g class="mini-table">
                  <rect x="420" y="212" width="40" height="28" rx="4" fill="#fff" stroke="#d97706" stroke-width="1" />
                  <text x="440" y="230" class="mini-table-text">ads_</text>
                </g>
              </g>
            </svg>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="er-row">
      <el-col :span="24">
        <div class="card-wrapper er-card er-card-wide">
          <div class="card-header">
            <h3>数据血缘流向</h3>
            <span class="card-desc">从源表到加工表再到应用表的完整血缘链路</span>
          </div>
          <div class="er-svg-container lineage-container">
            <svg viewBox="0 0 900 200" class="er-svg">
              <defs>
                <marker id="arrow-lineage" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
                  <path d="M 0 0 L 10 5 L 0 10 z" fill="#0284c7" />
                </marker>
                <linearGradient id="lineage-flow" x1="0%" y1="0%" x2="100%" y2="0%">
                  <stop offset="0%" style="stop-color:#0284c7;stop-opacity:0" />
                  <stop offset="50%" style="stop-color:#0284c7;stop-opacity:0.8" />
                  <stop offset="100%" style="stop-color:#0284c7;stop-opacity:0" />
                </linearGradient>
              </defs>

              <path d="M 140 60 C 220 60, 220 100, 300 100" stroke="#c0c4cc" stroke-width="2" fill="none" marker-end="url(#arrow-lineage)" />
              <path d="M 140 100 C 220 100, 220 100, 300 100" stroke="#c0c4cc" stroke-width="2" fill="none" marker-end="url(#arrow-lineage)" />
              <path d="M 140 140 C 220 140, 220 100, 300 100" stroke="#c0c4cc" stroke-width="2" fill="none" marker-end="url(#arrow-lineage)" />

              <path d="M 460 100 C 540 100, 540 70, 620 70" stroke="#c0c4cc" stroke-width="2" fill="none" marker-end="url(#arrow-lineage)" />
              <path d="M 460 100 C 540 100, 540 100, 620 100" stroke="#c0c4cc" stroke-width="2" fill="none" marker-end="url(#arrow-lineage)" />
              <path d="M 460 140 C 540 140, 540 130, 620 130" stroke="#c0c4cc" stroke-width="2" fill="none" marker-end="url(#arrow-lineage)" />

              <circle r="4" fill="#0284c7" class="flow-dot dot-1">
                <animateMotion dur="2s" repeatCount="indefinite" path="M 140 60 C 220 60, 220 100, 300 100" />
              </circle>
              <circle r="4" fill="#0284c7" class="flow-dot dot-2">
                <animateMotion dur="2s" repeatCount="indefinite" begin="0.3s" path="M 140 100 C 220 100, 220 100, 300 100" />
              </circle>
              <circle r="4" fill="#0284c7" class="flow-dot dot-3">
                <animateMotion dur="2s" repeatCount="indefinite" begin="0.6s" path="M 140 140 C 220 140, 220 100, 300 100" />
              </circle>

              <circle r="4" fill="#0891b2" class="flow-dot dot-4">
                <animateMotion dur="2s" repeatCount="indefinite" begin="1s" path="M 460 100 C 540 100, 540 70, 620 70" />
              </circle>
              <circle r="4" fill="#0891b2" class="flow-dot dot-5">
                <animateMotion dur="2s" repeatCount="indefinite" begin="1.3s" path="M 460 100 C 540 100, 540 100, 620 100" />
              </circle>
              <circle r="4" fill="#0891b2" class="flow-dot dot-6">
                <animateMotion dur="2s" repeatCount="indefinite" begin="1.6s" path="M 460 140 C 540 140, 540 130, 620 130" />
              </circle>

              <g class="lineage-node source">
                <rect x="20" y="35" width="120" height="50" rx="6" class="lineage-rect source-rect" />
                <text x="80" y="58" class="lineage-title">ods_user</text>
                <text x="80" y="76" class="lineage-type">源表</text>
              </g>
              <g class="lineage-node source">
                <rect x="20" y="80" width="120" height="40" rx="6" class="lineage-rect source-rect" />
                <text x="80" y="105" class="lineage-title">ods_order</text>
              </g>
              <g class="lineage-node source">
                <rect x="20" y="125" width="120" height="40" rx="6" class="lineage-rect source-rect" />
                <text x="80" y="150" class="lineage-title">ods_product</text>
              </g>

              <g class="lineage-node dwd">
                <rect x="300" y="75" width="160" height="50" rx="6" class="lineage-rect dwd-rect" />
                <text x="380" y="98" class="lineage-title">dwd_user_order</text>
                <text x="380" y="116" class="lineage-type">明细层</text>
              </g>
              <g class="lineage-node dws">
                <rect x="300" y="125" width="160" height="50" rx="6" class="lineage-rect dws-rect" />
                <text x="380" y="148" class="lineage-title">dws_user_summary</text>
                <text x="380" y="166" class="lineage-type">汇总层</text>
              </g>

              <g class="lineage-node ads">
                <rect x="620" y="55" width="160" height="60" rx="6" class="lineage-rect ads-rect" />
                <text x="700" y="80" class="lineage-title">ads_user_profile</text>
                <text x="700" y="100" class="lineage-type">应用层 · 用户画像</text>
              </g>

              <g class="lineage-label-group">
                <rect x="20" y="170" width="760" height="25" rx="4" fill="#f5f7fa" />
                <text x="80" y="187" class="lineage-label-text">数据源层</text>
                <text x="380" y="187" class="lineage-label-text">数据加工层</text>
                <text x="700" y="187" class="lineage-label-text">数据应用层</text>
              </g>
            </svg>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { DataBoard, Grid, EditPen, Cpu } from '@element-plus/icons-vue'
import { getDashboardStats } from '@/api/dashboard'

const router = useRouter()
const appStore = useAppStore()

const aiModeEnabled = computed(() => appStore.aiModeEnabled)

const stats = reactive({
  datasourceCount: 0,
  tableCount: 0,
  sqlCount: 0,
  aiCallCount: 0
})

async function fetchStats() {
  try {
    const res: any = await getDashboardStats()
    if (res.code === 200 && res.data) {
      stats.datasourceCount = res.data.datasourceCount || 0
      stats.tableCount = res.data.tableCount || 0
      stats.sqlCount = res.data.sqlCount || 0
      stats.aiCallCount = res.data.aiCallCount || 0
    }
  } catch (e) {
    // ignore
  }
}

function goTo(path: string) {
  router.push(path)
}

onMounted(() => {
  fetchStats()
  appStore.fetchAiStatus()
})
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
  background: #0284c7;
}

.stat-icon.green {
  background: #059669;
}

.stat-icon.orange {
  background: #d97706;
}

.stat-icon.purple {
  background: #0891b2;
  color: #fff;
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

.section-title {
  margin: 30px 0 16px 0;
}

.section-title h3 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  position: relative;
  padding-left: 12px;
}

.section-title h3::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 18px;
  background: linear-gradient(180deg, #0284c7, #0891b2);
  border-radius: 2px;
}

.er-row {
  margin-bottom: 20px;
}

.er-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  height: 100%;
  display: flex;
  flex-direction: column;
}

.card-desc {
  font-size: 12px;
  color: #909399;
  font-weight: normal;
}

.er-svg-container {
  flex: 1;
  background: #fafbfc;
  border-radius: 6px;
  padding: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 260px;
}

.er-svg {
  width: 100%;
  height: 100%;
  max-height: 260px;
}

.lineage-container .er-svg {
  max-height: 220px;
}

.er-card-wide .er-svg-container {
  min-height: 220px;
}

.node-rect {
  fill: #fff;
  stroke: #dcdfe6;
  stroke-width: 1.5;
  transition: stroke 0.2s, stroke-width 0.2s, filter 0.2s;
}

.er-node:hover .node-rect {
  stroke: #0284c7;
  stroke-width: 2;
  filter: drop-shadow(0 2px 8px rgba(2, 132, 199, 0.25));
}

.node-title {
  font-size: 13px;
  font-weight: 600;
  fill: #303133;
  text-anchor: middle;
}

.node-field {
  font-size: 11px;
  fill: #606266;
  font-family: 'Courier New', monospace;
}

.relation-text {
  font-size: 10px;
  fill: #909399;
  font-weight: 500;
}

.layer-title {
  font-size: 13px;
  font-weight: 600;
  fill: #303133;
}

.mini-table-text {
  font-size: 10px;
  fill: #606266;
  text-anchor: middle;
  font-family: 'Courier New', monospace;
}

.mini-table {
  cursor: pointer;
  transition: transform 0.2s;
}

.mini-table:hover {
  transform: scale(1.05);
}

.mini-table:hover rect {
  stroke-width: 2;
}

.flow-line {
  stroke-dasharray: 4 3;
  animation: dashMove 1s linear infinite;
}

@keyframes dashMove {
  to {
    stroke-dashoffset: -14;
  }
}

.lineage-rect {
  fill: #fff;
  stroke-width: 1.5;
  transition: stroke-width 0.2s, filter 0.2s;
}

.source-rect {
  stroke: #0284c7;
  fill: #f0f9ff;
}

.dwd-rect {
  stroke: #0891b2;
  fill: #ecfeff;
}

.dws-rect {
  stroke: #059669;
  fill: #f0fdf4;
}

.ads-rect {
  stroke: #d97706;
  fill: #fffbeb;
}

.lineage-node:hover .lineage-rect {
  stroke-width: 2.5;
  filter: drop-shadow(0 2px 8px rgba(2, 132, 199, 0.2));
}

.lineage-title {
  font-size: 12px;
  font-weight: 600;
  fill: #303133;
  text-anchor: middle;
  font-family: 'Courier New', monospace;
}

.lineage-type {
  font-size: 10px;
  fill: #909399;
  text-anchor: middle;
}

.lineage-label-text {
  font-size: 11px;
  fill: #606266;
  text-anchor: middle;
  font-weight: 500;
}

.flow-dot {
  filter: drop-shadow(0 0 4px rgba(2, 132, 199, 0.6));
}

@media (max-width: 768px) {
  .er-row {
    margin-bottom: 0;
  }

  .er-row .el-col {
    margin-bottom: 20px;
  }
}
</style>
