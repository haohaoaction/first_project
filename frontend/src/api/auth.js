import request from './request'

export default {
  // 登录
  login(data) {
    return request.post('/api/auth/login', data)
  },

  // 注册
  register(data) {
    return request.post('/api/auth/register', data)
  },

  // 获取用户信息
  getInfo() {
    return request.get('/api/auth/info')
  },

  // 更新用户信息
  updateInfo(data) {
    return request.put('/api/auth/update', data)
  },

  // 修改密码
  updatePassword(data) {
    return request.put('/api/auth/password', data)
  }
}
