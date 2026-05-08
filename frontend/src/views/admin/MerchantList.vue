<template>
  <div class="merchant-list">
    <div class="filter-container">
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
      <el-table-column label="ID" prop="id" width="80" align="center" />
      <el-table-column label="用户名" prop="username" align="center" />
      <el-table-column label="店铺名称" align="center">
        <template #default="{row}">
          {{ row.nickname || row.username }}
        </template>
      </el-table-column>
      <el-table-column label="联系方式" prop="phone" align="center" />
      <el-table-column label="邮箱" prop="email" align="center" />
      <el-table-column label="状态" align="center">
        <template #default="{row}">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" width="160" align="center">
        <template #default="{row}">
          {{ formatDate(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="200" class-name="small-padding fixed-width">
        <template #default="{row}">
          <el-button 
            v-if="row.status === 0" 
            type="success" 
            size="small" 
            @click="handleAudit(row, 1)"
          >
            通过
          </el-button>
          <el-button 
            v-if="row.status === 0" 
            type="danger" 
            size="small" 
            @click="handleAudit(row, 2)"
          >
            驳回
          </el-button>
          <el-button 
            v-if="row.status === 1" 
            type="warning" 
            size="small" 
            @click="handleAudit(row, 2)"
          >
            禁用
          </el-button>
          <el-button 
            v-if="row.status === 2" 
            type="success" 
            size="small" 
            @click="handleAudit(row, 1)"
          >
            解禁
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { adminApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const listLoading = ref(true)
const adminToken = sessionStorage.getItem('adminToken')

const getStatusText = (status) => {
    const map = {
        0: '待审核',
        1: '正常',
        2: '已禁用/驳回'
    }
    return map[status] || '未知'
}

const getStatusType = (status) => {
    const map = {
        0: 'warning',
        1: 'success',
        2: 'danger'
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
    const response = await adminApi.getMerchants()

    if (response.data.code === 200) {
        list.value = response.data.data
    } else {
        ElMessage.error(response.data.msg || '获取商家列表失败')
    }
  } catch (error) {
    ElMessage.error('请求失败')
  } finally {
    listLoading.value = false
  }
}

const handleAudit = (row, status) => {
    const actionText = status === 1 ? (row.status === 2 ? '解禁' : '通过') : (row.status === 1 ? '禁用' : '驳回')
    
    ElMessageBox.confirm(`确认${actionText}该商家吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: status === 1 ? 'success' : 'warning'
    }).then(async () => {
        try {
            const response = await adminApi.auditMerchant(row.id, { status: status })
            if (response.data.code === 200) {
                ElMessage.success('操作成功')
                fetchData()
            } else {
                ElMessage.error(response.data.msg || '操作失败')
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
.merchant-list {
    padding: 20px;
    background: #fff;
    min-height: calc(100vh - 100px);
}
.filter-container {
  padding-bottom: 20px;
  display: flex;
  gap: 10px;
}
</style>
