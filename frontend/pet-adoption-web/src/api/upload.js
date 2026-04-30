import request from './request'

// 上传图片
export function uploadImage(formData) {
  return request.post('/upload/image', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
