import request from './request'

export function getArticleList() {
  return request.get('/wwl/article/selectAll')
}

export function getArticleById(id) {
  return request.get(`/wwl/article/${id}`)
}

export function createArticle(payload) {
  return request.post('/wwl/article/insert', payload)
}

export function updateArticle(id, payload) {
  return request.put(`/wwl/article/update/${id}`, payload)
}

export function deleteArticle(id) {
  return request.delete(`/wwl/article/delete/${id}`)
}
