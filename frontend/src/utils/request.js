import axios from 'axios'
import { Message } from 'element-ui'
import store from '@/store'
import router from '@/router'

const service = axios.create({
  baseURL: '/api',
  timeout: 30000
})

service.interceptors.request.use(
  config => {
    const token = store.getters.token
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => Promise.reject(error)
)

service.interceptors.response.use(
  response => {
    const newToken = response.headers['x-refresh-token']
    if (newToken) {
      store.commit('SET_TOKEN', newToken)
    }

    const res = response.data
    if (res.code !== 200) {
      if (res.code !== 401) {
        Message.error(res.message || '请求失败')
      }
      if (res.code === 401) {
        store.dispatch('logout')
        router.push('/login')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    const config = error.config
    if (!config || !config._retryCount) {
      config._retryCount = 0
    }
    if (config._retryCount < 2 && (!error.response || error.response.status >= 500)) {
      config._retryCount++
      return new Promise(resolve => setTimeout(resolve, 1000)).then(() => service(config))
    }
    if (error.response && error.response.status === 429) {
      Message.warning('操作太频繁，请稍后再试')
    } else if (error.code === 'ECONNABORTED') {
      Message.error('请求超时，请检查网络连接')
    } else if (!error.response) {
      Message.error('无法连接服务器，请确认后端已启动')
    } else {
      Message.error(error.message || '网络异常')
    }
    return Promise.reject(error)
  }
)

export default service
