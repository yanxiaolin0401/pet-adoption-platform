/**
 * 咨询API模块
 * 提供咨询提交、查询、回复等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
import request from './request'

/**
 * 提交咨询
 */
export function createConsultation(data) {
  return request.post('/consultations', data)
}

export function getMyConsultations() {
  return request.get('/consultations')
}

export function getConsultationById(id) {
  return request.get(`/consultations/${id}`)
}

export function getAllConsultations(params) {
  return request.get('/admin/consultations', { params })
}

export function replyConsultation(id, replyContent) {
  return request.post(`/admin/consultations/${id}/reply`, { replyContent })
}

export function closeConsultation(id) {
  return request.post(`/admin/consultations/${id}/close`)
}