import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      // 工作台
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '工作台', icon: 'HomeFilled' }
      },
      // ========== 数据开发 ==========
      {
        path: 'datasource',
        name: 'Datasource',
        component: () => import('@/views/datasource/Datasource.vue'),
        meta: { title: '数据源管理', icon: 'DataBoard' }
      },
      {
        path: 'datasource/:id',
        name: 'DatasourceDetail',
        component: () => import('@/views/datasource/DatasourceDetail.vue'),
        meta: { title: '数据源详情', requiresAuth: true }
      },
      {
        path: 'sql-studio',
        name: 'SqlStudio',
        component: () => import('@/views/sqlstudio/SqlStudio.vue'),
        meta: { title: 'SQL Studio', icon: 'EditPen' }
      },
      {
        path: 'metadata',
        name: 'Metadata',
        component: () => import('@/views/metadata/Metadata.vue'),
        meta: { title: '元数据管理', icon: 'Grid' }
      },
      {
        path: 'etl',
        name: 'Etl',
        component: () => import('@/views/etl/Etl.vue'),
        meta: { title: 'ETL 工程', icon: 'Share' }
      },
      {
        path: 'workflow',
        name: 'Workflow',
        component: () => import('@/views/workflow/Workflow.vue'),
        meta: { title: '工作流编排', icon: 'Share' }
      },
      {
        path: 'warehouse',
        name: 'Warehouse',
        component: () => import('@/views/warehouse/Warehouse.vue'),
        meta: { title: '数仓建模', icon: 'Files' }
      },
      {
        path: 'catalog',
        name: 'Catalog',
        component: () => import('@/views/catalog/Catalog.vue'),
        meta: { title: '数据目录', icon: 'Files' }
      },
      // ========== 数据治理 ==========
      {
        path: 'quality',
        name: 'Quality',
        component: () => import('@/views/quality/Quality.vue'),
        meta: { title: '数据质量', icon: 'DataAnalysis' }
      },
      {
        path: 'scheduler',
        name: 'Scheduler',
        component: () => import('@/views/scheduler/Scheduler.vue'),
        meta: { title: '调度中心', icon: 'List' }
      },
      {
        path: 'log',
        name: 'Log',
        component: () => import('@/views/log/LogCenter.vue'),
        meta: { title: '日志中心', icon: 'Bell' }
      },
      // ========== 数据应用 ==========
      {
        path: 'bi',
        name: 'Bi',
        component: () => import('@/views/bi/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'DataAnalysis' }
      },
      {
        path: 'insight',
        name: 'Insight',
        component: () => import('@/views/bi/Insight.vue'),
        meta: { title: '智能洞察', icon: 'DataAnalysis' }
      },
      // ========== AI 中心 ==========
      {
        path: 'ai-center',
        name: 'AiCenter',
        component: () => import('@/views/ai-center/ModelConfig.vue'),
        meta: { title: 'AI 配置中心', icon: 'Cpu' }
      },
      {
        path: 'ai-monitor',
        name: 'AiMonitor',
        component: () => import('@/views/ai-center/AiMonitor.vue'),
        meta: { title: 'AI 监控', icon: 'Monitoring' }
      },
      {
        path: 'knowledge',
        name: 'Knowledge',
        component: () => import('@/views/ai-center/Knowledge.vue'),
        meta: { title: '知识库问答', icon: 'ChatDotRound' }
      },
      {
        path: 'multi-agent',
        name: 'MultiAgent',
        component: () => import('@/views/ai-center/MultiAgent.vue'),
        meta: { title: '多 Agent 编排', icon: 'Share' }
      },
      // ========== 系统管理 ==========
      {
        path: 'system/tenant',
        name: 'TenantList',
        component: () => import('@/views/system/TenantList.vue'),
        meta: { title: '租户管理', icon: 'Coin' }
      },
      {
        path: 'system/user',
        name: 'UserList',
        component: () => import('@/views/system/UserList.vue'),
        meta: { title: '用户管理', icon: 'UserFilled' }
      },
      {
        path: 'system/role',
        name: 'RoleList',
        component: () => import('@/views/system/RoleList.vue'),
        meta: { title: '角色权限', icon: 'User' }
      },
      // 个人中心
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/Profile.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const token = userStore.token

  if (to.meta.requiresAuth && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else if (to.path === '/login' && token) {
    next({ path: '/' })
  } else {
    next()
  }
})

export default router
