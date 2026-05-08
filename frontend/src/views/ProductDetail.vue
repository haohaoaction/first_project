<template>
  <div class="product-detail-page">
    <PageHeader />

    <!-- Main Content -->
    <div class="main-content" v-loading="loading">
      <div class="breadcrumb">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item><a @click="$router.go(-1)">返回上一页</a></el-breadcrumb-item>
          <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <div class="product-container">
        <!-- Left Image -->
        <div class="product-image">
          <div class="main-img">
            <img :src="product.imageUrl" :alt="product.name" />
          </div>
          <div class="thumb-list" v-if="product.detailImages">
             <!-- Mock thumbnails since we don't have real list yet -->
             <img v-for="i in 4" :key="i" :src="product.imageUrl" class="thumb-item" />
          </div>
        </div>

        <!-- Right Info -->
        <div class="product-info">
          <h1 class="p-title">{{ product.name }}</h1>
          <div class="shop-link" v-if="product.shopName">
             <el-icon><Shop /></el-icon>
             <span @click="goToShop(product.shopId)">店铺：{{ product.shopName }}</span>
          </div>
          <div class="p-desc">{{ product.description }}</div>
          
          <div class="price-box">
            <span class="label">{{ t('goods.price') }}</span>
            <span class="symbol">{{ currencyStore.symbol }}</span>
            <span class="price">{{ product.price ? (product.price * currencyStore.rate).toFixed(2) : '0.00' }}</span>
          </div>

          <div class="meta-info">
            <div class="meta-item">
              <span class="label">{{ t('goods.sales') }}</span>
              <span class="value">{{ product.salesCount || 0 }}</span>
            </div>
            <div class="meta-item">
              <span class="label">{{ t('goods.stock') }}</span>
              <span class="value">{{ product.stock }}</span>
            </div>
          </div>

          <div class="sku-box">
            <div class="sku-row">
              <span class="label">{{ t('goods.stock') }}</span>
              <el-input-number v-model="quantity" :min="1" :max="product.stock" />
            </div>
          </div>

          <div class="action-box">
            <el-button type="warning" size="large" plain @click="addToCart">{{ t('goods.addToCart') }}</el-button>
            <el-button type="danger" size="large" @click="buyNow">{{ t('goods.buyNow') }}</el-button>
            <el-button 
              size="large" 
              :type="isCollected ? 'primary' : 'default'" 
              :plain="!isCollected"
              @click="toggleCollect"
            >
              <el-icon v-if="isCollected"><StarFilled /></el-icon>
              <el-icon v-else><Star /></el-icon>
              {{ isCollected ? '已取消收藏' : '收藏' }}
            </el-button>
          </div>
        </div>
      </div>

      <!-- Detail Tabs -->
      <div class="detail-tabs">
        <el-tabs v-model="activeTab">
          <el-tab-pane :label="t('goods.detail')" name="detail">
            <div class="detail-content">
              <p>{{ product.description }}</p>
              <img :src="product.imageUrl" style="max-width: 100%; margin-top: 20px;" />
            </div>
          </el-tab-pane>
          <el-tab-pane :label="t('goods.reviews')" name="comments">
            <div class="comments-container" v-loading="commentsLoading">
              <div v-if="comments.length === 0" class="empty-comment">{{ t('common.noData') }}</div>
              <div v-else class="comment-list">
                <div v-for="comment in comments" :key="comment.id" class="comment-item">
                  <div class="user-row">
                    <span class="username">{{ comment.username }}</span>
                    <el-rate v-model="comment.rating" disabled text-color="#ff9900" />
                  </div>
                  <div class="content-row">{{ comment.content }}</div>
                  <div class="date-row">{{ new Date(comment.createdAt).toLocaleString() }}</div>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- ItemCF Recommendations (Algorithm 2) -->
      <div class="recommend-section" v-if="recommendations.length > 0">
         <h3 class="rec-title"><el-icon><Goods /></el-icon> 购买了该商品的用户还买了</h3>
         <div class="rec-list">
            <div class="rec-item" v-for="item in recommendations" :key="item.id" @click="goToDetail(item.id)">
               <img :src="item.imageUrl" />
               <div class="rec-name" :title="item.name">{{ item.name }}</div>
               <div class="rec-price">{{ currencyStore.symbol }}{{ (item.price * currencyStore.rate).toFixed(2) }}</div>
            </div>
         </div>
      </div>
    </div>

    <!-- Address Selection Dialog -->
    <el-dialog v-model="addressDialogVisible" title="选择收货地址" width="500px" @open="fetchAddresses">
      <div v-if="addressList.length === 0" class="no-address">
        <el-empty description="暂无收货地址，请先添加地址">
          <el-button type="primary" @click="$router.push('/address')">添加地址</el-button>
        </el-empty>
      </div>
      <div v-else>
        <el-radio-group v-model="selectedAddressId" class="address-list">
          <div v-for="item in addressList" :key="item.id" class="address-item" :class="{ 'is-selected': selectedAddressId === item.id }">
            <el-radio :label="item.id">
              <span class="name">{{ item.receiverName }}</span>
              <span class="phone">{{ item.phone }}</span>
              <el-tag v-if="item.isDefault === 1" size="small" type="success" effect="plain" style="margin-left: 10px">默认</el-tag>
            </el-radio>
            <div class="detail">{{ item.address }}</div>
          </div>
        </el-radio-group>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addressDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmBuy" :disabled="!selectedAddressId" :loading="submitting">确定购买</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productApi, recommendApi, collectApi, commentApi, addressApi, cartApi, orderApi } from '../api'
import { ElMessage } from 'element-plus'
import { Shop, Star, StarFilled, Goods } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import PageHeader from '../components/PageHeader.vue'
import { useCurrencyStore } from '../stores/currency'

const { t, locale } = useI18n()
const currencyStore = useCurrencyStore()

const route = useRoute()
const router = useRouter()
const product = ref({})
const loading = ref(false)
const quantity = ref(1)
const activeTab = ref('detail')
const comments = ref([])
const commentsLoading = ref(false)
const recommendations = ref([])

const addressDialogVisible = ref(false)
const addressList = ref([])
const selectedAddressId = ref(null)
const submitting = ref(false)
const isCollected = ref(false)

const goToShop = (shopId) => {
  ElMessage.info('跳转到店铺: ' + shopId)
}

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

const fetchProduct = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const response = await productApi.getDetail(id, { lang: locale.value })
    if (response.data.code === 200) {
      product.value = response.data.data
      fetchComments(id)
      checkCollect(id)
      fetchRecommendations(id)
    } else {
      ElMessage.error(response.data.msg || '获取商品详情失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('网络请求失败')
  } finally {
    loading.value = false
  }
}

const fetchRecommendations = async (id) => {
   try {
      const response = await recommendApi.getItemCf(id, {
        limit: 5,
        lang: locale.value
      })
      if (response.data.code === 200) {
         recommendations.value = response.data.data
      }
   } catch (error) {
      console.error('Fetch recommendations failed', error)
   }
}

const checkCollect = async (id) => {
  try {
    const token = sessionStorage.getItem('userToken')
    if (!token) return
    const res = await collectApi.check(id)
    if (res.data.code === 200) {
      isCollected.value = res.data.data
    }
  } catch (err) {
    console.error(err)
  }
}

const toggleCollect = async () => {
  const token = sessionStorage.getItem('userToken')
  if (!token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    if (isCollected.value) {
      const res = await collectApi.delete(product.value.id)
      if (res.data.code === 200) {
        ElMessage.success('已取消收藏')
        isCollected.value = false
      }
    } else {
      const res = await collectApi.add({ goodsId: product.value.id })
      if (res.data.code === 200) {
        ElMessage.success('收藏成功')
        isCollected.value = true
      }
    }
  } catch (err) {
    ElMessage.error('操作失败')
  }
}

const fetchComments = async (productId) => {
  commentsLoading.value = true
  try {
    const response = await commentApi.getByProduct(productId)
    if (response.data.code === 200) {
      comments.value = response.data.data.list
    }
  } catch (error) {
    console.error('Failed to fetch comments')
  } finally {
    commentsLoading.value = false
  }
}

const fetchAddresses = async () => {
  try {
    const res = await addressApi.getList()
    if (res.data.code === 200) {
      addressList.value = res.data.data
      if (addressList.value.length > 0) {
        const defaultAddr = addressList.value.find(a => a.isDefault === 1)
        selectedAddressId.value = defaultAddr ? defaultAddr.id : addressList.value[0].id
      }
    }
  } catch (err) {
    console.error('Fetch address failed', err)
  }
}

const addToCart = async () => {
  try {
    const response = await cartApi.add({
      productId: product.value.id,
      quantity: quantity.value
    })
    if (response.data.code === 200) {
      ElMessage.success('已加入购物车')
    } else {
      ElMessage.error(response.data.msg || '添加失败')
    }
  } catch (error) {
    ElMessage.error('添加购物车失败')
  }
}

const buyNow = () => {
  if (product.value.stock < quantity.value) {
    ElMessage.error('库存不足，无法购买')
    return
  }
  addressDialogVisible.value = true
}

const confirmBuy = async () => {
  if (!selectedAddressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  
  submitting.value = true
  try {
    const response = await orderApi.create({
      goodsId: product.value.id,
      quantity: quantity.value,
      addressId: selectedAddressId.value,
      currency: currencyStore.currentCurrency,
      exchangeRate: currencyStore.rate
    })
    
    if (response.data.code === 200) {
      ElMessage.success('下单成功')
      addressDialogVisible.value = false
      router.push('/orders')
    } else {
      ElMessage.error(response.data.msg || '下单失败')
    }
  } catch (error) {
    ElMessage.error('下单请求失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchProduct()
})

// Watch route changes to reload data when clicking recommendation items
watch(() => route.params.id, (newId) => {
  if (newId) fetchProduct()
})

// Watch locale changes to reload translation
watch(locale, () => {
  fetchProduct()
})
</script>

<style scoped>
.recommend-section {
  width: 1200px;
  margin: 20px auto;
  background: white;
  padding: 20px;
  border-top: 2px solid #ff5000;
}
.rec-title { font-size: 18px; margin-bottom: 20px; color: #333; display: flex; align-items: center; gap: 10px; }
.rec-list { display: flex; gap: 20px; }
.rec-item { width: 200px; cursor: pointer; transition: all 0.2s; border: 1px solid transparent; padding: 10px; }
.rec-item:hover { border-color: #eee; box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.rec-item img { width: 100%; height: 180px; object-fit: cover; margin-bottom: 10px; }
.rec-name { font-size: 14px; color: #333; height: 40px; overflow: hidden; margin-bottom: 5px; line-height: 1.4; }
.rec-price { font-size: 16px; color: #ff5000; font-weight: bold; }

.address-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.address-item {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 10px;
  cursor: pointer;
  transition: all 0.3s;
}
.address-item:hover {
  border-color: #ff5000;
}
.address-item.is-selected {
  border-color: #ff5000;
  background-color: #fff0e6;
}
.address-item .name {
  font-weight: bold;
  margin-right: 10px;
}
.address-item .phone {
  color: #666;
}
.address-item .detail {
  margin-top: 5px;
  color: #999;
  font-size: 13px;
  padding-left: 24px;
}
.no-address {
  padding: 20px 0;
  text-align: center;
}

.product-detail-page {
  min-height: 100vh;
  background-color: #f0f2f5;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
  padding-bottom: 50px;
}

.header {
  background: white;
  padding: 20px 0;
  border-bottom: 2px solid #ff5000;
}

.header-content {
  width: 1200px;
  margin: 0 auto;
}

.logo {
  font-size: 28px;
  font-weight: bold;
  color: #ff5000;
  display: flex;
  align-items: center;
  cursor: pointer;
}

.logo-icon {
  margin-right: 10px;
}

.main-content {
  width: 1200px;
  margin: 20px auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.product-container {
  display: flex;
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.product-image {
  width: 400px;
  margin-right: 40px;
}

.main-img img {
  width: 400px;
  height: 400px;
  object-fit: cover;
  border: 1px solid #eee;
}

.thumb-list {
  display: flex;
  margin-top: 10px;
  gap: 10px;
}

.thumb-item {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border: 1px solid #eee;
  cursor: pointer;
}

.thumb-item:hover {
  border-color: #ff5000;
}

.product-info {
  flex: 1;
}

.p-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.shop-link {
  margin-bottom: 10px;
  font-size: 13px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 5px;
}

.shop-link span {
  cursor: pointer;
  text-decoration: underline;
}

.shop-link span:hover {
  color: #ff5000;
}

.p-desc {
  font-size: 14px;
  color: #999;
  margin-bottom: 20px;
}

.price-box {
  background: #fff2e8;
  padding: 15px;
  margin-bottom: 20px;
}

.price-box .label {
  color: #999;
  margin-right: 10px;
}

.price-box .symbol {
  color: #ff5000;
  font-size: 18px;
}

.price-box .price {
  color: #ff5000;
  font-size: 30px;
  font-weight: bold;
}

.meta-info {
  display: flex;
  margin-bottom: 20px;
  border-bottom: 1px dotted #eee;
  padding-bottom: 10px;
}

.meta-item {
  margin-right: 30px;
  font-size: 14px;
}

.meta-item .label {
  color: #999;
  margin-right: 10px;
}

.sku-box {
  margin-bottom: 30px;
}

.sku-row {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.sku-row .label {
  width: 60px;
  color: #666;
}

.action-box {
  margin-top: 30px;
}

.detail-tabs {
  background: white;
  padding: 20px;
  border-radius: 8px;
  min-height: 300px;
}

.detail-content {
  padding: 20px;
  font-size: 14px;
  line-height: 1.6;
  color: #333;
}

.empty-comment {
  text-align: center;
  color: #999;
  padding: 50px 0;
}

.comment-item {
  padding: 20px 0;
  border-bottom: 1px solid #eee;
}

.user-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.username {
  margin-right: 15px;
  font-size: 14px;
  color: #666;
}

.content-row {
  margin-bottom: 10px;
  color: #333;
  line-height: 1.5;
}

.date-row {
  font-size: 12px;
  color: #999;
}
</style>
