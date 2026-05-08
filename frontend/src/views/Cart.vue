<template>
  <div class="cart-page">
    <PageHeader subtitle="购物车" />

    <div class="main-content">
      <div class="cart-container">
        <!-- Cart Header -->
        <div class="cart-header">
          <div class="col-check">
            <el-checkbox v-model="allChecked" @change="handleAllCheck" :indeterminate="isIndeterminate">全选</el-checkbox>
          </div>
          <div class="col-img">&nbsp;</div>
          <div class="col-name">商品信息</div>
          <div class="col-price">单价</div>
          <div class="col-num">数量</div>
          <div class="col-total">金额</div>
          <div class="col-action">操作</div>
        </div>

        <!-- Cart List -->
        <div v-if="loading" class="loading-box">
          <el-skeleton :rows="3" animated />
        </div>
        <div v-else-if="cartList.length === 0" class="empty-cart">
          <el-empty description="购物车还是空的，快去逛逛吧~">
            <el-button type="primary" @click="$router.push('/')">去逛逛</el-button>
          </el-empty>
        </div>
        <div v-else class="cart-list">
          <div v-for="item in cartList" :key="item.id" class="cart-item" :class="{ 'is-checked': item.checked }">
            <div class="col-check">
              <el-checkbox v-model="item.checked" @change="updateCheckState"></el-checkbox>
            </div>
            <div class="col-img">
              <img v-if="item.product" :src="item.product.imageUrl" :alt="item.product.name" />
              <div v-else class="p-img-placeholder">商品已下架</div>
            </div>
            <div class="col-name">
              <div class="p-name">{{ item.product ? item.product.name : '商品已下架' }}</div>
              <div class="p-sku">默认规格</div>
            </div>
            <div class="col-price">{{ item.product ? (currencyStore.symbol + (item.product.price * currencyStore.rate).toFixed(2)) : '--' }}</div>
            <div class="col-num">
              <el-input-number
                v-if="item.product"
                v-model="item.quantity"
                :min="1"
                :max="item.product.stock"
                size="small"
                @change="(val) => handleQuantityChange(item, val)"
              />
              <span v-else>--</span>
            </div>
            <div class="col-total">{{ item.product ? (currencyStore.symbol + (item.product.price * item.quantity * currencyStore.rate).toFixed(2)) : '--' }}</div>
            <div class="col-action">
              <span class="del-btn" @click="handleDelete(item)">删除</span>
            </div>
          </div>
        </div>

        <!-- Cart Footer -->
        <div class="cart-footer" v-if="cartList.length > 0">
          <div class="footer-left">
            <el-checkbox v-model="allChecked" @change="handleAllCheck" :indeterminate="isIndeterminate">全选</el-checkbox>
            <span class="del-batch" @click="batchDelete">删除选中商品</span>
          </div>
          <div class="footer-right">
            <span class="selected-count">已选商品 <em>{{ selectedCount }}</em> 件</span>
            <span class="total-price">合计（不含运费）：<em>{{ currencyStore.symbol }}{{ (totalPrice * currencyStore.rate).toFixed(2) }}</em></span>
            <button class="checkout-btn" :class="{ disabled: selectedCount === 0 }" @click="handleCheckout">
              结 算
            </button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- Checkout Dialog -->
    <el-dialog
      v-model="checkoutVisible"
      title="确认订单"
      width="600px"
      @open="fetchAddresses"
    >
      <div v-if="addressList.length === 0" class="no-address">
        <el-empty description="暂无收货地址，请先添加地址">
          <el-button type="primary" @click="$router.push('/address')">添加地址</el-button>
        </el-empty>
      </div>
      <div v-else class="checkout-form">
        <el-form label-width="100px">
          <el-form-item label="选择收货地址">
            <el-select v-model="selectedAddressId" placeholder="请选择收货地址" style="width: 100%">
              <el-option
                v-for="item in addressList"
                :key="item.id"
                :label="`${item.receiverName} - ${item.phone}`"
                :value="item.id"
              >
                <div class="address-option">
                  <span class="name">{{ item.receiverName }}</span>
                  <span class="phone">{{ item.phone }}</span>
                  <el-tag v-if="item.isDefault === 1" size="small" type="success" effect="plain" style="margin-left: 10px">默认</el-tag>
                  <span class="detail">{{ item.address }}</span>
                </div>
              </el-option>
            </el-select>
            <div class="manage-link">
              <el-button link type="primary" @click="$router.push('/address')">管理地址</el-button>
            </div>
          </el-form-item>
          
          <div v-if="currentAddress" class="selected-address-info">
            <div class="info-row">
              <span class="label">收货人：</span>
              <span class="value">{{ currentAddress.receiverName }}</span>
            </div>
            <div class="info-row">
              <span class="label">联系电话：</span>
              <span class="value">{{ currentAddress.phone }}</span>
            </div>
            <div class="info-row">
              <span class="label">收货地址：</span>
              <span class="value">{{ currentAddress.address }}</span>
            </div>
          </div>
        </el-form>
      </div>
      
      <div class="order-summary">
          <p>共 <span class="highlight">{{ selectedCount }}</span> 件商品，总计：<span class="price">{{ currencyStore.symbol }}{{ (totalPrice * currencyStore.rate).toFixed(2) }}</span></p>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="checkoutVisible = false">取消</el-button>
          <el-button type="primary" @click="submitOrder" :loading="submitting" :disabled="!selectedAddressId">
            提交订单
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { cartApi, addressApi, orderApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Shop } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import PageHeader from '../components/PageHeader.vue'
import { useCurrencyStore } from '../stores/currency'

const router = useRouter()
const currencyStore = useCurrencyStore()
const cartList = ref([])
const loading = ref(false)
const allChecked = ref(false)
const checkoutVisible = ref(false)
const submitting = ref(false)

// Address related
const addressList = ref([])
const selectedAddressId = ref(null)

const currentAddress = computed(() => {
  return addressList.value.find(item => item.id === selectedAddressId.value)
})

const fetchAddresses = async () => {
  try {
    const res = await addressApi.getList()
    if (res.data.code === 200) {
      addressList.value = res.data.data
      // Select default if available
      if (addressList.value.length > 0) {
        const defaultAddr = addressList.value.find(a => a.isDefault === 1)
        if (defaultAddr) {
          selectedAddressId.value = defaultAddr.id
        } else {
          selectedAddressId.value = addressList.value[0].id
        }
      }
    }
  } catch (err) {
    console.error('Fetch address failed', err)
  }
}

const isIndeterminate = computed(() => {
  const validItems = cartList.value.filter(item => item.product)
  const checkedCount = validItems.filter(item => item.checked).length
  return checkedCount > 0 && checkedCount < validItems.length
})

const selectedCount = computed(() => {
  return cartList.value.filter(item => item.checked && item.product).length
})

const totalPrice = computed(() => {
  return cartList.value
    .filter(item => item.checked && item.product)
    .reduce((total, item) => total + item.product.price * item.quantity, 0)
})

const fetchCart = async () => {
  loading.value = true
  try {
    const response = await cartApi.getList()
    if (response.data.code === 200) {
      cartList.value = response.data.data.map(item => ({
        ...item,
        checked: false
      }))
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取购物车失败')
  } finally {
    loading.value = false
  }
}

const handleQuantityChange = async (item, val) => {
  try {
    await cartApi.update(item.id, { quantity: val })
  } catch (error) {
    ElMessage.error('更新数量失败')
    item.quantity = 1 // Revert or handle error
  }
}

const handleDelete = (item) => {
  ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await cartApi.remove(item.id)
      ElMessage.success('删除成功')
      fetchCart()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleAllCheck = (val) => {
  cartList.value.forEach(item => {
    if (item.product) item.checked = val
  })
}

const updateCheckState = () => {
  const validItems = cartList.value.filter(item => item.product)
  const checkedCount = validItems.filter(item => item.checked).length
  allChecked.value = validItems.length > 0 && checkedCount === validItems.length
}

const batchDelete = () => {
    const selectedIds = cartList.value.filter(item => item.checked).map(item => item.id)
    if (selectedIds.length === 0) {
      ElMessage.warning('请先选择要删除的商品')
      return
    }

    ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.length} 个商品吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      try {
        const res = await cartApi.batchDelete(selectedIds)
        if (res.data.code === 200) {
           ElMessage.success('批量删除成功')
           fetchCart()
        } else {
           ElMessage.error(res.data.msg || '批量删除失败')
        }
      } catch (error) {
        ElMessage.error('批量删除请求失败')
      }
    }).catch(() => {})
}

const handleCheckout = () => {
    if (selectedCount.value === 0) return
    checkoutVisible.value = true
    // Address loading happens on @open event
}

const submitOrder = async () => {
    if (!selectedAddressId.value) {
        ElMessage.warning('请选择收货地址')
        return
    }
    
    submitting.value = true
    try {
        const response = await orderApi.createFromCart({
            addressId: selectedAddressId.value,
            currency: currencyStore.currentCurrency,
            exchangeRate: currencyStore.rate
        })
        if (response.data.code === 200) {
            ElMessage.success('下单成功！')
            checkoutVisible.value = false
            // Refresh cart (items should be removed)
            fetchCart()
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
    const token = sessionStorage.getItem('userToken')
    if (token) {
        fetchCart()
    } else {
        router.push('/login')
    }
})
</script>

<style scoped>
.cart-page {
  min-height: 100vh;
  background-color: #f0f2f5;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
  padding-bottom: 50px;
}

.checkout-form {
  margin-bottom: 20px;
}

.address-option {
  display: flex;
  align-items: center;
  width: 100%;
}
.address-option .name {
  font-weight: bold;
  margin-right: 10px;
}
.address-option .phone {
  margin-right: 10px;
  color: #666;
}
.address-option .detail {
  color: #999;
  margin-left: 10px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.selected-address-info {
  background-color: #f9f9f9;
  padding: 15px;
  border-radius: 4px;
  margin-top: 10px;
  border: 1px solid #eee;
}
.info-row {
  margin-bottom: 8px;
  display: flex;
}
.info-row:last-child {
  margin-bottom: 0;
}
.info-row .label {
  color: #666;
  width: 80px;
}
.info-row .value {
  color: #333;
  font-weight: 500;
  flex: 1;
}

.manage-link {
  text-align: right;
  margin-top: 5px;
}

.no-address {
  padding: 20px 0;
  text-align: center;
}

.highlight {
  color: #ff5000;
  font-weight: bold;
  font-size: 18px;
  margin: 0 4px;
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

.sub-title {
    font-size: 20px;
    color: #333;
    margin-left: 20px;
    font-weight: normal;
}

.main-content {
    width: 1200px;
    margin: 20px auto;
}

.cart-container {
    background: white;
    border-radius: 8px;
    padding: 20px;
    min-height: 400px;
}

/* Columns */
.col-check { width: 100px; padding-left: 20px; }
.col-img { width: 100px; }
.col-name { width: 350px; }
.col-price { width: 150px; }
.col-num { width: 150px; }
.col-total { width: 150px; font-weight: bold; color: #ff5000; }
.col-action { width: 100px; }

.cart-header {
    display: flex;
    height: 50px;
    line-height: 50px;
    background: #f9f9f9;
    border: 1px solid #e8e8e8;
    color: #3c3c3c;
    margin-bottom: 20px;
}

.cart-item {
    display: flex;
    align-items: center;
    border: 1px solid #eee;
    padding: 20px 0;
    margin-bottom: 15px;
    background: #fff;
}

.cart-item.is-checked {
    background: #fff8f4;
    border-color: #ff5000;
}

.col-img img {
    width: 80px;
    height: 80px;
    object-fit: cover;
    border: 1px solid #eee;
}

.p-name {
    font-size: 14px;
    color: #3c3c3c;
    line-height: 20px;
    margin-bottom: 5px;
}

.p-sku {
    color: #9c9c9c;
    font-size: 12px;
}

.del-btn {
    cursor: pointer;
    color: #666;
}

.del-btn:hover {
    color: #ff5000;
    text-decoration: underline;
}

.p-img-placeholder {
    width: 80px;
    height: 80px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f5f5;
    border: 1px solid #eee;
    font-size: 12px;
    color: #999;
}

/* Footer */
.cart-footer {
    position: sticky;
    bottom: 0;
    background: #e5e5e5;
    height: 50px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 20px;
}

.footer-left {
    padding-left: 20px;
    display: flex;
    align-items: center;
    gap: 20px;
}

.del-batch {
    cursor: pointer;
    margin-left: 20px;
}

.footer-right {
    display: flex;
    align-items: center;
}

.selected-count {
    margin-right: 20px;
}

.selected-count em {
    color: #ff5000;
    font-style: normal;
    font-weight: bold;
    margin: 0 5px;
}

.total-price {
    margin-right: 20px;
}

.total-price em {
    color: #ff5000;
    font-size: 20px;
    font-style: normal;
    font-weight: bold;
}

.checkout-btn {
    width: 120px;
    height: 50px;
    background: #ff5000;
    color: white;
    border: none;
    font-size: 18px;
    cursor: pointer;
}

.checkout-btn.disabled {
    background: #ccc;
    cursor: not-allowed;
}

.order-summary {
    text-align: right;
    margin-top: 20px;
    font-size: 16px;
}

.order-summary .price {
    color: #ff5000;
    font-weight: bold;
    font-size: 20px;
}
</style>
