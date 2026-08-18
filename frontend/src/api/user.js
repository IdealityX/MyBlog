import request from './request'

export function login(username, pwd) {
  return request.post('/wwl/user/login', null, {
    params: { username, pwd }
  })
}

export function register(payload) {
  return request.post('/wwl/user/register', payload)
}

export function logout() {
  return request.get('/wwl/user/logout')
}
