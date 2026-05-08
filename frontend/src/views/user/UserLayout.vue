<template>
  <div class="user-center-layout">
    <!-- Header -->
    <div class="header">
      <div class="header-content">
        <h1 class="logo" @click="$router.push('/')">
          <el-icon class="logo-icon"><Shop /></el-icon>
          Global Shop
        </h1>
        <div class="header-right">
          <LangSwitch class="lang-switch" />
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              <el-avatar :size="32" :src="user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
              <span class="username">{{ user.nickname || user.username }}</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">{{ t('common.profile') }}</el-dropdown-item>
                <el-dropdown-item command="logout">{{ t('common.logout') }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>

    <!-- Main Container -->
    <div class="main-container">
      <!-- Sidebar -->
      <div class="sidebar">
        <div class="menu-title">我的淘宝</div>
        <ul class="menu-list">
          <li :class="{ active: currentPath === '/user/info' }" @click="$router.push('/user/info')">
            <el-icon><User /></el-icon> 个人信息
          </li>
          <li :class="{ active: currentPath === '/user/orders' }" @click="$router.push('/user/orders')">
            <el-icon><List /></el-icon> 我的订单
          </li>
          <li :class="{ active: currentPath === '/user/address' }" @click="$router.push('/user/address')">
            <el-icon><Location /></el-icon> 收货地址
          </li>
          <li :class="{ active: currentPath === '/user/collect' }" @click="$router.push('/user/collect')">
            <el-icon><Star /></el-icon> 我的收藏
          </li>
        </ul>
      </div>

      <!-- Content Area -->
      <div class="content-area">
        <router-view></router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Shop, User, List, Location, Star } from '@element-plus/icons-vue'
import { useUserStore } from '../../stores/user'
import LangSwitch from '../../components/LangSwitch.vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const user = computed(() => userStore.userInfo)

const currentPath = computed(() => route.path)

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.user-center-layout {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  background: white;
  padding: 15px 0;
  border-bottom: 2px solid #ff5000;
  margin-bottom: 20px;
}

.header-content {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  color: #ff5000;
  cursor: pointer;
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  gap: 20px;
  align-items: center;
  font-size: 14px;
}

.home-link, .logout {
  cursor: pointer;
}
.home-link:hover, .logout:hover {
  color: #ff5000;
}

.main-container {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  gap: 20px;
  padding-bottom: 50px;
}

.sidebar {
  width: 200px;
  background: white;
  border-radius: 4px;
  padding: 20px 0;
  align-self: flex-start;
}

.menu-title {
  font-size: 16px;
  font-weight: bold;
  padding: 0 20px 15px;
  border-bottom: 1px solid #eee;
  margin-bottom: 10px;
}

.menu-list li {
  padding: 12px 20px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  color: #333;
  transition: all 0.3s;
}

.menu-list li:hover {
  background-color: #fff0e6;
  color: #ff5000;
}

.menu-list li.active {
  background-color: #ff5000;
  color: white;
}

.content-area {
  flex: 1;
  background: white;
  border-radius: 4px;
  min-height: 600px;
  padding: 20px;
}
</style>
