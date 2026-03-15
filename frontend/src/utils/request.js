import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import router from '@/router'

// 创建 axios 实例
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 是否正在刷新 token 的标志
let isRefreshing = false
// 重试队列
let requestsQueue = []

// 执行重试队列
const executeQueue = (token) => {
  requestsQueue.forEach(cb => cb(token))
  requestsQueue = []
}

// 请求拦截器
request.interceptors.request.use(
  config => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers['Authorization'] = `Bearer ${userStore.token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    // 如果是 blob 类型（文件下载），直接返回
    if (response.config.responseType === 'blob') {
      return response
    }

    const res = response.data

    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')

      // 401 未登录或 token 过期
      if (res.code === 401) {
        const userStore = useUserStore()
        userStore.logout()
        router.push('/login')
      }

      return Promise.reject(new Error(res.message || '请求失败'))
    }

    return res
  },
  async error => {
    const originalRequest = error.config

    // 如果是 401 错误且尚未重试过
    if (error.response && error.response.status === 401 && !originalRequest._retry) {
      // 如果 token 已过期，尝试刷新
      const userStore = useUserStore()

      if (isRefreshing) {
        // 如果正在刷新 token，将请求加入队列
        return new Promise((resolve) => {
          requestsQueue.push((newToken) => {
            originalRequest.headers['Authorization'] = `Bearer ${newToken}`
            resolve(request(originalRequest))
          })
        })
      }

      originalRequest._retry = true
      isRefreshing = true

      try {
        // 尝试刷新 token
        const res = await axios.post('/api/user/refresh-token', null, {
          headers: {
            'Authorization': `Bearer ${userStore.token}`
          }
        })

        if (res.data.code === 200 && res.data.data.token) {
          const newToken = res.data.data.token
          userStore.setToken(newToken)

          // 执行重试队列
          executeQueue(newToken)

          // 重试原请求
          originalRequest.headers['Authorization'] = `Bearer ${newToken}`
          return request(originalRequest)
        } else {
          // 刷新失败，退出登录
          userStore.logout()
          router.push('/login')
        }
      } catch (refreshError) {
        // 刷新失败，退出登录
        userStore.logout()
        router.push('/login')
        return Promise.reject(refreshError)
      } finally {
        isRefreshing = false
      }
    }

    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
