<template>
  <div class="category-goods-list">
    <div class="header">
      <div class="header-content">
        <h1 class="logo" @click="$router.push('/')">
          <el-icon class="logo-icon"><Shop /></el-icon>
          Global Shop
        </h1>
        <div class="search-box">
          <input v-model="searchKeyword" placeholder="搜索你喜欢的商品..." @keyup.enter="handleSearch" />
          <button @click="handleSearch">搜索</button>
        </div>
        <div class="user-info">
          <span v-if="user.username">Hi, {{ user.username }}</span>
          <span v-else @click="$router.push('/login')">登录</span>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <div class="main-content">
      <!-- Breadcrumb -->
      <div class="breadcrumb">
        <el-breadcrumb separator=">">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>{{ categoryName }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <!-- Filter Bar -->
      <div class="filter-bar">
        <div class="sort-options">
          <span :class="{ active: sortType === 'default' }" @click="changeSort('default')">综合</span>
          <span :class="{ active: sortType === 'sales_desc' }" @click="changeSort('sales_desc')">销量</span>
          <span :class="{ active: sortType === 'price_asc' }" @click="changeSort('price_asc')">价格↑</span>
          <span :class="{ active: sortType === 'price_desc' }" @click="changeSort('price_desc')">价格↓</span>
        </div>
        <div class="price-range">
          <input v-model="minPrice" placeholder="最低价" type="number" />
          <span>-</span>
          <input v-model="maxPrice" placeholder="最高价" type="number" />
          <button @click="applyPriceFilter">确定</button>
        </div>
      </div>

      <!-- Goods List -->
      <div class="goods-list" v-loading="loading">
        <div v-if="products.length === 0" class="empty-state">
          <el-empty description="暂无该分类商品" />
        </div>
        <div v-else class="goods-grid">
          <div v-for="item in products" :key="item.id" class="goods-item" @click="goToDetail(item.id)">
            <div class="img-box">
              <img :src="item.imageUrl" :alt="item.name" />
            </div>
            <div class="info-box">
              <div class="price">
                <span class="symbol">¥</span>
                <span class="value">{{ item.price }}</span>
              </div>
              <div class="title" :title="item.name">{{ item.name }}</div>
              <div class="sales">销量 {{ item.salesCount || 0 }}</div>
              <div class="shop-name">Global Shop 自营店</div>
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
import { Shop } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'

const { t, locale } = useI18n()
const route = useRoute()
const router = useRouter()
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))

const categoryId = ref(route.params.categoryId)
const categoryName = ref('')
const searchKeyword = ref('')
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

const getCategoryName = (id) => {
  const map = {
    1: 'categories.electronics',
    2: 'categories.fashion',
    3: 'categories.homeLiving',
    4: 'categories.beauty',
    5: 'categories.food'
  }
  const key = map[id]
  return key ? t(key) : 'Category'
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const params = {
      categoryId: categoryId.value,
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

watch(() => route.params.categoryId, (newId) => {
  categoryId.value = newId
  categoryName.value = getCategoryName(newId)
  // Reset filters
  sortType.value = 'default'
  minPrice.value = ''
  maxPrice.value = ''
  currentPage.value = 1
  fetchProducts()
})

onMounted(() => {
  categoryName.value = getCategoryName(categoryId.value)
  fetchProducts()
})

// Watch locale change
watch(locale, () => {
  categoryName.value = getCategoryName(categoryId.value)
  fetchProducts()
})
</script>

<style scoped>
.category-goods-list {
  min-height: 100vh;
  background-color: #f5f5f5;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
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

.main-content {
  width: 1200px;
  margin: 20px auto;
}

.breadcrumb {
  margin-bottom: 20px;
  font-size: 14px;
}

.filter-bar {
  background: white;
  padding: 10px 20px;
  border: 1px solid #e8e8e8;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  font-size: 12px;
}

.sort-options span {
  display: inline-block;
  padding: 5px 15px;
  border: 1px solid #e8e8e8;
  margin-right: -1px;
  cursor: pointer;
  background: white;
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
}

.price-range input {
  width: 60px;
  padding: 5px;
  border: 1px solid #ddd;
  margin: 0 5px;
}

.price-range button {
  margin-left: 10px;
  padding: 4px 10px;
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
  border: 1px solid #f0f0f0;
  padding: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.goods-item:hover {
  border-color: #ff5000;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.img-box {
  width: 100%;
  height: 220px;
  overflow: hidden;
  margin-bottom: 10px;
}

.img-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.price {
  color: #ff5000;
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 5px;
}

.symbol {
  font-size: 12px;
  margin-right: 2px;
}

.title {
  font-size: 12px;
  color: #333;
  line-height: 20px;
  height: 40px;
  overflow: hidden;
  margin-bottom: 5px;
}

.sales {
  color: #999;
  font-size: 12px;
  margin-bottom: 5px;
}

.shop-name {
  color: #999;
  font-size: 12px;
  text-decoration: underline;
}

.pagination-box {
  margin-top: 30px;
  text-align: right;
}
</style>
