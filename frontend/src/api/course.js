import request from './request'

export const courseApi = {
  list: (keyword) => request.get('/api/courses', { params: keyword ? { keyword } : {} }),
  detail: (courseId) => request.get(`/api/courses/${courseId}`),
  myTeaching: () => request.get('/api/courses/mine/teaching'),
  create: (data) => request.post('/api/courses', data),
  update: (courseId, data) => request.put(`/api/courses/${courseId}`, data),
  changeStatus: (courseId, status) =>
    request.patch(`/api/courses/${courseId}/status`, { status }),
  remove: (courseId) => request.delete(`/api/courses/${courseId}`)
}
