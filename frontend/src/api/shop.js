import request from './request'

export default {
  // 获取店铺详情
  getDetail(id) {
    return request.get(`/api/shop/${id}`)
  }
}
