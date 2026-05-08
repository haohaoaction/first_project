<template>
  <div class="admin-layout">
    <el-container>
      <el-aside width="200px" class="admin-aside">
        <div class="admin-logo">
          <el-icon><Shop /></el-icon> 后台管理
        </div>
        <el-menu
          router
          :default-active="$route.path"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><Odometer /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <el-menu-item index="/admin/products">
            <el-icon><Goods /></el-icon>
            <span>商品管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/orders">
            <el-icon><List /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/merchants">
            <el-icon><User /></el-icon>
            <span>商家管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><Avatar /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-sub-menu index="/admin/analytics">
            <template #title>
              <el-icon><DataLine /></el-icon>
              <span>数据分析</span>
            </template>
            <el-menu-item index="/admin/analytics/buyer-preference">买家偏好分析</el-menu-item>
          </el-sub-menu>
          <el-menu-item @click="goHome">
            <el-icon><HomeFilled /></el-icon>
            <span>返回前台</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="admin-header">
          <div class="header-left">
            <!-- Breadcrumb could go here -->
          </div>
          <div class="header-right">
            <span>管理员: {{ user.username }}</span>
            <el-button type="text" @click="handleLogout">退出</el-button>
          </div>
        </el-header>
        <el-main>
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Shop, Odometer, Goods, List, HomeFilled, User, Avatar, DataLine } from '@element-plus/icons-vue'

const router = useRouter()
const user = ref(JSON.parse(sessionStorage.getItem('adminUser') || '{}'))

const goHome = () => {
  // Push to home route directly without triggering logout logic
  // Since we separated tokens, adminToken stays in sessionStorage
  router.push('/')
}

const handleLogout = () => {
  sessionStorage.removeItem('adminUser')
  sessionStorage.removeItem('adminToken')
  router.push('/login')
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}

.el-container {
  height: 100%;
}

.admin-aside {
  background-color: #304156;
  color: #bfcbd9;
}

.admin-logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-size: 20px;
  font-weight: bold;
  color: white;
  background-color: #2b2f3a;
}

.admin-header {
  background-color: white;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}
</style>
