import request from './request'

export const scoreApi = {
  mine: () => request.get('/api/scores/mine'),
  courseScores: (courseId) => request.get(`/api/scores/course/${courseId}`),
  record: (data) => request.post('/api/scores', data),
  update: (scoreId, data) => request.put(`/api/scores/${scoreId}`, data),
  remove: (scoreId) => request.delete(`/api/scores/${scoreId}`)
}
