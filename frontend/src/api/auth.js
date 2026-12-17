import request from './request'

export const authApi = {
  login: (data) => request.post('/api/auth/login', data),
  registerStudent: (data) => request.post('/api/auth/student/register', data),
  registerTeacher: (data) => request.post('/api/auth/teacher/register', data)
}
