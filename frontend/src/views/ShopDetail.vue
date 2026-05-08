<template>
  <div class="shop-detail-page">
    <div v-if="loading" class="loading-state">
       <el-skeleton :rows="5" animated />
    </div>
    
    <div v-else-if="error" class="error-state">
      <el-result icon="error" :title="error" sub-title="请返回首页">
        <template #extra>
          <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
        </template>
      </el-result>
    </div>

    <div v-else class="shop-container">
       <!-- Shop Header -->
       <div class="shop-header">
         <div class="header-content">
            <el-avatar :size="80" :src="shopInfo.shopLogo || 'https://picsum.photos/100/100'" shape="square" />
            <div class="shop-info">
               <h1 class="shop-name">{{ shopInfo.shopName }}</h1>
               <div class="shop-tags">
                  <el-tag type="danger" size="small">金牌店铺</el-tag>
                  <el-tag type="success" size="small">官方认证</el-tag>
               </div>
            </div>
            <div class="shop-actions">
               <el-button type="primary" plain icon="Star">收藏店铺</el-button>
            </div>
         </div>
       </div>

       <!-- Shop Content -->
       <div class="shop-main">
          <div class="shop-nav">
             <span class="active">全部商品</span>
          </div>

          <!-- Product Grid -->
          <div class="product-grid">
            <div v-if="products.length === 0" class="empty-state">
               <el-empty description="该店铺暂无商品上架" />
            </div>

            <div 
              v-else 
              v-for="product in products" 
              :key="product.id" 
              class="product-card"
              @click="goToDetail(product.id)"
            >
              <div class="img-box">
                <img :src="product.imageUrl" :alt="product.name" />
              </div>
              <div class="info-box">
                <div class="price-line">
                  <span class="currency">¥</span>
                  <span class="price-val">{{ product.price }}</span>
                  <span class="sales-count">{{ product.salesCount }}人付款</span>
                </div>
                <div class="title-line" :title="product.name">
                  {{ product.name }}
                </div>
                <div class="action-line">
                  <el-button size="small" type="danger" plain @click.stop="addToCart(product)">加入购物车</el-button>
                </div>
              </div>
            </div>
          </div>
          
          <!-- Pagination -->
          <div class="pagination-box" v-if="total > 100">
             <el-pagination 
               background 
               layout="prev, pager, next" 
               :total="total" 
               :page-size="100"
               @current-change="handlePageChange"
             />
          </div>
       </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { shopApi, productApi, cartApi } from '../api'
import { ElMessage } from 'element-plus'
import { Star } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const shopId = route.params.id
const shopInfo = ref({})
const products = ref([])
const loading = ref(true)
const error = ref('')
const total = ref(0)
const currentPage = ref(1)

const fetchShopInfo = async () => {
  try {
    const res = await shopApi.getDetail(shopId)
    if (res.data.code === 200) {
       shopInfo.value = res.data.data
    } else {
       error.value = res.data.msg || '店铺不存在'
    }
  } catch (err) {
    error.value = '获取店铺信息失败'
    console.error(err)
  }
}

const fetchShopProducts = async () => {
  try {
    const res = await productApi.getGoodsList({
      shopId: shopId,
      page: currentPage.value,
      size: 100
    })
    if (res.data.code === 200) {
       products.value = res.data.data.list
       total.value = res.data.data.total
    }
  } catch (err) {
     console.error('Fetch products failed', err)
  }
}

const handlePageChange = (page) => {
   currentPage.value = page
   fetchShopProducts()
}

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

const addToCart = async (product) => {
  if (!userStore.userInfo.username) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    const response = await cartApi.add({
      productId: product.id,
      quantity: 1
    })
    if (response.data.code === 200) {
      ElMessage.success('已加入购物车')
    } else {
      ElMessage.error(response.data.msg || '添加失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('添加购物车失败')
  }
}

onMounted(async () => {
   if (!shopId) {
      error.value = '参数错误'
      loading.value = false
      return
   }
   await fetchShopInfo()
   if (!error.value) {
      await fetchShopProducts()
   }
   loading.value = false
})
</script>

<style scoped>
.shop-detail-page {
  min-height: 100vh;
  background-color: #f4f4f4;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
  padding-bottom: 50px;
}

.shop-header {
   background: white;
   padding: 20px 0;
   margin-bottom: 20px;
   box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.header-content {
   width: 1200px;
   margin: 0 auto;
   display: flex;
   align-items: center;
}

.shop-info {
   margin-left: 20px;
   flex: 1;
}

.shop-name {
   font-size: 24px;
   font-weight: bold;
   margin-bottom: 10px;
}

.shop-tags {
   display: flex;
   gap: 10px;
}

.shop-main {
   width: 1200px;
   margin: 0 auto;
   background: white;
   min-height: 500px;
   padding: 20px;
   border-radius: 8px;
}

.shop-nav {
   border-bottom: 2px solid #ff5000;
   margin-bottom: 20px;
   display: flex;
}

.shop-nav span {
   padding: 10px 20px;
   cursor: pointer;
   font-size: 16px;
}

.shop-nav span.active {
   background: #ff5000;
   color: white;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr); /* 5 columns */
  gap: 20px;
  margin-top: 20px;
}

.product-card {
  background: white;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
  cursor: pointer;
  padding: 10px;
}

.product-card:hover {
  border-color: #ff5000;
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.img-box {
  width: 100%;
  height: 200px;
  overflow: hidden;
  border-radius: 4px;
}

.img-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info-box {
  padding: 10px 5px;
}

.price-line {
  color: #ff5000;
  margin-bottom: 5px;
}

.currency {
  font-size: 14px;
}

.price-val {
  font-size: 20px;
  font-weight: bold;
}

.sales-count {
  float: right;
  color: #999;
  font-size: 12px;
  margin-top: 6px;
}

.title-line {
  font-size: 14px;
  color: #333;
  line-height: 1.4;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 10px;
}

.action-line {
   text-align: center;
}

.loading-state, .error-state {
   padding: 50px;
   text-align: center;
}

.pagination-box {
   margin-top: 30px;
   text-align: center;
}
</style>
