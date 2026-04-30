import request from './index'

export function chat(data) {
  return request.post('/ai/chat', data)
}

export function generateReport(data) {
  return request.post('/ai/report', data)
}
