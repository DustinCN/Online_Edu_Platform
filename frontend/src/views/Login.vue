<template>
  <div class="auth-page">
    <div class="auth-card">
      <div style="display:flex;align-items:center;gap:10px;margin-bottom:16px;">
        <span class="logo" style="width:36px;height:36px;background:var(--primary);border-radius:10px;display:inline-flex;align-items:center;justify-content:center;color:#fff;font-size:18px;font-weight:700;">学</span>
        <div>
          <div style="font-size:18px;font-weight:700;">在线教育平台</div>
          <div style="font-size:12px;color:var(--text-muted)">Online Education Platform</div>
        </div>
      </div>
      <h2>账号登录</h2>
      <p class="subtitle">请使用学号 / 工号与密码登录</p>

      <form @submit.prevent="onSubmit">
        <div class="form-group">
          <label class="field-label">账号<span class="req">*</span></label>
          <input v-model="form.account" placeholder="请输入学号或工号" autocomplete="username" />
        </div>
        <div class="form-group">
          <label class="field-label">密码<span class="req">*</span></label>
          <input v-model="form.password" type="password" placeholder="请输入密码" autocomplete="current-password" />
        </div>
        <button class="btn btn-primary btn-block" type="submit" :disabled="loading">
          {{ loading ? '登录中...' : '登 录' }}
        </button>
      </form>

      <div style="margin-top:20px;display:flex;justify-content:space-between;font-size:13px;">
        <router-link to="/register/student">学生注册</router-link>
        <router-link to="/register/teacher">教师注册</router-link>
      </div>
      <div style="margin-top:14px;font-size:12px;color:var(--text-muted);text-align:center;">
        未登录可浏览<a href="/courses">公开课程</a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { authApi } from '@/api/auth'
import { auth } from '@/store/auth'
import { notify } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const form = reactive({ account: '', password: '' })

async function onSubmit() {
  if (!form.account.trim() || !form.password) {
    notify.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const data = await authApi.login({ account: form.account.trim(), password: form.password })
    auth.setSession(data)
    notify.success(`欢迎回来，${data.name}`)
    const redirect = route.query.redirect
    if (redirect && typeof redirect === 'string') {
      router.push(redirect)
    } else {
      router.push(data.role === 'TEACHER' ? { name: 'teacher-courses' } : { name: 'student-courses' })
    }
  } finally {
    loading.value = false
  }
}
</script>
