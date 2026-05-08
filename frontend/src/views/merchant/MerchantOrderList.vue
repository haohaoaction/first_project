<template>
  <div class="order-list">
    <div class="filter-container">
      <el-select v-model="filter.status" placeholder="订单状态" clearable style="width: 150px" class="filter-item" @change="fetchData">
        <el-option label="待付款" :value="0" />
        <el-option label="待发货" :value="1" />
        <el-option label="待收货" :value="2" />
        <el-option label="已完成" :value="3" />
        <el-option label="已取消" :value="4" />
      </el-select>
      <el-button class="filter-item" type="primary" :icon="Search" @click="fetchData">
        刷新
      </el-button>
    </div>

    <el-table
      v-loading="listLoading"
      :data="list"
      border
      fit
      highlight-current-row
      style="width: 100%;"
    >
      <el-table-column label="订单号" prop="orderNo" width="180" align="center" />
      <el-table-column label="商品信息" min-width="200">
        <template #default="{row}">
           <div v-for="item in row.items" :key="item.id" class="order-item">
              <el-image :src="item.productImage" style="width: 40px; height: 40px; margin-right: 10px;" />
              <div>
                  <div>{{ item.productName }}</div>
                  <div style="color: #999;">x {{ item.quantity }}</div>
              </div>
           </div>
        </template>
      </el-table-column>
      <el-table-column label="总金额" width="100" align="center">
        <template #default="{row}">
          ¥{{ row.totalAmount }}
        </template>
      </el-table-column>
      <el-table-column label="收货人" width="120" align="center">
        <template #default="{row}">
          <div>{{ row.receiverName }}</div>
          <div>{{ row.receiverPhone }}</div>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template #default="{row}">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="160" align="center">
        <template #default="{row}">
          {{ formatDate(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="120" class-name="small-padding fixed-width">
        <template #default="{row}">
          <el-button
            v-if="row.status === 1"
            type="primary"
            size="small"
            @click="handleShip(row)"
          >
            发货
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { merchantApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const list = ref([])
const listLoading = ref(true)
const filter = reactive({
  status: undefined
})

// Pagination
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const getStatusText = (status) => {
    const map = {
        0: '待付款',
        1: '待发货',
        2: '待收货',
        3: '已完成',
        4: '已取消'
    }
    return map[status] || '未知'
}

const getStatusType = (status) => {
    const map = {
        0: 'warning',
        1: 'danger',
        2: 'primary',
        3: 'success',
        4: 'info'
    }
    return map[status] || 'info'
}

const formatDate = (dateStr) => {
    if (!dateStr) return ''
    return new Date(dateStr).toLocaleString()
}

const fetchData = async () => {
  listLoading.value = true
  try {
    const response = await merchantApi.getOrderList({
      status: filter.status,
      page: currentPage.value,
      size: pageSize.value
    })

    if (response.data.code === 200) {
        const data = response.data.data
        // Check if paginated response
        if (data.list) {
          list.value = data.list
          total.value = data.total
        } else {
          list.value = data
          total.value = data.length
        }
    } else {
        ElMessage.error(response.data.msg || '获取订单失败')
    }
  } catch (error) {
    ElMessage.error('请求失败')
  } finally {
    listLoading.value = false
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchData()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchData()
}

const handleShip = (row) => {
    ElMessageBox.confirm('确认发货吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(async () => {
        try {
            const response = await merchantApi.shipOrder(row.id)
            if (response.data.code === 200) {
                ElMessage.success('发货成功')
                fetchData()
            } else {
                ElMessage.error(response.data.msg || '发货失败')
            }
        } catch (e) {
            ElMessage.error('操作失败')
        }
    })
}

onMounted(() => {
    fetchData()
})
</script>

<style scoped>
.order-list {
    padding: 20px;
    background: #fff;
    min-height: calc(100vh - 100px);
}
.filter-container {
  padding-bottom: 20px;
  display: flex;
  gap: 10px;
}
.order-item {
    display: flex;
    align-items: center;
    margin-bottom: 5px;
}
.pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
}
</style>
