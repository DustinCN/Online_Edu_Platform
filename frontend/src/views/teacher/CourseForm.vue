<template>
  <div class="card">
    <div class="card-header">
      <h3>{{ isEdit ? '编辑课程' : '新建课程' }}</h3>
      <router-link to="/teacher/courses" class="btn btn-outline btn-sm">返回列表</router-link>
    </div>

    <form @submit.prevent="onSubmit">
      <div class="form-grid">
        <div class="form-group">
          <label class="field-label">课程号<span class="req">*</span></label>
          <input v-model="form.courseId" :disabled="isEdit" placeholder="2-20位字母、数字或短横线" />
          <div v-if="isEdit" class="form-hint">课程号创建后不可修改</div>
        </div>
        <div class="form-group">
          <label class="field-label">课程名称<span class="req">*</span></label>
          <input v-model="form.courseName" placeholder="请输入课程名称" />
        </div>
        <div class="form-group">
          <label class="field-label">学分<span class="req">*</span></label>
          <input v-model="form.credit" type="number" step="0.5" min="0.5" max="20" placeholder="如 3.0" />
        </div>
        <div class="form-group">
          <label class="field-label">学时<span class="req">*</span></label>
          <input v-model.number="form.hours" type="number" min="1" max="500" placeholder="如 48" />
        </div>
        <div class="form-group">
          <label class="field-label">课程类型<span class="req">*</span></label>
          <select v-model="form.courseType">
            <option value="">请选择</option>
            <option value="必修">必修</option>
            <option value="选修">选修</option>
            <option value="实践">实践</option>
          </select>
        </div>
        <div class="form-group">
          <label class="field-label">开课学期<span class="req">*</span></label>
          <input v-model="form.semester" placeholder="如 2024-2025-1" />
        </div>
      </div>

      <div class="form-group">
        <label class="field-label">课程简介</label>
        <textarea v-model="form.description" placeholder="选填，最长2000字" rows="4"></textarea>
      </div>

      <div style="display:flex;gap:10px;">
        <button class="btn btn-primary" type="submit" :disabled="loading">
          {{ loading ? '提交中...' : (isEdit ? '保存修改' : '创建课程') }}
        </button>
        <router-link to="/teacher/courses" class="btn btn-outline">取消</router-link>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { courseApi } from '@/api/course'
import { notify } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const isEdit = computed(() => !!route.params.courseId)

const form = reactive({
  courseId: '', courseName: '', credit: '', hours: null,
  courseType: '', semester: '', description: ''
})

async function loadDetail() {
  const c = await courseApi.detail(route.params.courseId)
  Object.assign(form, {
    courseId: c.courseId,
    courseName: c.courseName,
    credit: c.credit,
    hours: c.hours,
    courseType: c.courseType,
    semester: c.semester,
    description: c.description || ''
  })
}

function validate() {
  if (!/^[0-9A-Za-z-]{2,20}$/.test(form.courseId)) return '课程号必须为2-20位字母、数字或短横线'
  if (!form.courseName?.trim()) return '课程名称不能为空'
  const credit = Number(form.credit)
  if (isNaN(credit) || credit < 0.5 || credit > 20) return '学分必须在 0.5 ~ 20 之间'
  if (!form.hours || form.hours < 1 || form.hours > 500) return '学时必须在 1 ~ 500 之间'
  if (!['必修', '选修', '实践'].includes(form.courseType)) return '请选择课程类型'
  if (!form.semester?.trim()) return '开课学期不能为空'
  return ''
}

async function onSubmit() {
  const msg = validate()
  if (msg) { notify.warning(msg); return }
  loading.value = true
  try {
    const payload = {
      courseId: form.courseId.trim(),
      courseName: form.courseName.trim(),
      credit: Number(form.credit),
      hours: Number(form.hours),
      courseType: form.courseType,
      semester: form.semester.trim(),
      description: form.description?.trim() || null
    }
    if (isEdit.value) {
      await courseApi.update(route.params.courseId, payload)
      notify.success('修改成功')
    } else {
      await courseApi.create(payload)
      notify.success('创建成功')
    }
    router.push({ name: 'teacher-courses' })
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (isEdit.value) loadDetail()
})
</script>
