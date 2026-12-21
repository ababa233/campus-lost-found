import http from './http'

export const authApi = {
  login: (data) => http.post('/auth/login', data),
  register: (data) => http.post('/auth/register', data),
  forgotPassword: (data) => http.post('/auth/forgot-password', data),
  me: () => http.get('/auth/me')
}

export const itemApi = {
  list: (params) => http.get('/items', { params }),
  get: (id) => http.get(`/items/${id}`),
  create: (data) => http.post('/items', data),
  update: (id, data) => http.put(`/items/${id}`, data),
  remove: (id) => http.delete(`/items/${id}`),
  claim: (id, answer) => http.post(`/items/${id}/claim`, { answer }),
  changeStatus: (id, status) => http.post(`/items/${id}/status`, { status }),
  timeline: (id) => http.get(`/items/${id}/timeline`),
  matches: (id) => http.get(`/items/${id}/matches`)
}

export const categoryApi = {
  list: () => http.get('/categories'),
  create: (data) => http.post('/categories', data),
  update: (id, data) => http.put(`/categories/${id}`, data),
  remove: (id) => http.delete(`/categories/${id}`)
}

export const insightApi = {
  stats: () => http.get('/stats'),
  zones: () => http.get('/zones'),
  matchesOverview: () => http.get('/matches')
}

export const adminApi = {
  dashboard: () => http.get('/admin/dashboard'),
  users: () => http.get('/admin/users'),
  toggleUser: (id) => http.post(`/admin/users/${id}/toggle`)
}
