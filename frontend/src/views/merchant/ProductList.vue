<template>
  <div class="product-list">
    <div class="filter-container">
      <el-input v-model="filter.name" placeholder="商品名称" style="width: 200px;" class="filter-item" @keyup.enter="fetchData" />
      <el-select v-model="filter.status" placeholder="状态" clearable style="width: 120px" class="filter-item" @change="fetchData">
        <el-option label="上架" :value="1" />
        <el-option label="下架" :value="0" />
      </el-select>
      <el-button class="filter-item" type="primary" :icon="Search" @click="fetchData">
        搜索
      </el-button>
      <el-button class="filter-item" style="margin-left: 10px;" type="primary" :icon="Plus" @click="handleCreate">
        发布商品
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
      <el-table-column label="ID" prop="id" sortable="custom" align="center" width="80" />
      <el-table-column label="商品名称" min-width="150px">
        <template #default="{row}">
          <span>{{ row.name }}</span>
        </template>
      </el-table-column>
      <el-table-column label="图片" width="100px" align="center">
        <template #default="{row}">
           <el-image 
             style="width: 50px; height: 50px"
             :src="row.imageUrl" 
             :preview-src-list="[row.imageUrl]"
             fit="cover"
           />
        </template>
      </el-table-column>
      <el-table-column label="价格" width="110px" align="center">
        <template #default="{row}">
          <span>¥{{ row.price }}</span>
        </template>
      </el-table-column>
      <el-table-column label="库存" width="110px" align="center">
        <template #default="{row}">
          <span>{{ row.stock }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" class-name="status-col" width="100">
        <template #default="{row}">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="160px" align="center">
        <template #default="{row}">
          <span>{{ formatDate(row.createdAt) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="230" class-name="small-padding fixed-width">
        <template #default="{row}">
          <el-button type="primary" size="small" @click="handleUpdate(row)">
            编辑
          </el-button>
          <el-button v-if="row.status!=1" size="small" type="success" @click="handleModifyStatus(row, 1)">
            上架
          </el-button>
          <el-button v-if="row.status!=0" size="small" type="warning" @click="handleModifyStatus(row, 0)">
            下架
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="listQuery.page"
        v-model:page-size="listQuery.limit"
        :page-sizes="[10, 20, 30, 50]"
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
import { useRouter } from 'vue-router'
import { Search, Plus } from '@element-plus/icons-vue'
import { merchantApi } from '../../api'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

const list = ref(null)
const total = ref(0)
const listLoading = ref(true)
const listQuery = reactive({
  page: 1,
  limit: 20
})
const filter = reactive({
  name: undefined,
  status: undefined
})

const fetchData = async () => {
  listLoading.value = true
  try {
    const response = await merchantApi.getGoodsList({
      page: listQuery.page,
      size: listQuery.limit,
      name: filter.name,
      status: filter.status
    })

    if (response.data.code === 200) {
        list.value = response.data.data.list
        total.value = response.data.data.total
    } else {
        ElMessage.error(response.data.msg || '获取列表失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('请求失败')
  } finally {
    listLoading.value = false
  }
}

const handleSizeChange = (val) => {
  listQuery.limit = val
  fetchData()
}

const handleCurrentChange = (val) => {
  listQuery.page = val
  fetchData()
}

const handleModifyStatus = async (row, status) => {
  try {
    const response = await merchantApi.updateGoodsStatus(row.id)
    if (response.data.code === 200) {
        ElMessage.success('操作成功')
        row.status = status
    } else {
        ElMessage.error(response.data.msg || '操作失败')
    }
  } catch (error) {
      ElMessage.error('操作失败')
  }
}

const handleCreate = () => {
  router.push('/merchant/product/add')
}

const handleUpdate = (row) => {
  router.push(`/merchant/product/edit/${row.id}`)
}

const formatDate = (dateStr) => {
    if (!dateStr) return ''
    return new Date(dateStr).toLocaleString()
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.product-list {
    padding: 20px;
    background: #fff;
    min-height: calc(100vh - 100px);
}
.filter-container {
  padding-bottom: 10px;
  display: flex;
  gap: 10px;
}
.pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
}
</style>
