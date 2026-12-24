import axios from 'axios'

const api = axios.create({ baseURL: '/api', timeout: 15000 })
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})
api.interceptors.response.use(
  response => {
    const body = response.data
    if (body && typeof body.code === 'number') {
      if (body.code === 200) return body.data
      return Promise.reject(new Error(body.msg || '请求失败'))
    }
    return body
  },
  error => {
    if (error.response?.status === 401 || error.response?.data?.code === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      if (!location.pathname.startsWith('/login')) location.href = '/login'
    }
    return Promise.reject(new Error(error.response?.data?.msg || error.message || '网络异常'))
  }
)
export const put = (url, data) => api.put(url, data)
export const post = (url, data) => api.post(url, data)
export const del = (url) => api.delete(url)
export default api