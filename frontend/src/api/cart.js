import request from './request'

export default {
  // 获取购物车列表
  getList() {
    return request.get('/api/cart')
  },

  // 添加到购物车
  add(data) {
    return request.post('/api/cart/add', data)
  },

  // 更新数量
  update(id, data) {
    return request.put(`/api/cart/${id}`, data)
  },

  // 删除商品
  remove(id) {
    return request.delete(`/api/cart/${id}`)
  },

  // 批量删除
  batchDelete(cartIds) {
    return request.post('/api/cart/batchDelete', { cartIds })
  }
}
