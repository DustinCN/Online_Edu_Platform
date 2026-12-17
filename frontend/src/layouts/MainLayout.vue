<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <span class="logo">学</span>
        <span>在线教育平台</span>
      </div>
      <nav>
        <template v-if="auth.isTeacher">
          <router-link v-for="item in teacherNav" :key="item.to" :to="item.to" class="nav-link" active-class="active">
            <span>{{ item.icon }}</span><span>{{ item.label }}</span>
          </router-link>
        </template>
        <template v-else>
          <router-link v-for="item in studentNav" :key="item.to" :to="item.to" class="nav-link" active-class="active">
            <span>{{ item.icon }}</span><span>{{ item.label }}</span>
          </router-link>
        </template>
        <router-link v-if="auth.isTeacher" to="/courses" class="nav-link">
          <span>📚</span><span>课程中心</span>
        </router-link>
      </nav>
      <div class="sidebar-footer">v1.0.0 · 在线教育平台</div>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <h1>{{ currentTitle }}</h1>
        <div class="user-info">
          <span class="role-tag">{{ auth.isTeacher ? '教师' : '学生' }}</span>
          <span class="avatar">{{ avatarChar }}</span>
          <span>{{ auth.name }}（{{ auth.userId }}）</span>
          <button class="btn btn-outline btn-sm" @click="logout">退出</button>
        </div>
      </header>
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { auth } from '@/store/auth'
import { notify } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()

const studentNav = [
  { to: '/student/courses', label: '课程中心', icon: '📖' },
  { to: '/student/mine', label: '我的选课', icon: '📝' },
  { to: '/student/transcript', label: '我的成绩', icon: '🏆' }
]
const teacherNav = [
  { to: '/teacher/courses', label: '我的课程', icon: '📘' },
  { to: '/teacher/courses/new', label: '新建课程', icon: '➕' }
]

const currentTitle = computed(() => route.meta?.title || '')
const avatarChar = computed(() => (auth.name ? auth.name.charAt(0) : '?'))

function logout() {
  auth.logout()
  notify.info('已退出登录')
  router.push({ name: 'login' })
}
</script>
