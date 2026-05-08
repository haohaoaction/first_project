<template>
  <div class="search-list-container">
    <div class="header">
      <div class="header-content">
        <h1 class="logo" @click="$router.push('/')">
          <el-icon class="logo-icon"><Shop /></el-icon>
          Global Shop
        </h1>
        <div class="search-box">
          <input v-model="searchKeyword" :placeholder="t('common.searchPlaceholder')" @keyup.enter="handleSearch" />
          <button @click="handleSearch">{{ t('common.search') }}</button>
        </div>
        <div class="user-actions">
          <span v-if="user.username" class="user-link">Hi, {{ user.username }}</span>
          <span v-else class="user-link" @click="$router.push('/login')">{{ t('common.login') }}</span>
          <span class="cart-btn" @click="$router.push('/cart')">
            <el-icon><ShoppingCart /></el-icon> {{ t('common.cart') }}
          </span>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <div class="main-content">
      <!-- Breadcrumb -->
      <div class="breadcrumb">
        <el-breadcrumb separator=">">
          <el-breadcrumb-item :to="{ path: '/' }">{{ t('common.home') }}</el-breadcrumb-item>
          <el-breadcrumb-item>{{ t('common.searchResult') }}: "{{ currentKeyword }}"</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <!-- Filter Bar -->
      <div class="filter-bar">
        <div class="sort-options">
          <span :class="{ active: sortType === 'default' }" @click="changeSort('default')">{{ t('goods.sortDefault') || '综合' }}</span>
          <span :class="{ active: sortType === 'sales_desc' }" @click="changeSort('sales_desc')">{{ t('goods.sortSales') || '销量' }}</span>
          <span :class="{ active: sortType === 'price_asc' }" @click="changeSort('price_asc')">{{ t('goods.sortPriceAsc') || '价格↑' }}</span>
          <span :class="{ active: sortType === 'price_desc' }" @click="changeSort('price_desc')">{{ t('goods.sortPriceDesc') || '价格↓' }}</span>
        </div>
        <div class="price-range">
          <input v-model="minPrice" :placeholder="t('goods.minPrice') || '最低价'" type="number" />
          <span>-</span>
          <input v-model="maxPrice" :placeholder="t('goods.maxPrice') || '最高价'" type="number" />
          <button @click="applyPriceFilter">{{ t('common.confirm') || '确定' }}</button>
        </div>
      </div>

      <!-- Goods List -->
      <div class="goods-list" v-loading="loading">
        <div v-if="products.length === 0" class="empty-state">
          <el-empty :description="t('common.noProducts') || '暂无相关商品'" />
        </div>
        <div v-else class="goods-grid">
          <div v-for="item in products" :key="item.id" class="goods-item" @click="goToDetail(item.id)">
            <div class="img-box">
              <img :src="item.imageUrl" :alt="item.name" />
            </div>
            <div class="info-box">
              <div class="price">
                <span class="symbol">{{ currencyStore.symbol }}</span>
                <span class="value">{{ (item.price * currencyStore.rate).toFixed(2) }}</span>
              </div>
              <div class="title" :title="item.name">{{ item.name }}</div>
              <div class="sales">{{ t('goods.sales') || '销量' }} {{ item.salesCount || 0 }}</div>
              <div class="shop-name">{{ item.shopName || 'Global Shop' }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- Pagination -->
      <div class="pagination-box" v-if="total > 0">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productApi } from '../api'
import { Shop, ShoppingCart } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { useCurrencyStore } from '../stores/currency'

const { t, locale } = useI18n()
const route = useRoute()
const router = useRouter()
const currencyStore = useCurrencyStore()
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))

const searchKeyword = ref(route.query.q || '')
const currentKeyword = ref(route.query.q || '')
const products = ref([])
const loading = ref(false)

// Filters
const sortType = ref('default')
const minPrice = ref('')
const maxPrice = ref('')

// Pagination
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const fetchProducts = async () => {
  if (!currentKeyword.value) return
  loading.value = true
  try {
    const params = {
      keyword: currentKeyword.value,
      sort: sortType.value,
      page: currentPage.value,
      size: pageSize.value,
      minPrice: minPrice.value || null,
      maxPrice: maxPrice.value || null,
      lang: locale.value
    }
    const response = await productApi.getList(params)
    if (response.data.code === 200) {
      products.value = response.data.data.list
      total.value = response.data.data.total
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const changeSort = (type) => {
  sortType.value = type
  currentPage.value = 1
  fetchProducts()
}

const applyPriceFilter = () => {
  currentPage.value = 1
  fetchProducts()
}

const handlePageChange = (val) => {
  currentPage.value = val
  fetchProducts()
}

const handleSearch = () => {
  if (!searchKeyword.value.trim()) return
  router.push({ path: '/search', query: { q: searchKeyword.value.trim() } })
}

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

watch(() => route.query.q, (newQ) => {
  currentKeyword.value = newQ
  searchKeyword.value = newQ
  currentPage.value = 1
  fetchProducts()
})

onMounted(() => {
  fetchProducts()
})

// Watch locale change
watch(locale, () => {
  fetchProducts()
})
</script>

<style scoped>
.search-list-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background: white;
  padding: 20px 0;
  border-bottom: 2px solid #ff5000;
}

.header-content {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  color: #ff5000;
  display: flex;
  align-items: center;
  cursor: pointer;
}

.logo-icon {
  margin-right: 10px;
}

.search-box {
  flex: 1;
  max-width: 600px;
  display: flex;
  margin: 0 40px;
}

.search-box input {
  flex: 1;
  border: 2px solid #ff5000;
  border-right: none;
  padding: 10px;
  outline: none;
}

.search-box button {
  background: #ff5000;
  color: white;
  border: none;
  padding: 0 30px;
  cursor: pointer;
  font-size: 16px;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-link {
  cursor: pointer;
  color: #666;
}

.cart-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  color: #ff5000;
}

.main-content {
  width: 1200px;
  margin: 20px auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.filter-bar {
  background: white;
  padding: 10px 20px;
  border: 1px solid #e8e8e8;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.sort-options span {
  display: inline-block;
  padding: 5px 15px;
  border: 1px solid #e8e8e8;
  margin-right: -1px;
  cursor: pointer;
}

.sort-options span.active {
  background: #ff5000;
  color: white;
  border-color: #ff5000;
}

.price-range {
  margin-left: 20px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.price-range input {
  width: 80px;
  padding: 5px;
  border: 1px solid #ddd;
}

.price-range button {
  padding: 5px 15px;
  background: #f5f5f5;
  border: 1px solid #ddd;
  cursor: pointer;
}

.goods-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
}

.goods-item {
  background: white;
  transition: all 0.3s;
  cursor: pointer;
}

.goods-item:hover {
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
  transform: translateY(-2px);
}

.img-box img {
  width: 100%;
  height: 220px;
  object-fit: cover;
}

.info-box {
  padding: 10px;
}

.price {
  color: #ff5000;
  font-size: 20px;
  font-weight: bold;
}

.symbol {
  font-size: 14px;
}

.title {
  font-size: 14px;
  color: #333;
  margin: 8px 0;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.sales {
  font-size: 12px;
  color: #999;
}

.shop-name {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
  text-decoration: underline;
}

.pagination-box {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}
</style>
