<template>
  <div class="merchant-layout">
    <el-container>
      <el-aside width="200px" class="merchant-aside">
        <div class="merchant-logo">
          <el-icon><Shop /></el-icon> 商家中心
        </div>
        <el-menu
          router
          :default-active="$route.path"
          background-color="#545c64"
          text-color="#fff"
          active-text-color="#ffd04b"
        >
          <el-menu-item index="/merchant">
            <el-icon><Goods /></el-icon>
            <span>商品列表</span>
          </el-menu-item>
          <el-menu-item index="/merchant/product/add">
            <el-icon><Plus /></el-icon>
            <span>发布商品</span>
          </el-menu-item>
          <el-menu-item index="/merchant/orders">
            <el-icon><List /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="/merchant/shop">
            <el-icon><Setting /></el-icon>
            <span>店铺设置</span>
          </el-menu-item>
          <el-sub-menu index="/merchant/analytics">
            <template #title>
              <el-icon><DataLine /></el-icon>
              <span>数据分析</span>
            </template>
            <el-menu-item index="/merchant/analytics/preference">本店商品偏好</el-menu-item>
          </el-sub-menu>
          <el-menu-item @click="goHome">
            <el-icon><HomeFilled /></el-icon>
            <span>返回首页</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="merchant-header">
          <div class="header-left">
             <el-breadcrumb separator="/">
                <el-breadcrumb-item :to="{ path: '/merchant' }">商家中心</el-breadcrumb-item>
                <el-breadcrumb-item>{{ currentRouteName }}</el-breadcrumb-item>
             </el-breadcrumb>
          </div>
          <div class="header-right">
            <span>商家: {{ user.nickname || user.username }}</span>
            <el-button type="text" @click="handleLogout">退出登录</el-button>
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
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Shop, Goods, Plus, HomeFilled, List, Setting, DataLine } from '@element-plus/icons-vue'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const user = computed(() => userStore.userInfo)

const currentRouteName = computed(() => {
    switch(route.name) {
        case 'MerchantDashboard': return '商品列表';
        case 'MerchantProductList': return '商品列表';
        case 'MerchantProductAdd': return '发布商品';
        case 'MerchantProductEdit': return '编辑商品';
        case 'MerchantShopSettings': return '店铺设置';
        default: return '';
    }
})

const goHome = () => {
  router.push('/')
}

const handleLogout = () => {
  userStore.clearUserInfo()
  router.push('/login')
}
</script>

<style scoped>
.merchant-layout {
  height: 100vh;
}

.el-container {
  height: 100%;
}

.merchant-aside {
  background-color: #545c64;
  color: #fff;
}

.merchant-logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-size: 20px;
  font-weight: bold;
  color: white;
  background-color: #434a50;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.merchant-header {
  background-color: white;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 60px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.el-main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
