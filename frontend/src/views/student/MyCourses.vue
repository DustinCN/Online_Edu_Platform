<template>
  <div>
    <div class="toolbar">
      <h2 style="margin:0;font-size:18px;">我的选课</h2>
      <router-link to="/student/courses" class="btn btn-primary" style="margin-left:auto;">去选课</router-link>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="courses.length === 0" class="empty">
      <div class="icon">📋</div>
      <div>你还没有选课</div>
      <router-link to="/student/courses" class="btn btn-primary" style="margin-top:14px;">去选课中心</router-link>
    </div>

    <div v-else class="card">
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>课程号</th><th>课程名称</th><th>类型</th><th>学分</th><th>学时</th>
              <th>学期</th><th>主讲教师</th><th>状态</th><th>操作</th>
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
              <td>{{ c.teacherName || c.teacherId || '-' }}</td>
              <td>
                <span class="tag" :class="Number(c.status) === 1 ? 'tag-open' : 'tag-closed'">
                  {{ Number(c.status) === 1 ? '开放' : '已下架' }}
                </span>
              </td>
              <td>
                <router-link :to="`/courses/${c.courseId}`" class="btn btn-outline btn-sm">详情</router-link>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { enrollmentApi } from '@/api/enrollment'

const courses = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    courses.value = (await enrollmentApi.mine()) || []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
