<template>
  <div class="order-list-page">
    <PageHeader subtitle="我的订单" />

    <div class="main-content">
      <div class="order-container">
        <el-tabs v-model="activeTab" @tab-click="handleTabClick">
          <el-tab-pane label="全部订单" name="all"></el-tab-pane>
          <el-tab-pane label="待付款" name="pending"></el-tab-pane>
          <el-tab-pane label="待发货" name="paid"></el-tab-pane>
          <el-tab-pane label="待收货" name="shipped"></el-tab-pane>
          <el-tab-pane label="已完成" name="completed"></el-tab-pane>
        </el-tabs>

        <div v-if="loading" class="loading-box">
          <el-skeleton :rows="3" animated />
        </div>
        <div v-else-if="filteredOrders.length === 0" class="empty-order">
          <el-empty description="暂无相关订单" />
        </div>
        <div v-else class="order-list">
          <div v-for="order in filteredOrders" :key="order.id" class="order-item">
            <div class="order-header">
              <span class="order-time">{{ formatDate(order.createdAt) }}</span>
              <span class="order-no">订单号：{{ order.orderNo }}</span>
              <span class="order-status">{{ getStatusText(order.status) }}</span>
            </div>
            <div class="order-body">
              <div class="product-list">
                <div v-for="item in order.items" :key="item.id" class="product-item">
                  <img :src="item.productImage" class="p-img" />
                  <div class="p-info">
                    <div class="p-name">{{ item.productName }}</div>
                  </div>
                  <div class="p-price">{{ formatPrice(item.price, order) }} x {{ item.quantity }}</div>
                  <div class="p-action" v-if="order.status === 3">
                    <span v-if="item.hasComment" class="reviewed-text">已评价</span>
                    <el-button v-else type="warning" link size="small" @click="handleComment(item)">评价</el-button>
                  </div>
                </div>
              </div>
              <div class="order-info">
                <div class="receiver-info">
                  <p>{{ order.receiverName }}</p>
                  <p>{{ order.receiverPhone }}</p>
                </div>
                <div class="amount-info">
                  <p class="total-amount">总额 {{ formatPrice(order.totalAmount, order) }}</p>
                  <p class="shipping-fee">(含运费 {{ getCurrencySymbol(order.currency || 'CNY') }}0.00)</p>
                </div>
                <div class="action-info">
                  <el-button v-if="order.status === 0" type="primary" size="small" @click="payOrder(order)">立即付款</el-button>
                  <el-button v-if="order.status === 2" type="success" size="small" @click="confirmReceive(order)">确认收货</el-button>
                  <el-button size="small" @click="$router.push(`/product/${order.items[0].productId}`)">再次购买</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Pagination -->
        <div class="pagination-box" v-if="total > 0">
          <el-pagination
            background
            layout="prev, pager, next, total"
            :total="total"
            :page-size="pageSize"
            :current-page="currentPage"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>

    <!-- Comment Dialog -->
    <el-dialog v-model="commentVisible" title="商品评价" width="500px">
      <el-form :model="commentForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="commentForm.rating" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input type="textarea" v-model="commentForm.content" rows="4" placeholder="说说你的使用体验吧~" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="commentVisible = false">取消</el-button>
          <el-button type="primary" @click="submitComment">提交评价</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { orderApi, commentApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Shop } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import PageHeader from '../components/PageHeader.vue'
import { getCurrencySymbol, formatOrderPrice } from '../utils/format'

import { useUserStore } from '../stores/user'
import { useCurrencyStore } from '../stores/currency'

const router = useRouter()
const userStore = useUserStore()
const currencyStore = useCurrencyStore()

const formatPrice = (price, order) => formatOrderPrice(price, order)
const orders = ref([])
const loading = ref(false)
const activeTab = ref('all')

// Pagination
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// Comment Logic
const commentVisible = ref(false)
const currentOrderItem = ref(null)
const commentForm = ref({
  rating: 5,
  content: ''
})

const filteredOrders = computed(() => {
  if (activeTab.value === 'all') return orders.value
  const statusMap = {
    'pending': 0,
    'paid': 1,
    'shipped': 2,
    'completed': 3
  }
  return orders.value.filter(o => o.status === statusMap[activeTab.value])
})

const fetchOrders = async () => {
  loading.value = true
  try {
    const response = await orderApi.getList({ page: currentPage.value, size: pageSize.value })
    if (response.data.code === 200) {
      const data = response.data.data
      // Check if paginated response
      if (data.list) {
        orders.value = data.list
        total.value = data.total
      } else {
        orders.value = data
        total.value = data.length
      }
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取订单列表失败')
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchOrders()
}

const getStatusText = (status) => {
  const map = {
    0: '待付款',
    1: '待发货',
    2: '待收货',
    3: '已完成',
    4: '已取消'
  }
  return map[status] || '未知状态'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString()
}

const handleTabClick = () => {
  // Tab change is handled by computed property
}

const payOrder = async (order) => {
  ElMessageBox.confirm('模拟支付流程：确认支付吗？', '支付确认', {
    confirmButtonText: '支付',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      // Mock payment success -> update status to 1 (Paid)
      await orderApi.updateStatus(order.id, { status: 1 })
      ElMessage.success('支付成功')
      fetchOrders()
    } catch (error) {
      ElMessage.error('支付失败')
    }
  })
}

const confirmReceive = async (order) => {
   ElMessageBox.confirm('确认收到货物了吗？', '收货确认', {
    confirmButtonText: '确认收货',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await orderApi.updateStatus(order.id, { status: 3 })
      ElMessage.success('交易完成')
      fetchOrders()
    } catch (error) {
      ElMessage.error('操作失败')
    }
  })
}

const handleComment = (item) => {
  currentOrderItem.value = item
  commentForm.value = { rating: 5, content: '' }
  commentVisible.value = true
}

const submitComment = async () => {
  try {
    const payload = {
      productId: currentOrderItem.value.productId,
      orderItemId: currentOrderItem.value.id,
      content: commentForm.value.content,
      rating: commentForm.value.rating
    }

    const res = await commentApi.add(payload)
    if (res.data.code === 200) {
      ElMessage.success('评价成功')
      commentVisible.value = false
      fetchOrders()
    } else {
      ElMessage.error(res.data.msg || '评价失败')
    }
  } catch (e) {
    ElMessage.error('评价失败')
  }
}

onMounted(() => {
    const token = sessionStorage.getItem('userToken')
    if (token) {
        if (router.currentRoute.value.query.tab) {
            activeTab.value = router.currentRoute.value.query.tab
        }
        fetchOrders()
    } else {
        router.push('/login')
    }
})
</script>

<style scoped>
.order-list-page {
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

.order-container {
    background: white;
    border-radius: 8px;
    padding: 20px;
    min-height: 500px;
}

.order-item {
    border: 1px solid #eee;
    margin-bottom: 20px;
}

.order-header {
    background: #f5f5f5;
    padding: 10px 20px;
    display: flex;
    justify-content: space-between;
    color: #666;
    font-size: 14px;
}

.order-status {
    font-weight: bold;
    color: #ff5000;
}

.order-body {
    display: flex;
    padding: 20px;
}

.product-list {
    flex: 2;
    border-right: 1px solid #eee;
    padding-right: 20px;
}

.product-item {
    display: flex;
    align-items: center;
    margin-bottom: 10px;
}

.p-img {
    width: 60px;
    height: 60px;
    object-fit: cover;
    border: 1px solid #eee;
    margin-right: 10px;
}

.p-info {
    flex: 1;
}

.p-name {
    font-size: 14px;
    color: #333;
}

.p-action {
    margin-left: 20px;
    width: 80px;
    text-align: right;
}

.reviewed-text {
    font-size: 12px;
    color: #999;
}

.order-info {
    flex: 1;
    display: flex;
    justify-content: space-around;
    align-items: center;
    text-align: center;
}

.receiver-info {
    font-size: 12px;
    color: #666;
}

.amount-info .total-amount {
    font-weight: bold;
    font-size: 16px;
}

.amount-info .shipping-fee {
    font-size: 12px;
    color: #999;
}

.action-info {
    display: flex;
    flex-direction: column;
    gap: 5px;
}

.pagination-box {
    margin-top: 20px;
    display: flex;
    justify-content: center;
}
</style>
