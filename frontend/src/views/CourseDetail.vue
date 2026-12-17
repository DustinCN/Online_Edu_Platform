<template>
  <div v-if="loading" class="loading">加载中...</div>
  <div v-else-if="course" class="card">
    <div class="flex-between">
      <div>
        <h2 style="margin:0;">{{ course.courseName }}</h2>
        <div class="text-muted" style="margin-top:4px;">课程号：{{ course.courseId }}</div>
      </div>
      <div>
        <span class="tag tag-type">{{ course.courseType }}</span>
        <span class="tag" :class="Number(course.status) === 1 ? 'tag-open' : 'tag-closed'" style="margin-left:6px;">
          {{ Number(course.status) === 1 ? '开放' : '已下架' }}
        </span>
      </div>
    </div>

    <div class="detail-meta">
      <div class="item"><div class="k">主讲教师</div><div class="v">{{ course.teacherName || course.teacherId || '-' }}</div></div>
      <div class="item"><div class="k">开课学期</div><div class="v">{{ course.semester }}</div></div>
      <div class="item"><div class="k">学分</div><div class="v">{{ course.credit }}</div></div>
      <div class="item"><div class="k">学时</div><div class="v">{{ course.hours }}</div></div>
      <div class="item"><div class="k">创建时间</div><div class="v">{{ formatDateTime(course.createdAt) }}</div></div>
      <div class="item"><div class="k">更新时间</div><div class="v">{{ formatDateTime(course.updatedAt) }}</div></div>
    </div>

    <div style="margin-top:8px;">
      <div class="field-label">课程简介</div>
      <div style="white-space:pre-wrap;color:#374151;">{{ course.description || '暂无简介' }}</div>
    </div>

    <div class="mt-16" style="display:flex;gap:10px;">
      <button v-if="auth.isStudent && Number(course.status) === 1" class="btn btn-primary" :disabled="enrolling" @click="enroll">
        {{ enrolling ? '选课中...' : '立即选课' }}
      </button>
      <router-link v-else-if="!auth.isLoggedIn" :to="{ name: 'login', query: { redirect: $route.fullPath } }" class="btn btn-primary">登录后选课</router-link>
      <router-link :to="auth.isStudent ? '/student/courses' : '/courses'" class="btn btn-outline">返回课程列表</router-link>
    </div>
  </div>
  <div v-else class="empty">
    <p>无法查看这门课程，请检查课程是否开放或重新登录。</p>
    <router-link to="/courses">返回课程列表</router-link>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { courseApi } from '@/api/course'
import { enrollmentApi } from '@/api/enrollment'
import { auth } from '@/store/auth'
import { notify } from '@/composables/useToast'
import { formatDateTime } from '@/utils/format'

const route = useRoute()
const course = ref(null)
const loading = ref(false)
const enrolling = ref(false)

async function load() {
  loading.value = true
  try {
    course.value = await courseApi.detail(route.params.courseId)
  } catch {
    course.value = null
  } finally {
    loading.value = false
  }
}

async function enroll() {
  if (!confirm(`确认选择课程「${course.value.courseName}」？`)) return
  enrolling.value = true
  try {
    await enrollmentApi.enroll(course.value.courseId)
    notify.success('选课成功')
  } finally {
    enrolling.value = false
  }
}

onMounted(load)
</script>
