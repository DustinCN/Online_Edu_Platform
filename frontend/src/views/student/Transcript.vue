<template>
  <div>
    <div class="toolbar">
      <h2 style="margin:0;font-size:18px;">我的成绩单</h2>
    </div>

    <div class="stat-grid" v-if="!loading && scores.length > 0">
      <div class="stat-card"><div class="label">待录入</div><div class="value">{{ summary.pending }}</div></div>
      <div class="stat-card" style="border-left-color:var(--success);">
        <div class="label">已通过</div><div class="value" style="color:var(--success);">{{ summary.passed }}</div>
      </div>
      <div class="stat-card" style="border-left-color:var(--warning);">
        <div class="label">未通过</div><div class="value" style="color:var(--warning);">{{ summary.failed }}</div>
      </div>
      <div class="stat-card" style="border-left-color:var(--info);">
        <div class="label">平均分</div><div class="value" style="color:var(--info);">{{ summary.average }}</div>
      </div>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="scores.length === 0" class="empty">
      <div class="icon">🏆</div>
      <div>暂无成绩记录</div>
    </div>

    <div v-else class="card">
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>课程号</th><th>课程名称</th><th>考试类型</th><th>分数</th>
              <th>结果</th><th>考试时间</th><th>评语</th><th>更新时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="s in scores" :key="s.scoreId">
              <td>{{ s.courseId }}</td>
              <td>{{ s.courseName || '-' }}</td>
              <td>{{ s.examType }}</td>
              <td><strong>{{ hasGrade(s.score) ? s.score : '—' }}</strong></td>
              <td>
                <span v-if="!hasGrade(s.score)" class="tag">待录入</span>
                <span v-else class="tag" :class="isPassed(s.score) ? 'tag-pass' : 'tag-fail'">
                  {{ isPassed(s.score) ? '通过' : '未通过' }}
                </span>
              </td>
              <td>{{ formatDateTime(s.examTime) }}</td>
              <td>{{ s.comment || '-' }}</td>
              <td>{{ hasGrade(s.score) ? formatDateTime(s.updatedAt) : '—' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { hasGrade, summarizeGrades } from '@/utils/grade'
import { scoreApi } from '@/api/score'
import { formatDateTime, isPassed } from '@/utils/format'

const scores = ref([])
const loading = ref(false)

const summary = computed(() => summarizeGrades(scores.value))

async function load() {
  loading.value = true
  try {
    scores.value = (await scoreApi.mine()) || []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
