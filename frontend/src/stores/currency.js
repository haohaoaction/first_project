import { defineStore } from 'pinia'
import { currencyApi } from '../api'
import { getCurrencySymbol, formatPrice } from '../utils/format'

export const useCurrencyStore = defineStore('currency', {
  state: () => ({
    currentCurrency: localStorage.getItem('currency') || 'CNY',
    exchangeRates: {
      CNY: 1,
      USD: 0.14,
      EUR: 0.13,
      JPY: 21.05,
      GBP: 0.11,
      HKD: 1.09
    }
  }),
  actions: {
    setCurrency(currencyCode) {
      this.currentCurrency = currencyCode
      localStorage.setItem('currency', currencyCode)
    },
    async fetchRates() {
      try {
        const res = await currencyApi.getRates()
        if (res.data.code === 200) {
          this.exchangeRates = res.data.data
        }
      } catch (err) {
        console.error('Failed to fetch currency rates', err)
      }
    }
  },
  getters: {
    symbol: (state) => getCurrencySymbol(state.currentCurrency),
    rate: (state) => state.exchangeRates[state.currentCurrency] || 1,
    formatPrice: (state) => {
      return (priceInCNY) => {
        if (!priceInCNY) return '0.00'
        const rate = state.exchangeRates[state.currentCurrency] || 1
        return formatPrice(priceInCNY, rate, state.currentCurrency)
      }
    }
  }
})
