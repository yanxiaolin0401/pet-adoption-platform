/**
 * 私信API模块
 * 提供私信发送、聊天列表、聊天记录等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
import request from './request'

/**
 * 获取聊天列表
 */
export function getConversations() {
  return request.get('/messages/conversations')
}

/**
 * 获取与某用户的聊天记录
 */
export function getConversation(userId) {
  return request.get(`/messages/conversation/${userId}`)
}

/**
 * 发送私信
 */
export function sendMessage(data) {
  return request.post('/messages', data)
}

/**
 * 获取未读消息数量
 */
export function getUnreadCount() {
  return request.get('/messages/unread')
}

/**
 * 标记消息已读
 */
export function markAsRead(userId) {
  return request.post(`/messages/read/${userId}`)
}
