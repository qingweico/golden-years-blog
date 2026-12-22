import request from '@/utils/request'

export function login(username, password, code, uuid) {
  return request({
    url: '/login',
    method: 'post',
    headers: { isToken: false },
    data: { username, password, code, uuid }
  })
}

export function getInfo() {
  return request({ url: '/getInfo', method: 'get' })
}

export function logout() {
  return request({ url: '/logout', method: 'post' })
}

export function getCodeImg() {
  return request({ url: '/captchaImage', method: 'get', headers: { isToken: false } })
}
