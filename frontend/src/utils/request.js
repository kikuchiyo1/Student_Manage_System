import axios from 'axios'
import { message } from 'antd'
import { getToken, removeToken } from './auth'

// axios 实例封装：统一携带 token、错误处理
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截：携带 token
request.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截：统一处理业务码
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code && res.code !== 200) {
      message.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  error => {
    if (error.response && error.response.status === 401) {
      message.error('登录已过期，请重新登录')
      removeToken()
      // 跳转登录
      setTimeout(() => {
        window.location.href = '/login'
      }, 1000)
    } else {
      message.error(error.response?.data?.message || error.message || '网络异常')
    }
    return Promise.reject(error)
  }
)

export default request
