/**
 * 认证工具模块
 * 管理Token和用户信息的存取
 *
 * @author sunhui
 * @since 1.0.0
 */

/**
 * 认证工具对象
 */
export const auth = {
  // 获取Token
  getToken() {
    return localStorage.getItem('token')
  },

  // 设置Token
  setToken(token) {
    localStorage.setItem('token', token)
  },

  // 获取用户信息
  getUser() {
    const user = localStorage.getItem('user')
    return user ? JSON.parse(user) : null
  },

  // 设置用户信息
  setUser(user) {
    localStorage.setItem('user', JSON.stringify(user))
  },

  // 检查是否为管理员
  isAdmin() {
    const user = this.getUser()
    return user?.role === 'ADMIN'
  },

  // 检查是否已登录
  isLogin() {
    return !!this.getToken()
  },

  // 退出登录
  logout() {
    localStorage.clear()
  }
}
