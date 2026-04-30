/**
 * Axios请求封装
 * 提供统一的HTTP请求处理
 *
 * @author sunhui
 * @since 1.0.0
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { auth } from '@/utils/auth'

/**
 * 创建axios实例
 * 配置基础URL和超时时间
 */
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

/**
 * 请求拦截器
 * 自动添加Token到请求头
 */
request.interceptors.request.use(
  config => {
    const token = auth.getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 统一处理响应结果和错误
 */
request.interceptors.response.use(
  response => {
    const result = response.data
    // 业务状态码200表示成功
    if (result.code === 200) {
      return result.data
    } else {
      ElMessage.error(result.message || '操作失败')
      return Promise.reject(new Error(result.message))
    }
  },
  error => {
    console.error('响应错误:', error)

    if (error.response) {
      const status = error.response.status
      const message = error.response.data?.message || '请求失败'

      switch (status) {
        case 401:
          ElMessage.error('未登录或登录已过期')
          auth.logout()
          window.location.href = '/login'
          break
        case 403:
          ElMessage.error('没有权限访问')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器错误')
          break
        default:
          ElMessage.error(message)
      }
    } else {
      ElMessage.error('网络错误，请检查连接')
    }

    return Promise.reject(error)
  }
)

export default request
