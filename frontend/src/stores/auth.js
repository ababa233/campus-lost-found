import { computed, reactive } from 'vue'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem('clf_user') || 'null')
  } catch {
    return null
  }
}

export const authState = reactive({
  token: localStorage.getItem('clf_token') || '',
  user: readUser()
})

export const isLoggedIn = computed(() => !!authState.token)
export const isAdmin = computed(() => authState.user?.role === 'ADMIN')

export function getToken() {
  return authState.token || localStorage.getItem('clf_token') || ''
}

export function setAuth(token, user) {
  authState.token = token
  authState.user = user
  localStorage.setItem('clf_token', token)
  localStorage.setItem('clf_user', JSON.stringify(user))
}

export function clearAuth() {
  authState.token = ''
  authState.user = null
  localStorage.removeItem('clf_token')
  localStorage.removeItem('clf_user')
}
