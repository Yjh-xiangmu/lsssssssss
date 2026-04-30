import request from './index'

export function getGlobalStats() {
  return request.get('/admin/stats')
}

export function getUserList(params) {
  return request.get('/admin/users', { params })
}

export function updateUserStatus(data) {
  return request.put('/admin/user/status', data)
}

export function addUser(data) {
  return request.post('/admin/user/add', data)
}

export function updateUser(data) {
  return request.put('/admin/user/update', data)
}

export function deleteUser(id) {
  return request.delete(`/admin/user/${id}`)
}

export function auditUser(data) {
  return request.put('/admin/user/audit', data)
}

export function addActivityType(data) {
  return request.post('/activity-type/add', data)
}

export function updateActivityType(data) {
  return request.put('/activity-type/update', data)
}

export function deleteActivityType(id) {
  return request.delete(`/activity-type/${id}`)
}

export function exportVolunteers() {
  return request.get('/admin/export/volunteers', { responseType: 'blob' })
}

export function exportActivities() {
  return request.get('/admin/export/activities', { responseType: 'blob' })
}

export function exportServiceRecords() {
  return request.get('/admin/export/service-records', { responseType: 'blob' })
}

export function exportExchangeRecords() {
  return request.get('/admin/export/exchange-records', { responseType: 'blob' })
}
