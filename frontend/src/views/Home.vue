<template>
  <div class="home-container">
    <!-- Top Navigation Bar -->
    <div class="top-nav">
      <div class="nav-content">
        <div class="nav-left">
          <LangSwitch class="lang-switch-item" />
          <CurrencySwitch class="currency-switch-item" />
          <!-- User Status -->
          <span class="login-status" v-if="!user.username && !adminUser.username">
            <span class="highlight" @click="$router.push('/login')">{{ t('common.login') }}</span>
            <span class="register" @click="$router.push('/register')">{{ t('common.register') }}</span>
          </span>
          <span class="login-status" v-else>
            <template v-if="adminUser.username">
              <span class="username admin-tag">{{ t('common.admin') }}: {{ adminUser.username }}</span>
              <span class="logout" @click="handleLogout('admin')">{{ t('common.logout') }}</span>
              <span class="logout" @click="handleLogout('user')" v-if="user.username">{{ t('common.logout') }}</span>
            </template>
            <template v-else-if="user.username">
              <template v-if="user.role === 'MERCHANT'">
                  <span class="username merchant-tag">{{ t('common.merchant') }}: {{ user.nickname || user.username }}</span>
              </template>
              <template v-else>
                  <span class="username">Hi, {{ user.nickname || user.username }}</span>
              </template>
              <span class="logout" @click="handleLogout('user')">{{ t('common.logout') }}</span>
            </template>
          </span>
        </div>
        <div class="nav-right">
          <template v-if="adminUser.username">
             <span class="cart-link" @click="$router.push('/admin/dashboard')">
                <el-icon><Monitor /></el-icon> {{ t('common.adminPanel') }}
             </span>
          </template>
          <template v-else-if="user.role === 'MERCHANT'">
             <span class="cart-link" @click="$router.push('/merchant')">
                <el-icon><Shop /></el-icon> {{ t('common.merchantCenter') }}
             </span>
             <span class="cart-link" @click="$router.push('/user/info')">
              <el-icon><User /></el-icon> {{ t('common.accountSettings') }}
            </span>
          </template>
          <template v-else>
            <span class="cart-link" @click="$router.push('/user/info')">
              <el-icon><User /></el-icon> {{ t('common.profile') }}
            </span>
            <span class="cart-link" @click="$router.push('/user/orders')">
              <el-icon><List /></el-icon> {{ t('common.myOrders') }}
            </span>
            <span class="cart-link" @click="$router.push('/cart')">
              <el-icon><ShoppingCart /></el-icon> {{ t('common.cart') }}
            </span>
            <span class="cart-link" @click="$router.push('/user/collect')">
              <el-icon><Star /></el-icon> {{ t('common.favorite') }}
            </span>
          </template>
        </div>
      </div>
    </div>

    <!-- Main Header (Search) -->
    <div class="main-header">
      <div class="header-inner">
        <div class="logo-area">
          <h1 class="logo-text">
            <el-icon class="logo-icon"><Shop /></el-icon> Global Shop
          </h1>
        </div>
        <div class="search-area">
          <div class="search-box" role="search">
            <div class="search-input-wrapper">
              <input v-model="searchKeyword" :placeholder="t('common.searchPlaceholder')" @keyup.enter="handleSearch" />
              <button class="search-btn" @click="handleSearch">
                {{ t('common.search') }}
              </button>
            </div>
            <div class="hot-search">
              <span v-for="(term, idx) in hotSearchList" :key="idx">{{ term }}</span>
            </div>
          </div>
        </div>
        <div class="header-promo">
           <div class="service-item">
              <el-icon><Service /></el-icon>
              <span>正品保障</span>
           </div>
           <div class="service-item">
              <el-icon><Goods /></el-icon>
              <span>七天退换</span>
           </div>
        </div>
      </div>
    </div>

    <!-- Main Nav Bar (Dark Style) -->
    <div class="main-nav-bar">
       <div class="nav-bar-content">
          <div class="all-cats-btn">
             <el-icon><List /></el-icon> {{ t('common.market') }}
          </div>
          <ul class="nav-links">
             <li class="active">{{ t('common.home') }}</li>
             <li>{{ t('goods.newArrival') }}</li>
             <li>{{ t('goods.bestSeller') }}</li>
             <li>品牌专区</li>
             <li>特价商品</li>
          </ul>
       </div>
    </div>

    <!-- Banner Area -->
    <div class="banner-area">
       <!-- Left Category Nav (Floating) -->
       <div class="category-nav">
          <ul class="cat-list">
            <li v-for="(cat, index) in categories" :key="index" @click="handleCategoryClick(cat)">
              <span class="cat-icon"><el-icon><component :is="cat.icon || 'Goods'" /></el-icon></span>
              <span class="cat-name">{{ getCategoryName(cat) }}</span>
              <el-icon class="arrow"><ArrowRight /></el-icon>
            </li>
          </ul>
       </div>

       <!-- Center Carousel -->
       <div class="main-carousel">
          <el-carousel height="400px" trigger="click">
            <el-carousel-item v-for="(item, index) in carouselProducts" :key="item.id">
               <div class="banner-slide" :style="{ background: getCarouselColor(index) }" @click="goToDetail(item.id)">
                  <div class="slide-content">
                     <div class="slide-text">
                        <h2>{{ item.name }}</h2>
                        <p class="slide-price">{{ currencyStore.symbol }}{{ (item.price * currencyStore.rate).toFixed(2) }}</p>
                        <el-button type="warning" round>立即抢购</el-button>
                     </div>
                     <img :src="item.imageUrl" class="slide-img" />
                  </div>
               </div>
            </el-carousel-item>
          </el-carousel>
       </div>

       <!-- Right User/News/HotRec -->
       <div class="right-news-panel">
          <div class="user-card-mini">
             <div class="avatar-row">
                <el-avatar :size="45" :src="user.avatar" :icon="UserFilled" />
                <div class="user-welcome">
                   <p>Hi, {{ user.nickname || '欢迎光临' }}</p>
                   <div class="user-auth-links" v-if="!user.username">
                      <span @click="$router.push('/login')">登录</span> | <span @click="$router.push('/register')">注册</span>
                   </div>
                </div>
             </div>
             <div class="user-stat-row">
                <div class="u-stat" @click="$router.push('/user/orders?tab=shipped')" style="cursor:pointer;"><span>{{ orderCounts.toReceive || 0 }}</span><p>待收货</p></div>
                <div class="u-stat" @click="$router.push('/user/orders?tab=paid')" style="cursor:pointer;"><span>{{ orderCounts.toShip || 0 }}</span><p>待发货</p></div>
                <div class="u-stat" @click="$router.push('/user/orders?tab=pending')" style="cursor:pointer;"><span>{{ orderCounts.toPay || 0 }}</span><p>待付款</p></div>
             </div>
          </div>
          
          <!-- Hot Recommendations (Algorithm 1) -->
          <div class="hot-rec-mini">
             <h4><el-icon><HotWater /></el-icon> 猜你喜欢</h4>
             <ul class="hot-rec-list">
                <li v-for="item in hotRecommendations.slice(0, 3)" :key="item.id" @click="goToDetail(item.id)">
                   <img :src="item.imageUrl" />
                   <div class="rec-info">
                      <div class="rec-name">{{ item.name }}</div>
                      <div class="rec-price">{{ currencyStore.symbol }}{{ (item.price * currencyStore.rate).toFixed(2) }}</div>
                   </div>
                </li>
             </ul>
          </div>
       </div>
    </div>

    <!-- Floor Sections -->
    <div class="floors-container">
       <div class="floor-section" v-for="(cat, index) in floorCategories" :key="cat.id">
          <div class="floor-header">
             <div class="floor-title">
                <span class="floor-idx">{{ index + 1 }}F</span>
                <h3>{{ getCategoryName(cat) }}</h3>
             </div>
             <div class="floor-more" @click="handleCategoryClick(cat)">
                查看更多 <el-icon><ArrowRight /></el-icon>
             </div>
          </div>
          <div class="floor-body">
             <!-- Left Large Promo -->
             <div class="floor-left-promo" :style="{ background: getFloorColor(index) }">
                <div class="promo-content">
                   <h4>{{ getCategoryName(cat) }}</h4>
                   <p>精选好物</p>
                   <div class="promo-decoration"></div>
                   <el-button size="small" round @click="handleCategoryClick(cat)">GO ></el-button>
                </div>
                <img :src="getFloorPromoImage(index)" class="promo-bg-img" />
             </div>
             <!-- Right Grid -->
             <div class="floor-grid">
                <div class="product-item-simple" v-for="product in getFloorProducts(index)" :key="product.id" @click="goToDetail(product.id)">
                   <div class="p-img">
                      <img :src="product.imageUrl" />
                   </div>
                   <div class="p-info">
                      <div class="p-name" :title="product.name">{{ product.name }}</div>
                      <div class="p-price">{{ currencyStore.symbol }}{{ (product.price * currencyStore.rate).toFixed(2) }}</div>
                   </div>
                </div>
             </div>
          </div>
       </div>
    </div>

    <!-- Brand Partners -->
    <div class="brand-partners">
       <div class="partner-title">合作品牌</div>
       <div class="partner-list">
          <div class="partner-item" v-for="i in 8" :key="i">
             <el-icon><shop /></el-icon> <span>Brand {{ i }}</span>
          </div>
       </div>
    </div>

    <!-- Footer -->
    <div class="site-footer">
       <div class="footer-service">
          <div class="service-unit">
             <div class="s-icon"><el-icon><medal /></el-icon></div>
             <div class="s-text">
                <h4>正品保障</h4>
                <p>正品保障，提供发票</p>
             </div>
          </div>
          <div class="service-unit">
             <div class="s-icon"><el-icon><lightning /></el-icon></div>
             <div class="s-text">
                <h4>急速物流</h4>
                <p>急速物流，急速送达</p>
             </div>
          </div>
          <div class="service-unit">
             <div class="s-icon"><el-icon><headset /></el-icon></div>
             <div class="s-text">
                <h4>无忧售后</h4>
                <p>7天无理由退换货</p>
             </div>
          </div>
          <div class="service-unit">
             <div class="s-icon"><el-icon><present /></el-icon></div>
             <div class="s-text">
                <h4>特色服务</h4>
                <p>私人定制家电套餐</p>
             </div>
          </div>
       </div>
       <div class="footer-links">
          <dl>
             <dt>购物指南</dt>
             <dd>购物流程</dd>
             <dd>会员介绍</dd>
             <dd>生活旅行</dd>
             <dd>常见问题</dd>
          </dl>
          <dl>
             <dt>配送方式</dt>
             <dd>上门自提</dd>
             <dd>211限时达</dd>
             <dd>配送服务查询</dd>
             <dd>配送费收取标准</dd>
          </dl>
          <dl>
             <dt>支付方式</dt>
             <dd>货到付款</dd>
             <dd>在线支付</dd>
             <dd>分期付款</dd>
             <dd>公司转账</dd>
          </dl>
          <dl>
             <dt>售后服务</dt>
             <dd>售后政策</dd>
             <dd>价格保护</dd>
             <dd>退款说明</dd>
             <dd>返修/退换货</dd>
          </dl>
          <dl>
             <dt>特色服务</dt>
             <dd>夺宝岛</dd>
             <dd>DIY装机</dd>
             <dd>延保服务</dd>
             <dd>Global E-Card</dd>
          </dl>
       </div>
       <div class="footer-copyright">
          <p>关于我们 | 联系我们 | 联系客服 | 合作招商 | 商家帮助 | 营销中心 | 手机京东 | 友情链接 | 销售联盟 | 京东社区 | 风险监测 | 隐私政策 | 京东公益 | English Site | Media & IR</p>
          <p>Copyright © 2024-2026 Global Shop 版权所有</p>
       </div>
    </div>

    <el-backtop :right="40" :bottom="40" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { categoryApi, recommendApi, orderApi, productApi } from '../api'
import { ElMessage } from 'element-plus'
import { 
  Shop, Search, ShoppingCart, UserFilled, ArrowRight, Star,
  Monitor, List, User, Service, Goods, Van, Present,
  Medal, Lightning, Headset, HotWater
} from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { useI18n } from 'vue-i18n'
import LangSwitch from '../components/LangSwitch.vue'
import CurrencySwitch from '../components/CurrencySwitch.vue'
import { useCurrencyStore } from '../stores/currency'

const { t, locale } = useI18n()
const router = useRouter()
const userStore = useUserStore()
const currencyStore = useCurrencyStore()
const user = computed(() => userStore.userInfo)
const adminUser = ref({})

const hotSearchList = ['iPhone', 'MacBook', 'Dress', 'Shoes']
const products = ref([])
const carouselProducts = ref([])
const categories = ref([])
const searchKeyword = ref('')
const hotRecommendations = ref([])

const orderCounts = ref({
  toPay: 0,
  toShip: 0,
  toReceive: 0
})

const floorCategories = computed(() => {
   // Use first 4 categories for floors, or mock if empty
   return categories.value.length > 0 ? categories.value.slice(0, 4) : [
      { id: 1, name: '电子产品' },
      { id: 2, name: '时尚服饰' },
      { id: 3, name: '家居生活' },
      { id: 4, name: '美妆护肤' }
   ]
})

const fetchCategories = async () => {
  try {
    const response = await categoryApi.getList({ lang: locale.value })
    if (response.data.code === 200) {
      categories.value = response.data.data
    }
  } catch (error) {
    console.error('Failed to fetch categories', error)
  }
}

const fetchHotRecommendations = async () => {
   try {
      const response = await recommendApi.getHot({
        limit: 5,
        lang: locale.value
      })
      if (response.data.code === 200) {
         hotRecommendations.value = response.data.data
      }
   } catch (error) {
      console.error('Failed to fetch hot recommendations', error)
      // Fallback to carousel products if API fails
      hotRecommendations.value = carouselProducts.value.slice(0, 3)
   }
}

const fetchOrderCounts = async () => {
  if (!userStore.token) return
  try {
    const response = await orderApi.getCounts()
    if (response.data.code === 200) {
      orderCounts.value = response.data.data
    }
  } catch (error) {
    console.error('Failed to fetch order counts', error)
  }
}

const fetchProducts = async () => {
  try {
    const response = await productApi.getList({
      size: 40,
      lang: locale.value
    })
    if (response.data.code === 200 && response.data.data.list.length > 0) {
      products.value = response.data.data.list
      carouselProducts.value = products.value.slice(0, 4)
      // If backend recommendation fails, we have data here too
      if (hotRecommendations.value.length === 0) {
         hotRecommendations.value = products.value.slice(0, 3)
      }
    } else {
       // Fallback mock data if API is empty or fails
       generateMockProducts()
    }
  } catch (error) {
    console.error(error)
    generateMockProducts()
  }
}

const generateMockProducts = () => {
   const mocks = []
   for (let i = 1; i <= 32; i++) {
      mocks.push({
         id: i,
         name: `Mock Product ${i} - High Quality Item`,
         price: (Math.random() * 100 + 10).toFixed(2),
         imageUrl: `https://via.placeholder.com/200?text=Product+${i}`,
         description: 'This is a mock product for demonstration.'
      })
   }
   products.value = mocks
   carouselProducts.value = mocks.slice(0, 4)
   hotRecommendations.value = mocks.slice(0, 3)
}

const getCategoryName = (cat) => {
  if (!cat || !cat.name) return ''
  const map = {
    '电子产品': 'categories.electronics',
    '时尚服饰': 'categories.fashion',
    '家居生活': 'categories.homeLiving',
    '美妆护肤': 'categories.beauty',
    '食品饮料': 'categories.food',
    'Phones': 'categories.phone',
    'Laptops': 'categories.laptop',
    'Men\'s Wear': 'categories.men_clothing',
    'Women\'s Wear': 'categories.women_clothing'
  }
  const name = cat.name.trim()
  const key = map[name]
  return key ? t(key) : cat.name
}

const getFloorColor = (index) => {
   const colors = ['#f9f3ef', '#f0f9f4', '#eef7fe', '#fdf6ec']
   return colors[index % colors.length]
}

const getFloorPromoImage = (index) => {
   // Return a product image from the list as promo bg if available
   if (products.value.length > index) {
      return products.value[index].imageUrl
   }
   return 'https://via.placeholder.com/200'
}

const getFloorProducts = (index) => {
   // Slice products for demo. In real app, filter by category ID
   const start = index * 8
   return products.value.slice(start, start + 8)
}

const getCarouselColor = (index) => {
  const colors = ['#e8f4ff', '#fff0f0', '#f0f9eb', '#fff8e6']
  return colors[index % colors.length]
}

const handleSearch = () => {
   if (!searchKeyword.value.trim()) {
      ElMessage.warning(t('common.pleaseInputKeyword') || '请输入关键词')
      return
   }
   router.push({ path: '/search', query: { q: searchKeyword.value.trim() } })
}

const handleCategoryClick = (cat) => {
   if (cat.id) router.push(`/category/${cat.id}`)
}

const goToDetail = (id) => router.push(`/product/${id}`)

const handleLogout = (type) => {
  if (type === 'admin') {
    sessionStorage.removeItem('adminUser')
    sessionStorage.removeItem('adminToken')
    adminUser.value = {}
  } else {
    userStore.logout()
  }
  router.push('/login')
}

onMounted(() => {
  const admin = sessionStorage.getItem('adminUser')
  if (admin) adminUser.value = JSON.parse(admin)
  fetchCategories()
  fetchProducts()
  fetchHotRecommendations()
  fetchOrderCounts()
})

watch(locale, () => {
  fetchCategories()
  fetchProducts()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  font-family: "Microsoft YaHei", sans-serif;
  padding-bottom: 50px;
}

/* Top Nav */
.top-nav {
  background: #333;
  color: #ccc;
  height: 30px;
  line-height: 30px;
  font-size: 12px;
}
.nav-content {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
}
.nav-left span, .nav-right span {
  margin: 0 10px;
  cursor: pointer;
}
.nav-left span:hover, .nav-right span:hover {
  color: white;
}
.highlight { color: #ffb800; }

/* Main Header */
.main-header {
  background: white;
  padding: 20px 0;
}
.header-inner {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
}
.logo-text {
  color: #333;
  font-size: 28px;
  display: flex;
  align-items: center;
  gap: 10px;
  width: 250px;
}
.logo-icon { color: #ffb800; }
.search-area { flex: 1; }
.search-box { display: flex; flex-direction: column; align-items: center; }
.search-input-wrapper {
  display: flex;
  width: 500px;
  border: 2px solid #ffb800;
}
.search-input-wrapper input {
  flex: 1;
  border: none;
  padding: 10px;
  outline: none;
}
.search-btn {
  background: #ffb800;
  border: none;
  color: white;
  width: 80px;
  font-weight: bold;
  cursor: pointer;
}
.hot-search { margin-top: 5px; font-size: 12px; color: #999; display: flex; gap: 10px; }
.header-promo { display: flex; gap: 20px; color: #666; font-size: 12px; }
.service-item { display: flex; align-items: center; gap: 5px; }

/* Main Nav Bar */
.main-nav-bar {
  background: #2b2b2b; /* Dark background from reference */
  height: 40px;
  border-bottom: 2px solid #ffb800;
}
.nav-bar-content {
  width: 1200px;
  margin: 0 auto;
  display: flex;
}
.all-cats-btn {
  width: 190px;
  background: #ffb800;
  color: white;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  height: 40px;
}
.nav-links {
  display: flex;
  list-style: none;
  margin: 0;
  padding: 0;
}
.nav-links li {
  padding: 0 25px;
  line-height: 40px;
  color: white;
  font-size: 14px;
  cursor: pointer;
}
.nav-links li:hover, .nav-links li.active {
  background: #ffb800;
}

/* Banner Area */
.banner-area {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  height: 400px;
  position: relative;
}
.category-nav {
  width: 190px;
  background: rgba(40,40,40,0.9);
  color: white;
  z-index: 10;
  height: 100%;
}
.cat-list { list-style: none; padding: 0; margin: 0; }
.cat-list li {
  padding: 12px 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  cursor: pointer;
  border-bottom: 1px solid rgba(255,255,255,0.1);
  font-size: 14px;
}
.cat-list li:hover { background: white; color: #333; }
.cat-icon { margin-right: 10px; }

.main-carousel { flex: 1; overflow: hidden; }
.banner-slide {
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}
.slide-content { display: flex; align-items: center; gap: 40px; width: 80%; }
.slide-img { height: 300px; object-fit: contain; }
.slide-text h2 { font-size: 32px; color: #333; margin-bottom: 10px; }
.slide-price { font-size: 28px; color: #ff5000; font-weight: bold; margin-bottom: 20px; }

.right-news-panel {
  width: 240px;
  background: white;
  border-left: 1px solid #eee;
  display: flex;
  flex-direction: column;
}
.user-card-mini { padding: 15px; border-bottom: 1px solid #eee; }
.avatar-row { display: flex; gap: 10px; align-items: center; margin-bottom: 15px; }
.user-welcome { font-size: 12px; }
.user-auth-links span { cursor: pointer; color: #ffb800; }
.user-stat-row { display: flex; justify-content: space-between; text-align: center; }
.u-stat span { font-weight: bold; color: #ff5000; }
.u-stat p { font-size: 12px; color: #999; margin: 0; }

.news-list { padding: 15px; flex: 1; }
.news-list h4 { margin: 0 0 10px 0; font-size: 14px; border-left: 3px solid #ffb800; padding-left: 8px; }
.news-list ul { list-style: none; padding: 0; margin: 0; }
.news-list li { font-size: 12px; color: #666; margin-bottom: 8px; overflow: hidden; white-space: nowrap; text-overflow: ellipsis; }
.tag { color: #ff5000; margin-right: 5px; }

/* Hot Recommendations */
.hot-rec-mini {
   padding: 15px;
   border-top: 1px solid #eee;
   flex: 1;
   display: flex;
   flex-direction: column;
}
.hot-rec-mini h4 { margin: 0 0 10px 0; font-size: 14px; color: #ff5000; display: flex; align-items: center; gap: 5px; }
.hot-rec-list { list-style: none; padding: 0; margin: 0; flex: 1; overflow-y: auto; }
.hot-rec-list li {
   display: flex;
   gap: 10px;
   margin-bottom: 10px;
   cursor: pointer;
}
.hot-rec-list li img { width: 50px; height: 50px; object-fit: cover; border: 1px solid #eee; }
.hot-rec-list li .rec-info { flex: 1; display: flex; flex-direction: column; justify-content: center; }
.hot-rec-list li .rec-name { font-size: 12px; color: #333; overflow: hidden; white-space: nowrap; text-overflow: ellipsis; max-width: 140px; }
.hot-rec-list li .rec-price { font-size: 12px; color: #ff5000; font-weight: bold; }

.promo-img-small { display: flex; padding: 10px; gap: 5px; }
.p-img-item { flex: 1; height: 60px; display: flex; flex-direction: column; align-items: center; justify-content: center; font-size: 12px; border-radius: 4px; }

/* Floor Sections */
.floors-container { width: 1200px; margin: 20px auto; }
.floor-section { margin-bottom: 30px; }
.floor-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  border-bottom: 2px solid #333;
  padding-bottom: 10px;
  margin-bottom: 15px;
}
.floor-title { display: flex; align-items: center; gap: 10px; }
.floor-idx {
  background: #333;
  color: #ffb800;
  padding: 2px 8px;
  font-weight: bold;
  border-radius: 4px 4px 0 0;
}
.floor-title h3 { margin: 0; font-size: 20px; color: #333; }
.floor-more { font-size: 12px; color: #666; cursor: pointer; display: flex; align-items: center; }

.floor-body { display: flex; height: 420px; border: 1px solid #eee; background: white; }
.floor-left-promo {
  width: 240px;
  position: relative;
  overflow: hidden;
  padding: 30px;
  display: flex;
  flex-direction: column;
}
.promo-content { z-index: 2; position: relative; }
.promo-content h4 { font-size: 24px; margin-bottom: 10px; color: #333; }
.promo-decoration { width: 40px; height: 4px; background: #333; margin: 20px 0; }
.promo-bg-img {
  position: absolute;
  bottom: 20px;
  right: 20px;
  width: 150px;
  height: 150px;
  object-fit: contain;
  transition: transform 0.3s;
}
.floor-left-promo:hover .promo-bg-img { transform: scale(1.1); }

.floor-grid {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  grid-template-rows: repeat(2, 1fr);
}
.product-item-simple {
  border-right: 1px solid #eee;
  border-bottom: 1px solid #eee;
  padding: 15px;
  cursor: pointer;
  transition: box-shadow 0.2s;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
}
.product-item-simple:hover { box-shadow: 0 0 15px rgba(0,0,0,0.1); z-index: 1; }
.product-item-simple .p-img { width: 120px; height: 120px; margin-bottom: 10px; }
.product-item-simple .p-img img { width: 100%; height: 100%; object-fit: contain; }
.product-item-simple .p-name { font-size: 13px; color: #333; height: 36px; overflow: hidden; line-height: 1.4; margin-bottom: 5px; }
.product-item-simple .p-price { color: #ff5000; font-weight: bold; font-size: 16px; }

/* Partners */
.brand-partners {
  width: 1200px;
  margin: 0 auto 40px;
  background: white;
  border: 1px solid #eee;
  padding: 20px;
}
.partner-title { font-weight: bold; margin-bottom: 15px; color: #666; font-size: 14px; }
.partner-list { display: flex; gap: 20px; overflow-x: auto; }
.partner-item {
  width: 120px;
  height: 60px;
  background: #f9f9f9;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-style: italic;
  font-weight: bold;
}
.partner-item:hover { background: #fff; border: 1px solid #ffb800; color: #ffb800; cursor: pointer; }

/* Footer */
.site-footer { background: #eaeaea; padding: 40px 0 20px; border-top: 1px solid #ddd; }
.footer-service {
  width: 1200px;
  margin: 0 auto 40px;
  display: flex;
  justify-content: space-around;
  padding-bottom: 30px;
  border-bottom: 1px solid #dcdcdc;
}
.service-unit { display: flex; align-items: center; gap: 15px; }
.s-icon {
  font-size: 36px;
  color: #ffb800;
  border: 2px solid #ffb800;
  border-radius: 50%;
  width: 60px;
  height: 60px;
  display: flex;
  justify-content: center;
  align-items: center;
}
.s-text h4 { margin: 0 0 5px 0; font-size: 18px; color: #333; }
.s-text p { margin: 0; font-size: 14px; color: #666; }

.footer-links {
  width: 1200px;
  margin: 0 auto 40px;
  display: flex;
  justify-content: space-between;
}
.footer-links dl { margin: 0; }
.footer-links dt { font-size: 16px; font-weight: bold; margin-bottom: 15px; color: #333; }
.footer-links dd { margin: 0 0 8px 0; font-size: 12px; color: #666; cursor: pointer; }
.footer-links dd:hover { color: #ff5000; }

.footer-copyright {
  text-align: center;
  font-size: 12px;
  color: #999;
  border-top: 1px solid #dcdcdc;
  padding-top: 20px;
  width: 1200px;
  margin: 0 auto;
}
.footer-copyright p { margin: 5px 0; }

/* Override dropdown colors in dark nav */
:deep(.el-dropdown-link) {
  color: #ccc !important;
}
:deep(.el-dropdown-link:hover) {
  color: white !important;
}
</style>
