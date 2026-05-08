import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'flag-icons/css/flag-icons.min.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import i18n from './i18n'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from './stores/user'

// Add Axios Interceptor for dynamic token selection
axios.interceptors.request.use(config => {
  // Check if it's an admin-specific API request
  const isAdminRequest = config.url.includes('/api/admin')
  
  if (isAdminRequest) {
    // Use sessionStorage for tab isolation
    const adminToken = sessionStorage.getItem('adminToken')
    if (adminToken) {
      config.headers.Authorization = `Bearer ${adminToken}`
    }
  } else {
    // For non-admin requests, prefer userToken
    const userToken = sessionStorage.getItem('userToken')
    if (userToken) {
      config.headers.Authorization = `Bearer ${userToken}`
    }
  }
  
  // Add Language Header
  const lang = localStorage.getItem('lang') || 'zh-CN'
  config.headers['Accept-Language'] = lang
  
  return config
}, error => {
  return Promise.reject(error)
})

// Add Response Interceptor for global error handling
axios.interceptors.response.use(response => {
  return response
}, error => {
  if (error.response && error.response.status === 401) {
    // Only redirect to login on 401 Unauthorized
    sessionStorage.removeItem('userToken')
    sessionStorage.removeItem('user')
    sessionStorage.removeItem('adminToken')
    sessionStorage.removeItem('adminUser')

    try {
      const userStore = useUserStore()
      if (userStore) {
        userStore.token = ''
        userStore.userInfo = {}
      }
    } catch (e) {
      console.error(e)
    }

    const msg = error.response.data && error.response.data.msg 
                ? error.response.data.msg 
                : '未登录或登录已过期'
    ElMessage.error(msg)

    // Redirect to login if not already there
    if (!window.location.pathname.includes('/login')) {
      router.push('/login')
    }
  }
  // For other errors (400, 403, 500), just reject the promise so components can handle it
  return Promise.reject(error)
})

const app = createApp(App)
const pinia = createPinia()

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(pinia)
app.use(router)
app.use(ElementPlus, {
  locale: zhCn,
})
app.use(i18n)
app.mount('#app')
