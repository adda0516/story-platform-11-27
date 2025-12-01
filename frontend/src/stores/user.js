import { defineStore } from 'pinia'
import axios from 'axios'

// API基础URL
const API_BASE_URL = import.meta.env.VITE_APP_API_BASE_URL || 'http://localhost:8080/api'

// 用户状态管理
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    loading: false,
    error: null
  }),

  getters: {
    isAuthenticated: (state) => !!state.token,
    username: (state) => state.userInfo?.username || '',
    userId: (state) => state.userInfo?.id || null
  },

  actions: {
    // 设置认证信息
    setAuthData(token, userInfo) {
      this.token = token
      this.userInfo = userInfo
      localStorage.setItem('token', token)
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
      
      // 设置axios默认请求头
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
    },

    // 清除认证信息
    clearAuthData() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      delete axios.defaults.headers.common['Authorization']
    },

    // 用户注册
    async register(userData) {
      this.loading = true
      this.error = null
      try {
        const response = await axios.post(`${API_BASE_URL}/auth/register`, userData)
        this.loading = false
        return response.data
      } catch (error) {
        this.loading = false
        this.error = error.response?.data?.message || '注册失败'
        throw error
      }
    },

    // 用户登录
    async login(credentials) {
      this.loading = true
      this.error = null
      try {
        const response = await axios.post(`${API_BASE_URL}/auth/login`, credentials)
        const { token, userId, username, email } = response.data.data
        
        // 设置认证信息
        this.setAuthData(token, {
          id: userId,
          username,
          email
        })
        
        this.loading = false
        return response.data
      } catch (error) {
        this.loading = false
        this.error = error.response?.data?.message || '登录失败'
        throw error
      }
    },

    // 用户登出
    logout() {
      this.clearAuthData()
    },

    // 初始化认证状态
    initAuth() {
      const token = localStorage.getItem('token')
      if (token) {
        axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
      }
    }
  }
})