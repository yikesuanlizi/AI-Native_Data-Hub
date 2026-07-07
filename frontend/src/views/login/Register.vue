<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-left">
        <div class="brand-header">
          <div class="brand-logo-sm">DH</div>
          <span class="brand-name">Data Hub</span>
        </div>

        <div class="svg-container">
          <svg viewBox="0 0 400 300" class="network-svg">
            <defs>
              <radialGradient id="nodeGlow1" cx="50%" cy="50%" r="50%">
                <stop offset="0%" style="stop-color:#0891b2;stop-opacity:1" />
                <stop offset="100%" style="stop-color:#0891b2;stop-opacity:0" />
              </radialGradient>
              <radialGradient id="nodeGlow2" cx="50%" cy="50%" r="50%">
                <stop offset="0%" style="stop-color:#0284c7;stop-opacity:1" />
                <stop offset="100%" style="stop-color:#0284c7;stop-opacity:0" />
              </radialGradient>
            </defs>

            <line class="conn-line" x1="80" y1="80" x2="200" y2="60" />
            <line class="conn-line" x1="200" y1="60" x2="320" y2="100" />
            <line class="conn-line" x1="80" y1="80" x2="120" y2="200" />
            <line class="conn-line" x1="200" y1="60" x2="180" y2="180" />
            <line class="conn-line" x1="320" y1="100" x2="280" y2="220" />
            <line class="conn-line" x1="120" y1="200" x2="180" y2="180" />
            <line class="conn-line" x1="180" y1="180" x2="280" y2="220" />
            <line class="conn-line" x1="120" y1="200" x2="60" y2="250" />
            <line class="conn-line" x1="280" y1="220" x2="340" y2="260" />

            <circle class="data-dot data-dot-1" r="4" fill="#22d3ee" />
            <circle class="data-dot data-dot-2" r="3" fill="#38bdf8" />
            <circle class="data-dot data-dot-3" r="4" fill="#22d3ee" />
            <circle class="data-dot data-dot-4" r="3" fill="#38bdf8" />

            <g class="node-group float-1">
              <circle class="node-glow" cx="80" cy="80" r="30" fill="url(#nodeGlow1)" />
              <circle class="node" cx="80" cy="80" r="16" fill="#0891b2" />
            </g>
            <g class="node-group float-2">
              <circle class="node-glow" cx="200" cy="60" r="40" fill="url(#nodeGlow2)" />
              <circle class="node node-large" cx="200" cy="60" r="22" fill="#0284c7" />
            </g>
            <g class="node-group float-3">
              <circle class="node-glow" cx="320" cy="100" r="28" fill="url(#nodeGlow1)" />
              <circle class="node" cx="320" cy="100" r="14" fill="#0891b2" />
            </g>
            <g class="node-group float-4">
              <circle class="node-glow" cx="120" cy="200" r="25" fill="url(#nodeGlow2)" />
              <circle class="node node-small" cx="120" cy="200" r="12" fill="#0284c7" />
            </g>
            <g class="node-group float-5">
              <circle class="node-glow" cx="180" cy="180" r="35" fill="url(#nodeGlow1)" />
              <circle class="node node-large" cx="180" cy="180" r="20" fill="#0891b2" />
            </g>
            <g class="node-group float-6">
              <circle class="node-glow" cx="280" cy="220" r="28" fill="url(#nodeGlow2)" />
              <circle class="node" cx="280" cy="220" r="15" fill="#0284c7" />
            </g>
          </svg>
        </div>

        <div class="features">
          <div class="feature-item">
            <div class="feature-icon"><el-icon><Cpu /></el-icon></div>
            <span>AI策略</span>
          </div>
          <div class="feature-item">
            <div class="feature-icon"><el-icon><Coin /></el-icon></div>
            <span>多数据源</span>
          </div>
          <div class="feature-item">
            <div class="feature-icon"><el-icon><Grid /></el-icon></div>
            <span>元数据</span>
          </div>
          <div class="feature-item">
            <div class="feature-icon"><el-icon><User /></el-icon></div>
            <span>多租户</span>
          </div>
        </div>
      </div>

      <div class="register-right">
        <h2 class="register-title">注册账号</h2>
        <p class="register-subtitle">请填写以下信息完成注册</p>

        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          class="register-form"
          @keyup.enter="handleRegister"
        >
          <el-form-item prop="username">
            <el-input
              v-model="registerForm.username"
              placeholder="用户名（字母开头，3-20位）"
              size="large"
              prefix-icon="User"
            />
          </el-form-item>

          <el-form-item prop="nickname">
            <el-input
              v-model="registerForm.nickname"
              placeholder="昵称"
              size="large"
              prefix-icon="UserFilled"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="密码（6-32位）"
              size="large"
              prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="确认密码"
              size="large"
              prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item prop="email">
            <el-input
              v-model="registerForm.email"
              placeholder="邮箱（选填）"
              size="large"
              prefix-icon="Message"
            />
          </el-form-item>

          <el-form-item prop="phone">
            <el-input
              v-model="registerForm.phone"
              placeholder="手机号（选填）"
              size="large"
              prefix-icon="Phone"
            />
          </el-form-item>

          <el-form-item prop="tenantCode">
            <el-input
              v-model="registerForm.tenantCode"
              placeholder="租户编码（选填，默认 system）"
              size="large"
              prefix-icon="OfficeBuilding"
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="register-btn"
              :loading="loading"
              @click="handleRegister"
            >
              注 册
            </el-button>
          </el-form-item>
        </el-form>

        <div class="register-tip">
          <span>已有账号？</span>
          <el-link type="primary" :underline="false" @click="goLogin">返回登录</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register as apiRegister } from '@/api/auth'
import { ElMessage, FormInstance, FormRules } from 'element-plus'
import { Cpu, Coin, Grid, User } from '@element-plus/icons-vue'

const router = useRouter()
const registerFormRef = ref<FormInstance>()
const loading = ref(false)

const registerForm = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  email: '',
  phone: '',
  tenantCode: ''
})

const validateConfirmPassword = (rule: any, value: string, callback: any) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需在 3-20 个字符之间', trigger: 'blur' },
    { pattern: /^[a-zA-Z][a-zA-Z0-9_]*$/, message: '用户名只能包含字母、数字和下划线，且以字母开头', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { max: 50, message: '昵称长度不能超过 50 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需在 6-32 个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

async function handleRegister() {
  if (!registerFormRef.value) return
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res: any = await apiRegister(registerForm)
        if (res.code === 200) {
          ElMessage.success('注册成功，请登录')
          router.push('/login')
        }
      } catch (e: any) {
        console.error('Register error:', e)
      } finally {
        loading.value = false
      }
    }
  })
}

function goLogin() {
  router.push('/login')
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #0f172a;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

.register-container::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -20%;
  width: 60%;
  height: 200%;
  background: radial-gradient(ellipse at center, rgba(37, 99, 235, 0.15) 0%, transparent 60%);
  pointer-events: none;
}

.register-container::after {
  content: '';
  position: absolute;
  bottom: -50%;
  right: -20%;
  width: 60%;
  height: 200%;
  background: radial-gradient(ellipse at center, rgba(8, 145, 178, 0.12) 0%, transparent 60%);
  pointer-events: none;
}

.register-card {
  width: 900px;
  max-width: 100%;
  background: #fff;
  border-radius: 16px;
  display: flex;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.register-left {
  width: 45%;
  background: #172554;
  padding: 36px 32px;
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  position: relative;
  overflow: hidden;
}

.register-left::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 30% 20%, rgba(37, 99, 235, 0.25) 0%, transparent 50%);
  pointer-events: none;
}

.brand-header {
  display: flex;
  align-items: center;
  gap: 12px;
  position: relative;
  z-index: 2;
}

.brand-logo-sm {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: -0.5px;
}

.brand-name {
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.svg-container {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
  margin: 16px 0;
}

.network-svg {
  width: 100%;
  max-width: 320px;
  height: auto;
}

.conn-line {
  stroke: rgba(56, 189, 248, 0.25);
  stroke-width: 1.5;
}

.node-group {
  transform-origin: center;
}

.node {
  transition: all 0.3s ease;
}

.node-glow {
  opacity: 0.5;
  animation: glow 3s ease-in-out infinite;
}

.float-1 { animation: float1 6s ease-in-out infinite; }
.float-2 { animation: float2 7s ease-in-out infinite; }
.float-3 { animation: float3 5.5s ease-in-out infinite; }
.float-4 { animation: float4 6.5s ease-in-out infinite; }
.float-5 { animation: float5 5s ease-in-out infinite; }
.float-6 { animation: float6 7.5s ease-in-out infinite; }

@keyframes glow {
  0%, 100% { opacity: 0.3; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.15); }
}

@keyframes float1 {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

@keyframes float2 {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

@keyframes float3 {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
}

@keyframes float4 {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-7px); }
}

@keyframes float5 {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-9px); }
}

@keyframes float6 {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.data-dot-1 {
  offset-path: path('M 80 80 L 200 60');
  animation: moveDot 3s linear infinite;
}

.data-dot-2 {
  offset-path: path('M 200 60 L 320 100');
  animation: moveDot 4s linear infinite 0.5s;
}

.data-dot-3 {
  offset-path: path('M 120 200 L 180 180');
  animation: moveDot 3.5s linear infinite 1s;
}

.data-dot-4 {
  offset-path: path('M 180 180 L 280 220');
  animation: moveDot 4.5s linear infinite 1.5s;
}

@keyframes moveDot {
  0% { offset-distance: 0%; opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { offset-distance: 100%; opacity: 0; }
}

.features {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px 12px;
  position: relative;
  z-index: 2;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  opacity: 0.9;
  text-align: center;
}

.feature-icon {
  width: 36px;
  height: 36px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.feature-icon .el-icon {
  font-size: 18px;
  color: #38bdf8;
}

.register-right {
  flex: 1;
  padding: 40px 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  max-height: 90vh;
  overflow-y: auto;
}

.register-title {
  font-size: 26px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.register-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0 0 24px 0;
}

.register-form {
  margin-bottom: 16px;
}

.register-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  background: #0284c7;
  border: none;
}

.register-btn:hover {
  background: #0369a1;
}

.register-tip {
  margin-top: 8px;
  text-align: center;
  font-size: 14px;
  color: #606266;
}

.register-tip .el-link {
  margin-left: 8px;
}

@media (max-width: 768px) {
  .register-card {
    flex-direction: column;
  }
  .register-left {
    width: 100%;
    padding: 20px 24px;
  }
  .svg-container {
    display: none;
  }
  .features {
    display: none;
  }
  .register-right {
    padding: 30px 24px;
  }
}
</style>
