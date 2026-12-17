<template>
  <div class="auth-page">
    <div class="auth-card wide">
      <h2>教师注册</h2>
      <p class="subtitle">请填写教师信息以创建账号（带 <span style="color:var(--danger)">*</span> 为必填）</p>

      <form @submit.prevent="onSubmit">
        <div class="form-grid">
          <div class="form-group">
            <label class="field-label">工号<span class="req">*</span></label>
            <input v-model="form.teacherId" placeholder="2-20位字母或数字" />
          </div>
          <div class="form-group">
            <label class="field-label">姓名<span class="req">*</span></label>
            <input v-model="form.name" placeholder="请输入姓名" />
          </div>
          <div class="form-group">
            <label class="field-label">性别<span class="req">*</span></label>
            <select v-model="form.gender">
              <option value="">请选择</option>
              <option value="男">男</option>
              <option value="女">女</option>
              <option value="其他">其他</option>
            </select>
          </div>
          <div class="form-group">
            <label class="field-label">职称</label>
            <input v-model="form.title" placeholder="如 教授 / 副教授（选填）" />
          </div>
          <div class="form-group">
            <label class="field-label">手机号</label>
            <input v-model="form.phone" placeholder="选填" />
          </div>
          <div class="form-group">
            <label class="field-label">邮箱</label>
            <input v-model="form.email" type="email" placeholder="选填" />
          </div>
          <div class="form-group">
            <label class="field-label">所属院系<span class="req">*</span></label>
            <input v-model="form.department" placeholder="请输入所属院系" />
          </div>
          <div class="form-group">
            <label class="field-label">密码<span class="req">*</span></label>
            <input v-model="form.password" type="password" placeholder="6-32位" />
          </div>
        </div>

        <button class="btn btn-primary btn-block" type="submit" :disabled="loading">
          {{ loading ? '提交中...' : '注 册' }}
        </button>
      </form>

      <div style="margin-top:18px;font-size:13px;text-align:center;">
        已有账号？<router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '@/api/auth'
import { notify } from '@/composables/useToast'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  teacherId: '', name: '', gender: '', title: '', phone: '', email: '', department: '', password: ''
})

function validate() {
  if (!/^[0-9A-Za-z]{2,20}$/.test(form.teacherId)) return '工号必须为2-20位字母或数字'
  if (!form.name?.trim()) return '姓名不能为空'
  if (!['男', '女', '其他'].includes(form.gender)) return '请选择性别'
  if (!form.department?.trim()) return '所属院系不能为空'
  if (!form.password || form.password.length < 6 || form.password.length > 32) return '密码长度必须为6-32位'
  return ''
}

async function onSubmit() {
  const msg = validate()
  if (msg) { notify.warning(msg); return }
  loading.value = true
  try {
    const payload = { ...form }
    ;['title', 'phone', 'email'].forEach((k) => { if (!payload[k]?.trim()) delete payload[k] })
    await authApi.registerTeacher(payload)
    notify.success('注册成功，请登录')
    router.push({ name: 'login' })
  } finally {
    loading.value = false
  }
}
</script>
