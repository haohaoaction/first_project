import request from './request'

export default {
  // 立即购买（单个商品）
  create(data) {
    return request.post('/api/orders/create', data)
  },

  // 购物车结算
  createFromCart(data) {
    return request.post('/api/orders', data)
  },

  // 获取订单列表
  getList(params) {
    return request.get('/api/orders', { params })
  },

  // 获取订单数量统计
  getCounts(params) {
    return request.get('/api/orders/counts', { params })
  },

  // 更新订单状态
  updateStatus(id, data) {
    return request.put(`/api/orders/${id}/status`, data)
  }
}
