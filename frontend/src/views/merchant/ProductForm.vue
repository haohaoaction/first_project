<template>
  <div class="product-form-container">
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span>{{ isEdit ? '编辑商品' : '发布商品' }}</span>
      </div>
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="margin-top: 20px;">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类">
            <el-option
              v-for="item in categories"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="商品价格" prop="price">
          <el-input-number v-model="form.price" :precision="2" :step="0.1" :min="0" />
        </el-form-item>

        <el-form-item label="库存数量" prop="stock">
          <el-input-number v-model="form.stock" :min="0" :step="1" />
        </el-form-item>

        <el-form-item label="商品主图" prop="imageUrl">
          <el-upload
            class="avatar-uploader"
            action="http://localhost:8080/api/upload/avatar"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
          >
            <img v-if="form.imageUrl" :src="form.imageUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="el-upload__tip">只能上传jpg/png文件，且不超过2MB</div>
        </el-form-item>

        <el-form-item label="商品描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入商品详细描述" />
        </el-form-item>

        <el-form-item label="默认状态" prop="status" v-if="!isEdit">
           <el-switch v-model="form.status" active-text="上架" inactive-text="下架" :active-value="1" :inactive-value="0" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm(formRef)">{{ isEdit ? '保存修改' : '立即发布' }}</el-button>
          <el-button @click="resetForm(formRef)">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import { productApi, merchantApi } from '../../api'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref(null)
const isEdit = ref(false)
const categories = ref([])

const form = reactive({
  id: undefined,
  name: '',
  categoryId: undefined,
  price: 0,
  stock: 0,
  imageUrl: '',
  description: '',
  status: 1
})

const rules = reactive({
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  imageUrl: [{ required: true, message: '请上传商品图片', trigger: 'change' }]
})

const fetchCategories = async () => {
  // Mock categories or fetch from API
  // Assuming we have a public category API
  try {
      // Temporary hardcode for demo or fetch
      categories.value = [
          { id: 1, name: '电子产品' },
          { id: 2, name: '时尚服饰' },
          { id: 3, name: '家居生活' },
          { id: 4, name: '美妆护肤' },
          { id: 5, name: '食品饮料' }
      ]
  } catch (e) {}
}

const fetchProduct = async (id) => {
    try {
        const response = await productApi.getDetail(id)
        if (response.data.code === 200) {
            const data = response.data.data
            Object.assign(form, data)
        }
    } catch (e) {
        ElMessage.error('获取商品详情失败')
    }
}

const handleAvatarSuccess = (response, uploadFile) => {
  if (response.code === 200) {
      form.imageUrl = response.data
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
        const response = isEdit.value
            ? await merchantApi.updateGoods(form)
            : await merchantApi.addGoods(form)

        if (response.data.code === 200) {
            ElMessage.success(isEdit.value ? '更新成功' : '发布成功')
            router.push('/merchant/products')
        } else {
            ElMessage.error(response.data.msg || '操作失败')
        }
      } catch (e) {
          ElMessage.error('请求失败')
      }
    }
  })
}

const resetForm = (formEl) => {
  if (!formEl) return
  formEl.resetFields()
}

onMounted(async () => {
    await fetchCategories()
    if (route.params.id) {
        isEdit.value = true
        await fetchProduct(route.params.id)
    }
})
</script>

<style scoped>
.product-form-container {
    padding: 20px;
}
.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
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
  width: 178px;
  height: 178px;
  text-align: center;
}
</style>
