// 货币符号映射
const currencySymbols = {
  CNY: 'CN¥',
  USD: 'US$',
  EUR: '€',
  JPY: 'JP¥',
  GBP: '£',
  HKD: 'HK$'
}

/**
 * 获取货币符号
 * @param {string} code - 货币代码
 * @returns {string} 货币符号
 */
export function getCurrencySymbol(code) {
  return currencySymbols[code] || '¥'
}

/**
 * 格式化价格
 * @param {number} price - 价格（人民币）
 * @param {number} rate - 汇率
 * @param {string} currency - 货币代码
 * @returns {string} 格式化后的价格字符串
 */
export function formatPrice(price, rate = 1, currency = 'CNY') {
  if (!price && price !== 0) return '0.00'
  const symbol = getCurrencySymbol(currency)
  const converted = (parseFloat(price) * rate).toFixed(2)
  return `${symbol}${converted}`
}

/**
 * 格式化订单价格
 * @param {number} price - 价格
 * @param {object} order - 订单对象（包含 currency 和 exchangeRate）
 * @returns {string} 格式化后的价格字符串
 */
export function formatOrderPrice(price, order) {
  const currency = order?.currency || 'CNY'
  const rate = order?.exchangeRate || 1
  return formatPrice(price, rate, currency)
}

/**
 * 格式化数字（添加千分位分隔符）
 * @param {number} num - 数字
 * @returns {string} 格式化后的数字字符串
 */
export function formatNumber(num) {
  if (!num && num !== 0) return '0'
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}
