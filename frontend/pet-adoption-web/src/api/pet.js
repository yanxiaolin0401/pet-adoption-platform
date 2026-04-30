/**
 * 宠物API模块
 * 提供宠物列表、详情、收藏等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
import request from './request'

/**
 * 获取宠物列表
 */
export function getPetList(params) {
  return request({
    url: '/pets',
    method: 'get',
    params
  })
}

/**
 * 获取宠物详情
 */
export function getPetDetail(id) {
  return request({
    url: `/pets/${id}`,
    method: 'get'
  })
}

/**
 * 增加浏览量
 */
export function incrementViewCount(id) {
  return request({
    url: `/pets/${id}/view`,
    method: 'post'
  })
}

/**
 * 切换收藏状态
 */
export function toggleFavorite(id) {
  return request({
    url: `/pets/${id}/fav`,
    method: 'post'
  })
}

/**
 * 检查收藏状态
 */
export function checkFavorite(id) {
  return request({
    url: `/pets/${id}/fav`,
    method: 'get'
  })
}

/**
 * 获取统计数据
 */
export function getPetStats() {
  return request({
    url: '/pets/stats',
    method: 'get'
  })
}

/**
 * 获取我的收藏列表
 */
export function getFavorites(params) {
  return request({
    url: '/user/favorites',
    method: 'get',
    params
  })
}

/**
 * 创建宠物（管理员）
 */
export function createPet(data) {
  return request({
    url: '/admin/pets',
    method: 'post',
    data
  })
}

/**
 * 更新宠物（管理员）
 */
export function updatePet(id, data) {
  return request({
    url: `/admin/pets/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除宠物（管理员）
 */
export function deletePet(id) {
  return request({
    url: `/admin/pets/${id}`,
    method: 'delete'
  })
}
