import request from './index'

export function getActivityList(params) {
  return request.get('/activity/list', { params })
}

export function getActivityById(id) {
  return request.get(`/activity/${id}`)
}

export function getMyActivities(params) {
  return request.get('/activity/my', { params })
}

export function getOrganizerActivities(organizerId, params) {
  return request.get(`/activity/organizer/${organizerId}`, { params })
}

export function createActivity(data) {
  return request.post('/activity/create', data)
}

export function updateActivity(data) {
  return request.put('/activity/update', data)
}

export function deleteActivity(id) {
  return request.delete(`/activity/${id}`)
}

export function publishActivity(id) {
  return request.put(`/activity/publish/${id}`)
}

export function cancelActivity(id) {
  return request.put(`/activity/cancel/${id}`)
}

export function getActivityTypeList() {
  return request.get('/activity/type-list')
}

export function getAllActivityTypes() {
  return request.get('/activity-type/all')
}

export function getActiveActivityTypes() {
  return request.get('/activity-type/list')
}
