import request from './request'

export default {
  // 获取分类列表
  getList(params) {
    return request.get('/api/categories', { params })
  }
}
