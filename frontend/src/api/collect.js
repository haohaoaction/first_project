import request from './request'

export default {
  // 获取收藏列表
  getList() {
    return request.get('/api/collect/list')
  },

  // 检查是否已收藏
  check(id) {
    return request.get(`/api/collect/check/${id}`)
  },

  // 添加收藏
  add(data) {
    return request.post('/api/collect/add', data)
  },

  // 删除收藏
  delete(id) {
    return request.delete(`/api/collect/delete/${id}`)
  }
}
