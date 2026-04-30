/**
 * 投诉API模块
 * 提供投诉提交、查询、回复等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
import request from './request'

/**
 * 提交投诉
 */
export function createComplaint(data) {
  return request.post('/complaints', data)
}

export function getMyComplaints() {
  return request.get('/complaints')
}

export function getComplaintById(id) {
  return request.get(`/complaints/${id}`)
}

export function getAllComplaints(params) {
  return request.get('/admin/complaints', { params })
}

export function replyComplaint(id, replyContent) {
  return request.post(`/admin/complaints/${id}/reply`, { replyContent })
}

export function closeComplaint(id) {
  return request.post(`/admin/complaints/${id}/close`)
}