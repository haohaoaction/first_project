<template>
  <div class="page-header">
    <div class="header-content">
      <h1 class="logo" @click="$router.push('/')">
        <el-icon class="logo-icon"><Shop /></el-icon>
        Global Shop <span v-if="subtitle" class="sub-title">{{ subtitle }}</span>
      </h1>
      <div class="header-right">
        <slot name="right"></slot>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Shop } from '@element-plus/icons-vue'

defineProps({
  subtitle: {
    type: String,
    default: ''
  }
})
</script>

<style scoped>
.page-header {
  background: white;
  padding: 20px 0;
  border-bottom: 2px solid #ff5000;
}

.header-content {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  font-size: 28px;
  font-weight: bold;
  color: #ff5000;
  display: flex;
  align-items: center;
  cursor: pointer;
  margin: 0;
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

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}
</style>
