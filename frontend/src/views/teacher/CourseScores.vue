<template>
  <div>
    <div class="toolbar">
      <h2 style="margin:0;font-size:18px;">成绩管理 · {{ course?.courseName || courseId }}</h2>
      <div style="margin-left:auto;display:flex;gap:10px;">
        <router-link :to="`/teacher/courses/${courseId}/edit`" class="btn btn-outline btn-sm">编辑课程</router-link>
        <router-link to="/teacher/courses" class="btn btn-outline btn-sm">返回列表</router-link>
        <button class="btn btn-primary btn-sm" @click="openAdd">+ 录入成绩</button>
      </div>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="scores.length === 0" class="empty">
      <div class="icon">📝</div>
      <div>该课程暂无成绩记录</div>
      <button class="btn btn-primary" style="margin-top:14px;" @click="openAdd">录入第一条成绩</button>
    </div>

    <div v-else class="card">
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>学号</th><th>姓名</th><th>分数</th><th>结果</th><th>考试类型</th>
              <th>考试时间</th><th>评语</th><th>更新时间</th><th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="s in scores" :key="s.scoreId">
              <td>{{ s.studentId }}</td>
              <td>{{ s.studentName || '-' }}</td>
              <td><strong>{{ hasGrade(s.score) ? s.score : '—' }}</strong></td>
              <td>
                <span v-if="!hasGrade(s.score)" class="tag">待录入</span>
                <span v-else class="tag" :class="isPassed(s.score) ? 'tag-pass' : 'tag-fail'">
                  {{ isPassed(s.score) ? '通过' : '未通过' }}
                </span>
              </td>
              <td>{{ s.examType }}</td>
              <td>{{ formatDateTime(s.examTime) }}</td>
              <td>{{ s.comment || '-' }}</td>
              <td>{{ formatDateTime(s.updatedAt) }}</td>
              <td style="white-space:nowrap;">
                <button class="btn btn-outline btn-sm" @click="openEdit(s)">{{ hasGrade(s.score) ? '修改' : '录入' }}</button>
                <button class="btn btn-danger btn-sm" @click="remove(s)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 录入 / 修改 弹窗 -->
    <div v-if="modal.show" class="modal-mask" @click.self="closeModal">
      <div class="modal">
        <div class="modal-header">{{ modal.editing ? '修改成绩' : '录入成绩' }}</div>
        <div class="modal-body">
          <div class="form-group" v-if="!modal.editing">
            <label class="field-label">学号<span class="req">*</span></label>
            <input v-model="modal.form.studentId" placeholder="请输入学生学号" />
          </div>
          <div class="form-group">
            <label class="field-label">分数<span class="req">*</span></label>
            <input v-model="modal.form.score" type="number" step="0.01" min="0" max="100" placeholder="0 ~ 100" />
          </div>
          <div class="form-grid">
            <div class="form-group" v-if="!modal.editing">
              <label class="field-label">考试类型<span class="req">*</span></label>
              <select v-model="modal.form.examType">
                <option value="">请选择</option>
                <option value="期末">期末</option>
                <option value="期中">期中</option>
                <option value="补考">补考</option>
                <option value="重修">重修</option>
              </select>
            </div>
            <div class="form-group">
              <label class="field-label">考试时间</label>
              <input v-model="modal.form.examTime" type="datetime-local" />
            </div>
          </div>
          <div class="form-group">
            <label class="field-label">评语</label>
            <textarea v-model="modal.form.comment" rows="2" placeholder="选填，最长255字"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" @click="closeModal">取消</button>
          <button class="btn btn-primary" :disabled="submitting" @click="submitModal">
            {{ submitting ? '提交中...' : '确定' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { courseApi } from '@/api/course'
import { hasGrade, validateGrade } from '@/utils/grade'
import { scoreApi } from '@/api/score'
import { notify } from '@/composables/useToast'
import { formatDateTime, isPassed, toBackendDateTime, toLocalDateTime } from '@/utils/format'

const route = useRoute()
const courseId = route.params.courseId

const course = ref(null)
const scores = ref([])
const loading = ref(false)
const submitting = ref(false)

const modal = reactive({
  show: false,
  editing: false,
  scoreId: null,
  form: { studentId: '', score: '', examType: '', examTime: '', comment: '' }
})

function resetForm() {
  modal.form = { studentId: '', score: '', examType: '', examTime: '', comment: '' }
}

function openAdd() {
  modal.editing = false
  modal.scoreId = null
  resetForm()
  modal.show = true
}

function openEdit(s) {
  modal.editing = true
  modal.scoreId = s.scoreId
  modal.form = {
    studentId: s.studentId,
    score: s.score ?? '',
    examType: s.examType,
    examTime: toLocalDateTime(s.examTime),
    comment: s.comment || ''
  }
  modal.show = true
}

function closeModal() {
  modal.show = false
}

async function load() {
  loading.value = true
  try {
    const [c, list] = await Promise.all([
      courseApi.detail(courseId).catch(() => null),
      scoreApi.courseScores(courseId)
    ])
    course.value = c
    scores.value = list || []
  } finally {
    loading.value = false
  }
}

function validate() {
  const f = modal.form
  if (!modal.editing) {
    if (!f.studentId?.trim()) return '请输入学号'
    if (!['期末', '期中', '补考', '重修'].includes(f.examType)) return '请选择考试类型'
  }
  return validateGrade(f.score)
}

async function submitModal() {
  const msg = validate()
  if (msg) { notify.warning(msg); return }
  submitting.value = true
  try {
    if (modal.editing) {
      const payload = {
        score: Number(modal.form.score),
        examTime: modal.form.examTime ? toBackendDateTime(modal.form.examTime) : null,
        comment: modal.form.comment?.trim() || null
      }
      await scoreApi.update(modal.scoreId, payload)
      notify.success('修改成功')
    } else {
      const payload = {
        studentId: modal.form.studentId.trim(),
        courseId,
        score: Number(modal.form.score),
        examTime: modal.form.examTime ? toBackendDateTime(modal.form.examTime) : null,
        examType: modal.form.examType,
        comment: modal.form.comment?.trim() || null
      }
      await scoreApi.record(payload)
      notify.success('录入成功')
    }
    closeModal()
    load()
  } finally {
    submitting.value = false
  }
}

async function remove(s) {
  if (!confirm(`确认删除该记录？如果这是该学生在本课程的最后一条记录，同时会移除其选课。`)) return
  try {
    await scoreApi.remove(s.scoreId)
    notify.success('删除成功')
    load()
  } catch { /* 拦截器已提示 */ }
}

onMounted(load)
</script>
