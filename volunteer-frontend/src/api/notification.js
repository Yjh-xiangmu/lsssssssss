import request from './index'

export function getUnreadCount() {
  return request.get('/notification/unread-count')
}

export function getNotificationList(params) {
  return request.get('/notification/list', { params })
}

export function markAsRead(id) {
  return request.put(`/notification/read/${id}`)
}

export function markAllAsRead() {
  return request.put('/notification/read-all')
}
