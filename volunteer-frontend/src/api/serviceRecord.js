import request from './index'

export function getVolunteerStats(volunteerId) {
  return request.get(`/service-record/stats/${volunteerId}`)
}

export function getServiceRecordList(params) {
  return request.get('/service-record/list', { params })
}

export function applyMakeup(data) {
  return request.post('/service-record/makeup', data)
}

export function getPendingMakeupList(organizerId) {
  return request.get(`/service-record/organizer/pending/${organizerId}`)
}

export function auditServiceRecord(data) {
  return request.put('/service-record/audit', data)
}
