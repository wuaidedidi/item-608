import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '../api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  
  const isLoggedIn = computed(() => !!token.value)
  
  const setAuth = (authData) => {
    token.value = authData.token
    user.value = {
      userId: authData.userId,
      username: authData.username,
      nickname: authData.nickname,
      role: authData.role,
      avatar: authData.avatar
    }
    localStorage.setItem('token', authData.token)
    localStorage.setItem('user', JSON.stringify(user.value))
  }
  
  const updateUser = (userData) => {
    user.value = { ...user.value, ...userData }
    localStorage.setItem('user', JSON.stringify(user.value))
  }
  
  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }
  
  const fetchProfile = async () => {
    try {
      const res = await api.get('/api/auth/profile')
      if (res.data.code === 200) {
        updateUser(res.data.data)
      }
    } catch (e) {
      console.error('获取用户信息失败', e)
    }
  }
  
  return {
    token,
    user,
    isLoggedIn,
    setAuth,
    updateUser,
    logout,
    fetchProfile
  }
})
