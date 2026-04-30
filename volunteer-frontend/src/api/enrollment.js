import request from './index'

export function enrollActivity(data) {
  return request.post('/enrollment/enroll', data)
}

export function cancelEnrollment(data) {
  return request.post('/enrollment/cancel', data)
}

export function checkEnrolled(activityId, volunteerId) {
  return request.get('/enrollment/check', { params: { activityId, volunteerId } })
}

export function getActivityEnrollments(activityId) {
  return request.get(`/enrollment/activity/${activityId}`)
}

export function auditEnrollment(data) {
  return request.put('/enrollment/audit', data)
}

export function checkIn(id) {
  return request.put(`/enrollment/checkIn/${id}`)
}

export function checkOut(id) {
  return request.put(`/enrollment/checkOut/${id}`)
}

export function updateHours(data) {
  return request.put('/enrollment/updateHours', data)
}

export function confirmHours(id) {
  return request.put(`/enrollment/confirmHours/${id}`)
}
