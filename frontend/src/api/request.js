import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
}, error => Promise.reject(error))

request.interceptors.response.use(response => {
  return response.data
}, error => {
  ElMessage.error(error.response?.data?.message || '请求失败')
  return Promise.reject(error)
})

export default request
