/**
 * 轮播图API模块
 * 提供轮播图列表、管理等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
import request from './request'

/**
 * 获取启用的轮播图列表
 */
export function getActiveCarousels() {
  return request.get('/carousels')
}

export function getAllCarousels() {
  return request.get('/admin/carousels')
}

export function getCarouselById(id) {
  return request.get(`/admin/carousels/${id}`)
}

export function createCarousel(data) {
  return request.post('/admin/carousels', data)
}

export function updateCarousel(id, data) {
  return request.put(`/admin/carousels/${id}`, data)
}

export function deleteCarousel(id) {
  return request.delete(`/admin/carousels/${id}`)
}

export function toggleCarouselStatus(id) {
  return request.post(`/admin/carousels/${id}/toggle`)
}