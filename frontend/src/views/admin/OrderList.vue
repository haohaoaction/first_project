<template>
  <div class="order-list-container">
    <el-table :data="orders" style="width: 100%" v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" width="180" />
      <el-table-column label="买家" width="120">
         <template #default="scope">用户ID: {{ scope.row.userId }}</template>
      </el-table-column>
      <el-table-column prop="totalAmount" label="总金额" width="120">
        <template #default="scope">¥{{ scope.row.totalAmount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="下单时间" width="180">
          <template #default="scope">{{ new Date(scope.row.createdAt).toLocaleString() }}</template>
      </el-table-column>
      <el-table-column label="收货信息" show-overflow-tooltip>
          <template #default="scope">
              {{ scope.row.receiverName }} {{ scope.row.receiverPhone }} {{ scope.row.receiverAddress }}
          </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button v-if="scope.row.status === 1" size="small" type="success" @click="handleShip(scope.row)">发货</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '../../api'
import { ElMessage } from 'element-plus'

const orders = ref([])
const loading = ref(false)

const fetchOrders = async () => {
  loading.value = true
  try {
    const response = await adminApi.getOrders()
    if (response.data.code === 200) {
      orders.value = response.data.data
    }
  } catch (error) {
    ElMessage.error('获取订单列表失败')
  } finally {
    loading.value = false
  }
}

const handleShip = async (row) => {
  try {
    await adminApi.shipOrder(row.id)
    ElMessage.success('发货成功')
    fetchOrders()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const getStatusText = (status) => {
  const map = { 0: '待付款', 1: '待发货', 2: '已发货', 3: '已完成', 4: '已取消' }
  return map[status] || '未知'
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'danger', 2: 'primary', 3: 'success', 4: 'info' }
  return map[status] || ''
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order-list-container {
  padding: 20px;
}
</style>
