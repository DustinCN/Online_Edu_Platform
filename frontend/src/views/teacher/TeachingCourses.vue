<template>
  <div>
    <div class="toolbar">
      <h2 style="margin:0;font-size:18px;">我的课程</h2>
      <router-link to="/teacher/courses/new" class="btn btn-primary" style="margin-left:auto;">+ 新建课程</router-link>
    </div>

    <div class="stat-grid" v-if="!loading && courses.length > 0">
      <div class="stat-card"><div class="label">课程总数</div><div class="value">{{ courses.length }}</div></div>
      <div class="stat-card" style="border-left-color:var(--success);">
        <div class="label">开放中</div><div class="value" style="color:var(--success);">{{ openCount }}</div>
      </div>
      <div class="stat-card" style="border-left-color:var(--danger);">
        <div class="label">已下架</div><div class="value" style="color:var(--danger);">{{ courses.length - openCount }}</div>
      </div>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="courses.length === 0" class="empty">
      <div class="icon">📘</div>
      <div>你还没有创建课程</div>
      <router-link to="/teacher/courses/new" class="btn btn-primary" style="margin-top:14px;">新建第一门课程</router-link>
    </div>

    <div v-else class="card">
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>课程号</th><th>课程名称</th><th>类型</th><th>学分</th><th>学时</th>
              <th>学期</th><th>状态</th><th>创建时间</th><th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="c in courses" :key="c.courseId">
              <td>{{ c.courseId }}</td>
              <td>{{ c.courseName }}</td>
              <td><span class="tag tag-type">{{ c.courseType }}</span></td>
              <td>{{ c.credit }}</td>
              <td>{{ c.hours }}</td>
              <td>{{ c.semester }}</td>
              <td>
                <span class="tag" :class="Number(c.status) === 1 ? 'tag-open' : 'tag-closed'">
                  {{ Number(c.status) === 1 ? '开放' : '下架' }}
                </span>
              </td>
              <td>{{ formatDateTime(c.createdAt) }}</td>
              <td style="white-space:nowrap;">
                <router-link :to="`/teacher/courses/${c.courseId}/scores`" class="btn btn-outline btn-sm">成绩</router-link>
                <router-link :to="`/teacher/courses/${c.courseId}/edit`" class="btn btn-outline btn-sm">编辑</router-link>
                <button class="btn btn-sm" :class="Number(c.status) === 1 ? 'btn-warning' : 'btn-success'" @click="toggleStatus(c)">
                  {{ Number(c.status) === 1 ? '下架' : '上架' }}
                </button>
                <button class="btn btn-danger btn-sm" @click="remove(c)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { courseApi } from '@/api/course'
import { notify } from '@/composables/useToast'
import { formatDateTime } from '@/utils/format'

const courses = ref([])
const loading = ref(false)

const openCount = computed(() => courses.value.filter((c) => Number(c.status) === 1).length)

async function load() {
  loading.value = true
  try {
    courses.value = (await courseApi.myTeaching()) || []
  } finally {
    loading.value = false
  }
}

async function toggleStatus(c) {
  const next = Number(c.status) === 1 ? 0 : 1
  const action = next === 1 ? '上架' : '下架'
  if (!confirm(`确认${action}课程「${c.courseName}」？`)) return
  try {
    await courseApi.changeStatus(c.courseId, next)
    notify.success(`已${action}`)
    c.status = next
  } catch { /* 错误已由拦截器提示 */ }
}

async function remove(c) {
  if (!confirm(`确认删除课程「${c.courseName}」？已有成绩记录的课程无法删除，请改为下架。`)) return
  try {
    await courseApi.remove(c.courseId)
    notify.success('删除成功')
    load()
  } catch { /* 错误已由拦截器提示 */ }
}

onMounted(load)
</script>
