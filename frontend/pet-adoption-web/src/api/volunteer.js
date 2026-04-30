import request from './request'

// 报名志愿活动
export function registerVolunteer(data) {
  return request.post('/volunteer/register', data)
}

// 取消报名
export function cancelRegistration(articleId) {
  return request.post(`/volunteer/cancel/${articleId}`)
}

// 检查是否已报名
export function checkRegistration(articleId) {
  return request.get(`/volunteer/check/${articleId}`)
}

// 获取我的报名记录
export function getMyRegistrations() {
  return request.get('/volunteer/my')
}

// 管理员：获取活动报名列表
export function getRegistrations(articleId) {
  return request.get(`/admin/volunteer/${articleId}`)
}
