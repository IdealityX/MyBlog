const USER_KEY = 'myblog_user'

export function getUser() {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export function setUser(user) {
  localStorage.setItem(USER_KEY, JSON.stringify(user || null))
}

export function clearUser() {
  localStorage.removeItem(USER_KEY)
}

export function isLoggedIn() {
  return Boolean(getUser())
}

export function isAdmin() {
  return getUser()?.role === 1
}
