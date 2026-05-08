import request from './request'

export default {
  // 获取商品列表
  getList(params) {
    return request.get('/api/products', { params })
  },

  // 获取商品详情
  getDetail(id, params) {
    return request.get(`/api/products/${id}`, { params })
  },

  // 获取商品列表（旧接口，兼容）
  getGoodsList(params) {
    return request.get('/api/goods/list', { params })
  }
}
