/**
 * 消息通知API模块
 * 提供通知列表、未读数、标记已读等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
import request from './request'

/**
 * 获取通知列表
 */
export function getNotifications(params) {
  return request.get('/notifications', { params })
}

export function getUnreadCount() {
  return request.get('/notifications/unread-count')
}

export function markAsRead(id) {
  return request.put(`/notifications/${id}/read`)
}

export function markAllAsRead() {
  return request.put('/notifications/read-all')
}