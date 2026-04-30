import request from './index'

export function getMyExchanges(params) {
  return request.get('/exchange/my', { params })
}

export function getAllExchanges(params) {
  return request.get('/exchange/list', { params })
}

export function shipOrder(id) {
  return request.put(`/exchange/ship/${id}`)
}
