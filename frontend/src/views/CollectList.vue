<template>
  <div class="collect-list-page">
    <PageHeader subtitle="我的收藏夹" />

    <!-- Main Content -->
    <div class="main-content" v-loading="loading">
      <div v-if="collectList.length === 0" class="empty-collect">
        <el-empty description="暂无收藏商品，快去逛逛吧～">
          <el-button type="primary" @click="$router.push('/')">去首页</el-button>
        </el-empty>
      </div>
      
      <div v-else class="collect-grid">
        <div v-for="item in collectList" :key="item.id" class="collect-item">
          <div class="img-box" @click="$router.push(`/product/${item.id}`)">
            <img :src="item.imageUrl" :alt="item.name" />
          </div>
          <div class="info-box">
            <div class="name" @click="$router.push(`/product/${item.id}`)">{{ item.name }}</div>
            <div class="price">¥{{ item.price }}</div>
            <div class="action">
              <el-button type="text" class="delete-btn" @click="handleRemove(item)">取消收藏</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { collectApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Shop } from '@element-plus/icons-vue'
import PageHeader from '../components/PageHeader.vue'

const collectList = ref([])
const loading = ref(false)

const fetchCollectList = async () => {
  loading.value = true
  try {
    const res = await collectApi.getList()
    if (res.data.code === 200) {
      collectList.value = res.data.data
    }
  } catch (err) {
    ElMessage.error('获取收藏列表失败')
  } finally {
    loading.value = false
  }
}

const handleRemove = (item) => {
  ElMessageBox.confirm('确定要取消收藏该商品吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await collectApi.delete(item.id)
      if (res.data.code === 200) {
        ElMessage.success('已取消收藏')
        fetchCollectList()
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('操作失败')
    }
  })
}

onMounted(() => {
  fetchCollectList()
})
</script>

<style scoped>
.collect-list-page {
  min-height: 100vh;
  background-color: #f5f7fa;
}
.header {
  background: white;
  padding: 20px 0;
  border-bottom: 2px solid #ff5000;
  margin-bottom: 20px;
}
.header-content {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
}
.logo {
  font-size: 28px;
  font-weight: bold;
  color: #ff5000;
  margin: 0;
  cursor: pointer;
  display: flex;
  align-items: center;
}
.page-title {
  margin-left: 20px;
  font-size: 20px;
  color: #333;
}
.main-content {
  width: 1200px;
  margin: 0 auto;
  padding-bottom: 50px;
}

.collect-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
}

.collect-item {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
  border: 1px solid #eee;
}
.collect-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
}

.img-box {
  width: 100%;
  height: 200px;
  overflow: hidden;
  cursor: pointer;
}
.img-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info-box {
  padding: 10px;
}
.name {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  cursor: pointer;
}
.name:hover {
  color: #ff5000;
}
.price {
  color: #ff5000;
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
}
.action {
  text-align: right;
  border-top: 1px solid #f0f0f0;
  padding-top: 5px;
}
.delete-btn {
  color: #999;
}
.delete-btn:hover {
  color: #ff5000;
}
</style>
