import request from './request'

export default {
  // 获取汇率
  getRates() {
    return request.get('/api/currency/rates')
  }
}
