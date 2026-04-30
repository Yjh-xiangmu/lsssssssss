import request from './index'

export function getUserById(id) {
  return request.get(`/user/${id}`)
}

export function updateUserInfo(data) {
  return request.put('/user/update', data)
}

export function changePassword(data) {
  return request.post('/user/change-password', data)
}

export function uploadAvatar(userId, file) {
  const formData = new FormData()
  formData.append('userId', userId)
  formData.append('file', file)
  return request.post('/user/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
