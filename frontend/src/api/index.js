import axios from 'axios'

const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// Backend wraps every response as { code, message, data }.
// Unwrap it here so callers only deal with data, and turn
// business errors into rejected promises with a readable message.
http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (!body || typeof body !== 'object' || typeof body.code !== 'number') {
      return Promise.reject(new Error('服务响应格式异常，请确认后端已正常启动'))
    }
    if (body.code !== 0) {
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body.data
  },
  (error) => {
    // Prefer the backend's own message when present. Proxy failures
    // (502/503/504) usually have no JSON message and fall through to
    // the status-code branch below.
    const backendMessage = error.response?.data?.message
    if (backendMessage) {
      return Promise.reject(new Error(backendMessage))
    }
    if (error.response?.status >= 502) {
      return Promise.reject(new Error('无法连接到后端服务，请确认 8080 端口已启动'))
    }
    if (error.code === 'ECONNABORTED') {
      return Promise.reject(new Error('请求超时，请稍后重试'))
    }
    return Promise.reject(new Error(error.message || '网络错误'))
  }
)

export const categoryApi = {
  list: (type) => http.get('/categories', { params: type ? { type } : {} }),
  create: (data) => http.post('/categories', data),
  update: (id, data) => http.put(`/categories/${id}`, data),
  remove: (id) => http.delete(`/categories/${id}`)
}

export const recordApi = {
  list: (params) => http.get('/records', { params }),
  create: (data) => http.post('/records', data),
  update: (id, data) => http.put(`/records/${id}`, data),
  remove: (id) => http.delete(`/records/${id}`)
}

export const statsApi = {
  monthly: (month) => http.get('/stats/monthly', { params: month ? { month } : {} })
}
