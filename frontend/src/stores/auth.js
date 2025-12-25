import { defineStore } from 'pinia'
import { ref } from 'vue'
import { travelService } from '../services/travelService'
import router from '../router'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(null)

  const login = async (username, password) => {
    try {
      const response = await travelService.login(username, password)
      token.value = response.token
      user.value = response.user
      localStorage.setItem('token', response.token)
      return { success: true }
    } catch (error) {
      const errorMessage = error.response?.data?.error || error.message || '登录失败'
      return { success: false, error: errorMessage }
    }
  }

  const register = async (username, password, email) => {
    try {
      const response = await travelService.register(username, password, email)
      token.value = response.token
      localStorage.setItem('token', response.token)
      return { success: true }
    } catch (error) {
      const errorMessage = error.response?.data?.error || error.message || '注册失败'
      return { success: false, error: errorMessage }
    }
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    router.push('/login')
  }

  return {
    token,
    user,
    login,
    register,
    logout
  }
})
