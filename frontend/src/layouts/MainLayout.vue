<template>
  <el-container class="layout-container">
    <FloatingChat />
    <el-aside :width="sidebarCollapsed ? '64px' : '220px'" class="sidebar">
      <div class="logo">
        <span v-if="!sidebarCollapsed" class="logo-text">Data Hub</span>
        <span v-else class="logo-text">D</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :default-openeds="defaultOpenSubmenus"
        :collapse="sidebarCollapsed"
        router
        unique-opened
        background-color="#0f172a"
        text-color="#94a3b8"
        active-text-color="#ffffff"
        class="menu"
      >
        <template v-for="item in menuGroups" :key="item.path || item.title">
          <!-- 顶层菜单（无子项） -->
          <el-menu-item v-if="!item.children" :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
          <!-- 分组菜单 -->
          <el-sub-menu v-else :index="item.title">
            <template #title>
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item
              v-for="child in item.children"
              :key="child.path"
              :index="child.path"
            >
              <el-icon><component :is="child.icon" /></el-icon>
              <template #title>{{ child.title }}</template>
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleSidebar">
            <Fold v-if="!sidebarCollapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tooltip
            :content="appStore.aiEnabled ? (appStore.agentReady ? 'AI 服务正常运行中' : 'AI 已启用，但 Agent 未就绪（需配置模型）') : 'AI 服务未启用（后端 datahub.ai.enabled=false）'"
            placement="bottom"
          >
            <el-switch
              v-model="aiModeEnabled"
              active-text="AI模式"
              inactive-text="规则模式"
              @change="toggleAiMode"
              class="ai-mode-switch"
              :disabled="!appStore.aiEnabled"
            />
          </el-tooltip>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userInfo?.avatar">
                {{ userInfo?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="username">{{ userInfo?.nickname || userInfo?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import FloatingChat from '@/components/FloatingChat.vue'

interface MenuItem {
  path?: string
  title: string
  icon: string
  children?: MenuItem[]
}

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const sidebarCollapsed = computed(() => appStore.sidebarCollapsed)
const aiModeEnabled = computed(() => appStore.aiModeEnabled)
const userInfo = computed(() => userStore.userInfo)

const menuGroups: MenuItem[] = [
  { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
  {
    title: '数据开发',
    icon: 'Connection',
    children: [
      { path: '/datasource', title: '数据源管理', icon: 'DataBoard' },
      { path: '/sql-studio', title: 'SQL Studio', icon: 'EditPen' },
      { path: '/metadata', title: '元数据管理', icon: 'Grid' },
      { path: '/etl', title: 'ETL 工程', icon: 'Share' },
      { path: '/workflow', title: '工作流编排', icon: 'Share' },
      { path: '/warehouse', title: '数仓建模', icon: 'Files' },
      { path: '/catalog', title: '数据目录', icon: 'Files' }
    ]
  },
  {
    title: '数据治理',
    icon: 'DataAnalysis',
    children: [
      { path: '/quality', title: '数据质量', icon: 'DataAnalysis' },
      { path: '/scheduler', title: '调度中心', icon: 'List' },
      { path: '/log', title: '日志中心', icon: 'Bell' }
    ]
  },
  {
    title: '数据应用',
    icon: 'DataAnalysis',
    children: [
      { path: '/bi', title: '仪表盘', icon: 'DataAnalysis' },
      { path: '/insight', title: '智能洞察', icon: 'DataAnalysis' }
    ]
  },
  {
    title: 'AI 中心',
    icon: 'Cpu',
    children: [
      { path: '/ai-center', title: 'AI 配置中心', icon: 'Setting' },
      { path: '/ai-monitor', title: 'AI 监控', icon: 'DataAnalysis' },
      { path: '/knowledge', title: '知识库问答', icon: 'ChatDotRound' },
      { path: '/multi-agent', title: '多 Agent 编排', icon: 'Share' }
    ]
  },
  {
    title: '系统管理',
    icon: 'Setting',
    children: [
      { path: '/system/tenant', title: '租户管理', icon: 'Coin' },
      { path: '/system/user', title: '用户管理', icon: 'UserFilled' },
      { path: '/system/role', title: '角色权限', icon: 'User' }
    ]
  }
]

// 默认展开所有分组（更易发现）
const defaultOpenSubmenus = menuGroups
  .filter(g => g.children)
  .map(g => g.title)

const allFlatMenus = computed(() => {
  const flat: { path: string; title: string }[] = []
  menuGroups.forEach(g => {
    if (g.path) flat.push({ path: g.path, title: g.title })
    g.children?.forEach(c => {
      if (c.path) flat.push({ path: c.path, title: c.title })
    })
  })
  return flat
})

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => {
  const matched = allFlatMenus.value.find(m => route.path.startsWith(m.path))
  return matched?.title || ''
})

function toggleSidebar() {
  appStore.toggleSidebar()
}

function toggleAiMode() {
  appStore.toggleAiMode()
  ElMessage.success(appStore.aiModeEnabled ? '已切换到 AI 模式' : '已切换到规则模式')
}

function handleCommand(command: string) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      ElMessage.success('已退出登录')
    }).catch(() => {})
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

onMounted(() => {
  appStore.initFromStorage()
  aiModeEnabled.value = appStore.aiModeEnabled
  if (userStore.token && !userStore.userInfo) {
    userStore.fetchUserInfo()
  }
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #0f172a;
  transition: width 0.3s;
  overflow-x: hidden;
  overflow-y: auto;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #0369a1;
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-text {
  letter-spacing: 1px;
}

.menu {
  border-right: none;
}

.menu:not(.el-menu--collapse) {
  width: 100%;
}

.header {
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.ai-mode-switch {
  --el-switch-on-color: #0891b2;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.username {
  font-size: 14px;
  color: #303133;
}

.main-content {
  background-color: #f5f7fa;
  padding: 0;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

:deep(.el-sub-menu__title:hover) {
  background-color: #1e293b !important;
}

:deep(.el-menu-item:hover) {
  background-color: #1e293b !important;
}

:deep(.el-menu-item.is-active) {
  background: #0369a1 !important;
  color: #fff !important;
}
</style>
