import request from './request'

export const enrollmentApi = {
  enroll: (courseId) => request.post('/api/enrollments', { courseId }),
  mine: () => request.get('/api/enrollments/mine')
}
