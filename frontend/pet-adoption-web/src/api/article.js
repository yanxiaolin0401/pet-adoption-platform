/**
 * 资讯文章API模块
 * 提供资讯列表、详情、管理等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
import request from './request'

/**
 * 获取资讯列表
 */
export function getArticleList(params) {
  return request.get('/articles', { params })
}

export function getArticleById(id) {
  return request.get(`/articles/${id}`)
}

export function getHotArticles(limit = 5) {
  return request.get('/articles/hot', { params: { limit } })
}

export function getAllArticles(params) {
  return request.get('/admin/articles', { params })
}

export function getAdminArticleById(id) {
  return request.get(`/admin/articles/${id}`)
}

export function createArticle(data) {
  return request.post('/admin/articles', data)
}

export function updateArticle(id, data) {
  return request.put(`/admin/articles/${id}`, data)
}

export function publishArticle(id) {
  return request.post(`/admin/articles/${id}/publish`)
}

export function unpublishArticle(id) {
  return request.post(`/admin/articles/${id}/unpublish`)
}

export function deleteArticle(id) {
  return request.delete(`/admin/articles/${id}`)
}