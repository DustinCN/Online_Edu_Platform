<template>
  <div>
    <div class="toolbar">
      <div class="search">
        <input v-model="keyword" placeholder="搜索课程号 / 课程名 / 教师" @keyup.enter="load" />
      </div>
      <button class="btn btn-primary" @click="load">搜索</button>
      <button class="btn btn-outline" @click="reset">重置</button>
      <span class="text-muted" style="margin-left:auto;">共 {{ courses.length }} 门开放课程</span>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="courses.length === 0" class="empty">
      <div class="icon">📭</div>
      <div v-if="keyword.trim()">未找到匹配的课程，请换个关键词或点击重置。</div>
      <template v-else>
        <div>暂无开放课程</div>
        <p v-if="!auth.isLoggedIn">
          初次使用？请先<router-link to="/register/teacher">注册教师账号</router-link>，登录后新建并开放课程。
        </p>
        <p v-else-if="auth.isTeacher"><router-link to="/teacher/courses/new">新建课程</router-link></p>
        <p v-else>教师开放课程后，你就可以在这里选课了。</p>
      </template>
    </div>

    <div v-else class="course-grid">
      <div v-for="c in courses" :key="c.courseId" class="course-card">
        <div class="thumb">{{ c.courseName.charAt(0) }}</div>
        <div class="body">
          <div class="flex-between">
            <h3 class="title">{{ c.courseName }}</h3>
            <span class="tag tag-type">{{ c.courseType }}</span>
          </div>
          <div class="meta">课程号：{{ c.courseId }}</div>
          <div class="meta">主讲：{{ c.teacherName || c.teacherId || '-' }} · {{ c.semester }}</div>
          <div class="meta">{{ c.credit }} 学分 · {{ c.hours }} 学时</div>
          <p class="desc">{{ c.description || '暂无简介' }}</p>
        </div>
        <div class="footer">
          <router-link :to="`/courses/${c.courseId}`" class="btn btn-outline btn-sm">查看详情</router-link>
          <button v-if="auth.isStudent" class="btn btn-primary btn-sm" :disabled="enrollingId === c.courseId" @click="enroll(c)">
            {{ enrollingId === c.courseId ? '选课中...' : '立即选课' }}
          </button>
          <router-link v-else-if="!auth.isLoggedIn" :to="{ name: 'login', query: { redirect: `/courses/${c.courseId}` } }" class="btn btn-primary btn-sm">登录选课</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { courseApi } from '@/api/course'
import { enrollmentApi } from '@/api/enrollment'
import { auth } from '@/store/auth'
import { notify } from '@/composables/useToast'

const keyword = ref('')
const courses = ref([])
const loading = ref(false)
const enrollingId = ref('')

async function load() {
  loading.value = true
  try {
    courses.value = (await courseApi.list(keyword.value.trim())) || []
  } finally {
    loading.value = false
  }
}

function reset() {
  keyword.value = ''
  load()
}

async function enroll(course) {
  if (!confirm(`确认选择课程「${course.courseName}」？`)) return
  enrollingId.value = course.courseId
  try {
    await enrollmentApi.enroll(course.courseId)
    notify.success('选课成功')
  } finally {
    enrollingId.value = ''
  }
}

onMounted(load)
</script>
