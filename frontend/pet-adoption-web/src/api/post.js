/**
 * 论坛帖子API模块
 * 提供帖子列表、详情、评论、点赞等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
import request from './request'

/**
 * 获取帖子列表
 */
export function getPostList(params) {
  return request.get('/posts', { params })
}

/**
 * 获取热门帖子
 */
export function getHotPosts(limit = 5) {
  return request.get('/posts/hot', { params: { limit } })
}

/**
 * 获取帖子详情
 */
export function getPostById(id) {
  return request.get(`/posts/${id}`)
}

/**
 * 创建帖子
 */
export function createPost(data) {
  return request.post('/posts', data)
}

/**
 * 更新帖子
 */
export function updatePost(id, data) {
  return request.put(`/posts/${id}`, data)
}

/**
 * 删除帖子
 */
export function deletePost(id) {
  return request.delete(`/posts/${id}`)
}

/**
 * 获取我的帖子
 */
export function getMyPosts(params) {
  return request.get('/user/posts', { params })
}

/**
 * 点赞帖子
 */
export function togglePostLike(id) {
  return request.post(`/posts/${id}/like`)
}

/**
 * 获取帖子评论
 */
export function getPostComments(postId) {
  return request.get(`/posts/${postId}/comments`)
}

/**
 * 发表评论
 */
export function createComment(postId, data) {
  return request.post(`/posts/${postId}/comments`, data)
}

/**
 * 点赞评论
 */
export function toggleCommentLike(id) {
  return request.post(`/comments/${id}/like`)
}

/**
 * 删除评论
 */
export function deleteComment(id) {
  return request.delete(`/comments/${id}`)
}

/**
 * 管理员删除帖子
 */
export function adminDeletePost(id) {
  return request.delete(`/admin/posts/${id}`)
}

/**
 * 管理员下架帖子
 */
export function adminTakeDownPost(id) {
  return request.put(`/admin/posts/${id}/takedown`)
}
