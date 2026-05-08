<template>
  <el-dropdown @command="handleCommand" trigger="click" popper-class="currency-dropdown">
    <span class="el-dropdown-link">
      <span class="currency-text">{{ currentCurrency.symbol }} {{ currentCurrency.code }}</span>
      <el-icon class="el-icon--right"><arrow-down /></el-icon>
    </span>
    <template #dropdown>
      <el-dropdown-menu class="custom-dropdown">
        <el-dropdown-item v-for="currency in currencies" :key="currency.code" :command="currency.code">
          {{ currency.symbol }} - {{ currency.code }} - {{ currency.label }}
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { ArrowDown } from '@element-plus/icons-vue'
import { useCurrencyStore } from '../stores/currency'

const currencyStore = useCurrencyStore()

onMounted(() => {
  currencyStore.fetchRates()
})

const currencies = [
  { code: 'CNY', symbol: 'CN¥', label: '人民币' },
  { code: 'USD', symbol: 'US$', label: '美元' },
  { code: 'EUR', symbol: '€', label: '欧元' },
  { code: 'JPY', symbol: 'JP¥', label: '日元' },
  { code: 'GBP', symbol: '£', label: '英镑' },
  { code: 'HKD', symbol: 'HK$', label: '港币' }
]

const currentCurrency = computed(() => {
  const curr = currencies.find(c => c.code === currencyStore.currentCurrency)
  return curr || currencies[0]
})

const handleCommand = (command) => {
  currencyStore.setCurrency(command)
}
</script>

<style scoped>
.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
  color: #6c6c6c;
  font-size: 12px;
  margin-left: 15px;
}
.el-dropdown-link:hover {
  color: #f22e00;
}
.currency-text {
  margin-right: 2px;
  font-weight: 500;
}
</style>
