import request from './request'

export default {
  // 获取控制台数据
  getDashboard() {
    return request.get('/api/admin/dashboard')
  },

  // 获取用户列表
  getUsers(params) {
    return request.get('/api/admin/users', { params })
  },

  // 更新用户状态
  updateUserStatus(id, data) {
    return request.put(`/api/admin/users/${id}/status`, data)
  },

  // 获取商家列表
  getMerchants(params) {
    return request.get('/api/admin/merchants', { params })
  },

  // 审核商家
  auditMerchant(id, data) {
    return request.put(`/api/admin/merchants/${id}/audit`, data)
  },

  // 获取商品列表
  getProducts() {
    return request.get('/api/admin/products')
  },

  // 添加商品
  addProduct(data) {
    return request.post('/api/admin/products', data)
  },

  // 更新商品
  updateProduct(id, data) {
    return request.put(`/api/admin/products/${id}`, data)
  },

  // 删除商品
  deleteProduct(id) {
    return request.delete(`/api/admin/products/${id}`)
  },

  // 获取订单列表
  getOrders() {
    return request.get('/api/admin/orders')
  },

  // 发货
  shipOrder(id) {
    return request.put(`/api/admin/orders/${id}/ship`)
  },

  // 获取分类偏好分析
  getCategoryPreference(params) {
    return request.get('/api/admin/analytics/category-preference', { params })
  },

  // 获取热门商品分析
  getTopProducts(params) {
    return request.get('/api/admin/analytics/top-products', { params })
  },

  // 获取趋势分析
  getTrend(params) {
    return request.get('/api/admin/analytics/trend', { params })
  }
}
