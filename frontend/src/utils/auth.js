// Token 与用户信息管理
const TOKEN_KEY = 'scms_token'
const USER_KEY = 'scms_user'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function getUser() {
  const u = localStorage.getItem(USER_KEY)
  return u ? JSON.parse(u) : null
}

export function setUser(user) {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function getRole() {
  const u = getUser()
  return u ? u.role : null
}

export function getBizId() {
  const u = getUser()
  return u ? u.bizId : null
}
