import request from './index'

export function getOverview() {
  return request.get('/admin/statistics/overview')
}

export function getVolunteerTrend() {
  return request.get('/admin/statistics/volunteer-trend')
}

export function getActivityTypeDistribution() {
  return request.get('/admin/statistics/activity-type-distribution')
}

export function getHoursRanking() {
  return request.get('/admin/statistics/hours-ranking')
}

export function getActivityStatus() {
  return request.get('/admin/statistics/activity-status')
}

export function getPointsTrend() {
  return request.get('/admin/statistics/points-trend')
}

export function getCommunityDistribution() {
  return request.get('/admin/statistics/community-distribution')
}

export function getBadgeStatistics() {
  return request.get('/admin/statistics/badge-statistics')
}
