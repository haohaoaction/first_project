import request from './request'

export default {
  // 获取热门推荐
  getHot(params) {
    return request.get('/api/recommend/hot', { params })
  },

  // 获取相关推荐（ItemCF）
  getItemCf(id, params) {
    return request.get(`/api/recommend/item-cf/${id}`, { params })
  }
}
