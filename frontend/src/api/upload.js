import request from './request'

export default {
  // 上传头像
  uploadAvatar(formData) {
    return request.post('/api/upload/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
