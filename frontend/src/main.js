import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'
import './style.css'
import App from './App.vue'
import router from './router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from './stores/user'

// 创建应用实例
const app = createApp(App)

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 配置axios全局拦截器
axios.interceptors.response.use(
  response => response,
  error => {
    // 处理401未授权错误（token过期或无效）
    if (error.response && error.response.status === 401) {
      const message = error.response.data?.message || '未授权，请重新登录'
      
      // 显示错误提示
      ElMessage({
        type: 'error',
        message: message,
        duration: 3000
      })
      
      // 获取用户store
      const userStore = useUserStore()
      
      // 清除认证信息
      userStore.clearAuthData()
      
      // 重定向到登录页面
      router.push('/login')
    } else {
      // 处理其他错误
      const message = error.response?.data?.message || '网络请求失败，请稍后重试'
      ElMessage({
        type: 'error',
        message: message,
        duration: 3000
      })
    }
    
    return Promise.reject(error)
  }
)

// 使用插件
app.use(createPinia())
app.use(ElementPlus)
app.use(router)

// 挂载应用
app.mount('#app')
