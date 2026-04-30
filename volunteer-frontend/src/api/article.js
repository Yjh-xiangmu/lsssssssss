import request from './index'

export function getArticleList(params) {
  return request.get('/article/list', { params })
}

export function getArticleById(id) {
  return request.get(`/article/${id}`)
}

export function addArticle(data) {
  return request.post('/article/add', data)
}

export function updateArticle(data) {
  return request.put('/article/update', data)
}

export function deleteArticle(id) {
  return request.delete(`/article/${id}`)
}
