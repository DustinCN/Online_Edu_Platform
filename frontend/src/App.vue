<template>
  <div v-if="isCatalog" class="public-page">
    <header>
      <router-link to="/courses" class="brand">在线教育平台 · 课程中心</router-link>
      <nav v-if="!auth.isLoggedIn" aria-label="账号">
        <router-link to="/register/student">学生注册</router-link>
        <router-link to="/register/teacher">教师注册</router-link>
        <router-link to="/login" class="btn btn-primary btn-sm">登录</router-link>
      </nav>
      <nav v-else aria-label="个人中心">
        <router-link :to="auth.isTeacher ? '/teacher/courses' : '/student/mine'">
          {{ auth.isTeacher ? '我的课程' : '我的选课' }}
        </router-link>
        <button class="btn btn-outline btn-sm" @click="signOut">退出登录</button>
      </nav>
    </header>
    <main><router-view /></main>
  </div>
  <router-view v-else />
  <ToastContainer />
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ToastContainer from '@/components/ToastContainer.vue'
import { auth } from '@/store/auth'

const route = useRoute()
const router = useRouter()
const isCatalog = computed(() => ['course-catalog', 'course-detail'].includes(route.name))
function signOut() {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.public-page { max-width: 1160px; margin: auto; padding: 24px clamp(16px, 4vw, 40px); }
header, nav { display: flex; align-items: center; gap: 18px; flex-wrap: wrap; }
header { justify-content: space-between; margin-bottom: 28px; }
.brand { font-size: 20px; font-weight: 700; color: var(--text); }
</style>
