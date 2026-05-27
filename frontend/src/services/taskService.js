import api from './api'

// Auth
export const authService = {
  register: (data) => api.post('/api/auth/register', data),
  login: (data) => api.post('/api/auth/login', data),
}

// Tasks
export const taskService = {
  getAll: (params) => api.get('/api/tasks', { params }),
  getById: (id) => api.get(`/api/tasks/${id}`),
  create: (data) => api.post('/api/tasks', data),
  createWithAi: (data) => api.post('/api/tasks/ai-create', data),
  getAiSuggestion: (title) => api.post('/api/tasks/ai-suggest', { title }),
  update: (id, data) => api.put(`/api/tasks/${id}`, data),
  delete: (id) => api.delete(`/api/tasks/${id}`),
  getSummary: () => api.get('/api/tasks/summary'),
}
