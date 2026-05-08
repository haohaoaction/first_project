import request from './request'

export default {
  // 发送验证码
  sendCode(phone) {
    return request.post('/api/sms/send', { phone })
  }
}
