import request from './request'

export default {
  // 获取地址列表
  getList() {
    return request.get('/api/address/list')
  },

  // 添加地址
  add(data) {
    return request.post('/api/address/add', data)
  },

  // 更新地址
  update(data) {
    return request.put('/api/address/update', data)
  },

  // 删除地址
  delete(id) {
    return request.delete(`/api/address/delete/${id}`)
  },

  // 设置默认地址
  setDefault(id) {
    return request.put(`/api/address/setDefault/${id}`)
  }
}
