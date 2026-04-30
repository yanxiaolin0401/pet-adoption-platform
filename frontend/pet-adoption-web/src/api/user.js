/**
 * 用户API模块
 * 提供用户信息、偏好设置、管理功能等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
import request from './request'

/**
 * 获取个人信息
 */
export function getProfile() {
  return request({
    url: '/user/profile',
    method: 'get'
  })
}

/**
 * 更新个人信息
 */
export function updateProfile(data) {
  return request({
    url: '/user/profile',
    method: 'put',
    data
  })
}

/**
 * 修改密码
 */
export function changePassword(data) {
  return request({
    url: '/user/password',
    method: 'put',
    data
  })
}

/**
 * 获取领养偏好
 */
export function getPreference() {
  return request({
    url: '/user/preference',
    method: 'get'
  })
}

/**
 * 更新领养偏好
 */
export function updatePreference(data) {
  return request({
    url: '/user/preference',
    method: 'put',
    data
  })
}

/**
 * 获取领养偏好（旧接口兼容）
 */
export function getPreferences() {
  return request({
    url: '/user/preference',
    method: 'get'
  })
}

/**
 * 更新领养偏好（旧接口兼容）
 */
export function updatePreferences(data) {
  return request({
    url: '/user/preference',
    method: 'put',
    data
  })
}

/**
 * 获取用户列表（管理员）
 */
export function getUserList(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

/**
 * 更新用户状态（管理员）
 */
export function updateUserStatus(id, status) {
  return request({
    url: `/admin/users/${id}/status`,
    method: 'put',
    data: { status }
  })
}

/**
 * 删除用户（管理员）
 */
export function deleteUser(id) {
  return request({
    url: `/admin/users/${id}`,
    method: 'delete'
  })
}

/**
 * 重置用户密码（管理员）
 */
export function resetPassword(id) {
  return request({
    url: `/admin/users/${id}/password`,
    method: 'put'
  })
}
