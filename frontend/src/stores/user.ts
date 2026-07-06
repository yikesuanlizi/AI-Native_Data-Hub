import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as apiLogin, getUserInfo, logout as apiLogout } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<any>(null)
  const tenantId = ref<string>(localStorage.getItem('tenantId') || '')

  const isLoggedIn = computed(() => !!token.value)

  async function login(form: any) {
    const res: any = await apiLogin(form)
    if (res.code === 200 && res.data) {
      token.value = res.data.token
      userInfo.value = res.data
      tenantId.value = res.data.tenantId || ''
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('tenantId', res.data.tenantId || '')
    }
    return res
  }

  async function fetchUserInfo() {
    try {
      const res: any = await getUserInfo()
      if (res.code === 200 && res.data) {
        userInfo.value = res.data
      }
      return res
    } catch (e) {
      return null
    }
  }

  async function logout() {
    try {
      await apiLogout()
    } catch (e) {
      console.error('Logout error:', e)
    }
    token.value = ''
    userInfo.value = null
    tenantId.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('tenantId')
    router.push('/login')
  }

  return {
    token,
    userInfo,
    tenantId,
    isLoggedIn,
    login,
    fetchUserInfo,
    logout
  }
})
