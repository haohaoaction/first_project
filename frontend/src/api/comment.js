import request from './request'

export default {
  // 获取商品评论
  getByProduct(productId) {
    return request.get(`/api/comments/product/${productId}`)
  },

  // 添加评论
  add(data) {
    return request.post('/api/comments', data)
  }
}
