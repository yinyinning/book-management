import axios, { type AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

// 后端统一返回结构 { code, message, data }
export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data: T
}

// 请求超时时间（毫秒）
const REQUEST_TIMEOUT = 5000

const instance = axios.create({
  baseURL: '/api',
  timeout: REQUEST_TIMEOUT,
})

instance.interceptors.request.use((config) => {
  const token = useAuthStore().token
  if (token) {
    config.headers.satoken = token
  }
  return config
})

instance.interceptors.response.use(
  (response) => {
    // 后端统一用 { code, message, data } 包裹，这里直接取出 data；
    // axios 拦截器签名要求返回 AxiosResponse，但这里实际返回解包后的 data，故用 as any 打通类型
    return (response.data as ApiResponse).data as any
  },
  (error) => {
    const data = error.response?.data as ApiResponse | undefined
    if (data) {
      ElMessage.error(data.message || '请求失败，请稍后再试')
      if (data.code === 401) {
        useAuthStore().logout()
        router.push('/login')
      }
    } else {
      ElMessage.error('网络异常或服务未启动，请稍后再试')
    }
    return Promise.reject(error)
  }
)

// 类型安全的请求方法：调用方通过泛型指定返回 data 的类型
const request = {
  get: <T>(url: string, config?: AxiosRequestConfig) => instance.get<unknown, T>(url, config),
  post: <T>(url: string, data?: unknown, config?: AxiosRequestConfig) => instance.post<unknown, T>(url, data, config),
  put: <T>(url: string, data?: unknown, config?: AxiosRequestConfig) => instance.put<unknown, T>(url, data, config),
  delete: <T>(url: string, config?: AxiosRequestConfig) => instance.delete<unknown, T>(url, config),
}

export default request
