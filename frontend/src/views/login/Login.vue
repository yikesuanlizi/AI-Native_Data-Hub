<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-left">
        <div class="brand">
          <div class="brand-logo">DH</div>
          <h1 class="brand-title">AI-Native Data Hub</h1>
          <p class="brand-desc">AI 原生数据中台 · AI First, Not AI Everywhere</p>
        </div>
        <div class="features">
          <div class="feature-item">
            <el-icon><Cpu /></el-icon>
            <span>AI 策略路由</span>
          </div>
          <div class="feature-item">
            <el-icon><Coin /></el-icon>
            <span>多数据源管理</span>
          </div>
          <div class="feature-item">
            <el-icon><Grid /></el-icon>
            <span>元数据治理</span>
          </div>
          <div class="feature-item">
            <el-icon><User /></el-icon>
            <span>多租户隔离</span>
          </div>
        </div>
      </div>

      <div class="login-right">
        <h2 class="login-title">欢迎登录</h2>
        <p class="login-subtitle">请输入您的账号信息</p>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              size="large"
              prefix-icon="User"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item prop="tenantCode">
            <el-input
              v-model="loginForm.tenantCode"
              placeholder="租户编码（选填）"
              size="large"
              prefix-icon="OfficeBuilding"
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-tip">
          <el-alert
            title="默认账号: admin / admin123"
            type="info"
            :closable="false"
            show-icon
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, FormInstance } from 'element-plus'
import { Cpu, Coin, Grid, User } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive({
  username: 'admin',
  password: 'admin123',
  tenantCode: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res: any = await userStore.login(loginForm)
        if (res.code === 200) {
          ElMessage.success('登录成功')
          const redirect = route.query.redirect as string || '/'
          router.push(redirect)
        }
      } catch (e: any) {
        console.error('Login error:', e)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-card {
  width: 900px;
  max-width: 100%;
  height: 560px;
  background: #fff;
  border-radius: 16px;
  display: flex;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-left {
  width: 45%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px;
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.brand-logo {
  width: 64px;
  height: 64px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 16px;
}

.brand-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px 0;
}

.brand-desc {
  font-size: 14px;
  opacity: 0.9;
  margin: 0;
}

.features {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  opacity: 0.9;
}

.feature-item .el-icon {
  font-size: 18px;
}

.login-right {
  flex: 1;
  padding: 50px 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-title {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.login-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0 0 32px 0;
}

.login-form {
  margin-bottom: 24px;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.login-tip {
  margin-top: 16px;
}

@media (max-width: 768px) {
  .login-card {
    flex-direction: column;
    height: auto;
  }
  .login-left {
    width: 100%;
    padding: 24px;
  }
  .brand-title {
    font-size: 22px;
  }
  .features {
    display: none;
  }
  .login-right {
    padding: 30px 24px;
  }
}
</style>
