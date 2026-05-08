import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

// 创建 axios 实例
const service = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 15000
})

// 请求拦截器
service.interceptors.request.use(config => {
  // 判断是否是管理员请求
  const isAdminRequest = config.url.includes('/api/admin')

  if (isAdminRequest) {
    const adminToken = sessionStorage.getItem('adminToken')
    if (adminToken) {
      config.headers.Authorization = `Bearer ${adminToken}`
    }
  } else {
    const userToken = sessionStorage.getItem('userToken')
    if (userToken) {
      config.headers.Authorization = `Bearer ${userToken}`
    }
  }

  // 添加语言头
  const lang = localStorage.getItem('lang') || 'zh-CN'
  config.headers['Accept-Language'] = lang

  return config
}, error => {
  return Promise.reject(error)
})

// 响应拦截器
service.interceptors.response.use(response => {
  return response
}, error => {
  if (error.response && error.response.status === 401) {
    sessionStorage.removeItem('userToken')
    sessionStorage.removeItem('user')
    sessionStorage.removeItem('adminToken')
    sessionStorage.removeItem('adminUser')

    const msg = error.response.data?.msg || '未登录或登录已过期'
    ElMessage.error(msg)

    if (!window.location.pathname.includes('/login')) {
      router.push('/login')
    }
  }
  return Promise.reject(error)
})

export default service
