import { reactive } from 'vue'

const TOKEN_KEY = 'edu_token'
const USER_KEY = 'edu_user'

function loadUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

const state = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: loadUser()
})

export const auth = {
  state,
  get token() {
    return state.token
  },
  get user() {
    return state.user
  },
  get role() {
    return state.user?.role || ''
  },
  get userId() {
    return state.user?.userId || ''
  },
  get name() {
    return state.user?.name || ''
  },
  get isLoggedIn() {
    return !!state.token && !!state.user
  },
  // 注意：auth 是普通对象，若用 computed 返回 ref，模板里 auth.isTeacher 会恒为真，
  // 导致学生端显示“教师”标签与教师菜单，因此这里用普通 getter。
  get isStudent() {
    return state.user?.role === 'STUDENT'
  },
  get isTeacher() {
    return state.user?.role === 'TEACHER'
  },
  setSession(loginResponse) {
    state.token = loginResponse.token
    state.user = {
      userId: loginResponse.userId,
      name: loginResponse.name,
      role: loginResponse.role
    }
    localStorage.setItem(TOKEN_KEY, loginResponse.token)
    localStorage.setItem(USER_KEY, JSON.stringify(state.user))
  },
  logout() {
    state.token = ''
    state.user = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }
}
