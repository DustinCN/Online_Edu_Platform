import { createRouter, createWebHistory } from 'vue-router'
import { auth } from '@/store/auth'

const routes = [
  {
    path: '/',
    redirect: '/courses'
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/Login.vue'),
    meta: { guest: true, title: '登录' }
  },
  {
    path: '/register/student',
    name: 'register-student',
    component: () => import('@/views/RegisterStudent.vue'),
    meta: { guest: true, title: '学生注册' }
  },
  {
    path: '/register/teacher',
    name: 'register-teacher',
    component: () => import('@/views/RegisterTeacher.vue'),
    meta: { guest: true, title: '教师注册' }
  },
  {
    path: '/courses',
    name: 'course-catalog',
    component: () => import('@/views/CourseCatalog.vue'),
    meta: { title: '课程中心' }
  },
  {
    path: '/courses/:courseId',
    name: 'course-detail',
    component: () => import('@/views/CourseDetail.vue'),
    meta: { title: '课程详情' }
  },
  {
    path: '/student',
    component: () => import('@/layouts/MainLayout.vue'),
    meta: { requiresAuth: true, role: 'STUDENT' },
    children: [
      { path: '', redirect: '/student/courses' },
      { path: 'courses', name: 'student-courses', component: () => import('@/views/CourseCatalog.vue'), meta: { title: '课程中心' } },
      { path: 'mine', name: 'student-mine', component: () => import('@/views/student/MyCourses.vue'), meta: { title: '我的选课' } },
      { path: 'transcript', name: 'student-transcript', component: () => import('@/views/student/Transcript.vue'), meta: { title: '我的成绩' } }
    ]
  },
  {
    path: '/teacher',
    component: () => import('@/layouts/MainLayout.vue'),
    meta: { requiresAuth: true, role: 'TEACHER' },
    children: [
      { path: '', redirect: '/teacher/courses' },
      { path: 'courses', name: 'teacher-courses', component: () => import('@/views/teacher/TeachingCourses.vue'), meta: { title: '我的课程' } },
      { path: 'courses/new', name: 'teacher-course-new', component: () => import('@/views/teacher/CourseForm.vue'), meta: { title: '新建课程' } },
      { path: 'courses/:courseId/edit', name: 'teacher-course-edit', component: () => import('@/views/teacher/CourseForm.vue'), meta: { title: '编辑课程' } },
      { path: 'courses/:courseId/scores', name: 'teacher-course-scores', component: () => import('@/views/teacher/CourseScores.vue'), meta: { title: '成绩管理' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/courses' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to) => {
  document.title = to.meta?.title ? `${to.meta.title} - 在线教育平台` : '在线教育平台'

  if (to.meta.requiresAuth) {
    if (!auth.isLoggedIn) {
      return { name: 'login', query: { redirect: to.fullPath } }
    }
    if (to.meta.role && auth.role !== to.meta.role) {
      // 角色不匹配，跳转到对应角色的首页
      return auth.role === 'TEACHER' ? { name: 'teacher-courses' } : { name: 'student-courses' }
    }
  } else if (to.meta.guest && auth.isLoggedIn) {
    return auth.role === 'TEACHER' ? { name: 'teacher-courses' } : { name: 'student-courses' }
  }
  return true
})

export default router
