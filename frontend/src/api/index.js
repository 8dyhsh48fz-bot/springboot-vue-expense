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
    if (body.code !== 0) {
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body.data
  },
  (error) => Promise.reject(new Error(error.message || '网络错误'))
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
