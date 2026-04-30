import request from './index'

export function getMyCertificates(volunteerId) {
  return request.get('/certificate/my', { params: { volunteerId } })
}

export function generateCertificate(enrollmentId) {
  return request.post(`/certificate/generate/${enrollmentId}`)
}

export function downloadCertificate(certId) {
  return request.get(`/certificate/download/${certId}`, { responseType: 'blob' })
}

export function getCertificateDetail(certId) {
  return request.get(`/certificate/${certId}`)
}
