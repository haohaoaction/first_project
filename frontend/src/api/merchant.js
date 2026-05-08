import request from './request'

export default {
  // 获取商家商品列表
  getGoodsList(params) {
    return request.get('/api/merchant/goods/list', { params })
  },

  // 添加商品
  addGoods(data) {
    return request.post('/api/merchant/goods/add', data)
  },

  // 更新商品
  updateGoods(data) {
    return request.put('/api/merchant/goods/update', data)
  },

  // 更新商品状态
  updateGoodsStatus(id) {
    return request.put(`/api/merchant/goods/status/${id}`)
  },

  // 获取商家订单列表
  getOrderList(params) {
    return request.get('/api/merchant/orders/list', { params })
  },

  // 发货
  shipOrder(id) {
    return request.put(`/api/merchant/orders/ship/${id}`)
  },

  // 获取店铺信息
  getShopInfo(params) {
    return request.get('/api/merchant/shop/info', { params })
  },

  // 更新店铺信息
  updateShop(data) {
    return request.put('/api/merchant/shop/update', data)
  },

  // 获取分类偏好分析
  getCategoryPreference(params) {
    return request.get('/api/merchant/analytics/category-preference', { params })
  },

  // 获取热门商品分析
  getTopProducts(params) {
    return request.get('/api/merchant/analytics/top-products', { params })
  }
}
