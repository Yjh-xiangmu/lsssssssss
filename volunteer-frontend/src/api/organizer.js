import request from './index'

export function getOrganizerDashboard(organizerId) {
  return request.get(`/organizer/dashboard/${organizerId}`)
}
