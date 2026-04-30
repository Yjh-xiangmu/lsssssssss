import request from './index'

export function login(data) {
  return request.post('/user/login', data)
}

export function loginByEmail(data) {
  return request.post('/user/login-email', data)
}

export function register(data) {
  return request.post('/user/register', data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function forgotPassword(data) {
  return request.post('/user/forgot-password', data)
}

export function getCaptchaImage() {
  return request.get('/captcha/image', { responseType: 'blob' })
}

export function sendEmailCode(email) {
  return request.post('/email/send-code', { email })
}
