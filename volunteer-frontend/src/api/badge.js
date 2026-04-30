import request from './index'

export function getAllBadges() {
  return request.get('/badge/all')
}

export function getMyBadges() {
  return request.get('/badge/my')
}

export function getMyProgress() {
  return request.get('/badge/my-progress')
}
