/**
 * 图片URL处理工具
 * 确保图片URL正确指向后端
 */

/**
 * 获取完整的图片URL
 * @param {string} url - 图片相对路径或完整URL
 * @returns {string} 完整的图片URL
 */
export function getImageUrl(url) {
  if (!url) return ''

  // 如果已经是完整URL（http/https开头），直接返回
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }

  // 如果已经包含/api前缀，直接返回
  if (url.startsWith('/api/')) {
    return url
  }

  // 如果是/images开头，添加/api前缀
  if (url.startsWith('/images/')) {
    return '/api' + url
  }

  // 其他情况，假设是相对路径，添加/api前缀
  if (url.startsWith('/')) {
    return '/api' + url
  }

  return url
}

export default {
  getImageUrl
}
