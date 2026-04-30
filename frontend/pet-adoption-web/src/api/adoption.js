/**
 * 领养申请API模块
 * 提供领养申请提交、查询、审批等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
import request from './request'

/**
 * 提交领养申请
 */
export function applyAdoption(data) {
  return request.post('/adoptions', data)
}

export function getMyAdoptions(params) {
  return request.get('/adoptions', { params })
}

export function getMyAdoptionsList() {
  return request.get('/adoptions/list')
}

export function getAdoptionById(id) {
  return request.get(`/adoptions/${id}`)
}

export function cancelAdoption(id, cancelReason) {
  return request.post(`/adoptions/${id}/cancel`, { cancelReason })
}

export function getAdoptionAgreement(id) {
  return request.get(`/adoptions/${id}/agreement`)
}

export function checkApplication(petId) {
  return request.get('/adoptions/check', { params: { petId } })
}

export function getAdoptionStats() {
  return request.get('/adoptions/stats')
}

export function getAllAdoptions(params) {
  return request.get('/admin/adoptions', { params })
}

export function getAdminAdoptionById(id) {
  return request.get(`/admin/adoptions/${id}`)
}

export function approveAdoption(id, reviewNotes) {
  return request.post(`/admin/adoptions/${id}/approve`, { reviewNotes })
}

export function rejectAdoption(id, reviewNotes) {
  return request.post(`/admin/adoptions/${id}/reject`, { reviewNotes })
}

export function getAdminAdoptionStats() {
  return request.get('/admin/adoptions/stats')
}
