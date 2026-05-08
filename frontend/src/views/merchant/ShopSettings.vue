<template>
  <div class="shop-settings">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>店铺设置</span>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" v-loading="loading">
        <el-form-item label="店铺名称" prop="shopName">
          <el-input v-model="form.shopName" placeholder="请输入店铺名称" />
          <div class="tip">修改店铺名称后，所有商品的店铺信息将同步更新</div>
        </el-form-item>
        
        <el-form-item label="店铺Logo" prop="shopLogo">
           <el-upload
            class="avatar-uploader"
            action="http://localhost:8080/api/upload/avatar"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
          >
            <img v-if="form.shopLogo" :src="form.shopLogo" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item label="当前状态">
            <el-tag :type="form.status === 1 ? 'success' : 'info'">
                {{ form.status === 1 ? '营业中' : '休息中/待审核' }}
            </el-tag>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm(formRef)">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { merchantApi } from '../../api'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  shopName: '',
  shopLogo: '',
  status: 1
})

const rules = reactive({
  shopName: [
    { required: true, message: '请输入店铺名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ]
})

const fetchShopInfo = async () => {
    loading.value = true
    try {
        const response = await merchantApi.getShopInfo()
        if (response.data.code === 200) {
            const data = response.data.data
            form.shopName = data.shopName
            form.shopLogo = data.shopLogo
            form.status = data.status
        }
    } catch (e) {
        ElMessage.error('获取店铺信息失败')
    } finally {
        loading.value = false
    }
}

const handleAvatarSuccess = (response, uploadFile) => {
  if (response.code === 200) {
      form.shopLogo = response.data
  } else {
      ElMessage.error('上传失败')
  }
}

const beforeAvatarUpload = (rawFile) => {
  if (rawFile.size / 1024 / 1024 > 2) {
    ElMessage.error('Avatar picture must not exceed 2MB!')
    return false
  }
  return true
}

const submitForm = async (formEl) => {
  if (!formEl) return
  await formEl.validate(async (valid, fields) => {
    if (valid) {
      try {
        const response = await merchantApi.updateShop({
            shopName: form.shopName,
            shopLogo: form.shopLogo
        })

        if (response.data.code === 200) {
            ElMessage.success('更新成功')
        } else {
            ElMessage.error(response.data.msg || '操作失败')
        }
      } catch (e) {
          ElMessage.error('请求失败')
      }
    }
  })
}

onMounted(() => {
    fetchShopInfo()
})
</script>

<style scoped>
.shop-settings {
    padding: 20px;
}
.tip {
    font-size: 12px;
    color: #999;
    margin-top: 5px;
}
.avatar-uploader .avatar {
  width: 100px;
  height: 100px;
  display: block;
  border-radius: 50%;
}
.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}
.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}
.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  text-align: center;
}
</style>
