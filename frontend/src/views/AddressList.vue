<template>
  <div class="address-manage">
    <PageHeader subtitle="收货地址管理" />

    <!-- Main Content -->
    <div class="main-content">
      <el-card class="box-card">
        <template #header>
          <div class="card-header">
            <span>我的收货地址</span>
            <el-button type="primary" @click="showAddDialog">新增地址</el-button>
          </div>
        </template>
        
        <el-table :data="addressList" stripe style="width: 100%" v-loading="loading">
          <el-table-column prop="receiverName" label="收货人" width="120" />
          <el-table-column prop="phone" label="联系电话" width="150" />
          <el-table-column prop="address" label="详细地址" />
          <el-table-column label="默认地址" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.isDefault === 1" type="success" size="small">默认</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="250">
            <template #default="scope">
              <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
              <el-button 
                v-if="scope.row.isDefault === 0" 
                size="small" 
                type="primary" 
                plain 
                @click="handleSetDefault(scope.row)">
                设为默认
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogType === 'add' ? '新增地址' : '编辑地址'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="form.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入11位手机号" />
        </el-form-item>
        <el-form-item label="详细地址" prop="address">
          <el-input type="textarea" v-model="form.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { addressApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Shop } from '@element-plus/icons-vue'
import PageHeader from '../components/PageHeader.vue'

const addressList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogType = ref('add')
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  receiverName: '',
  phone: '',
  address: '',
  isDefault: 0
})

const rules = {
  receiverName: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const fetchAddressList = async () => {
  loading.value = true
  try {
    const res = await addressApi.getList()
    if (res.data.code === 200) {
      addressList.value = res.data.data
    }
  } catch (err) {
    ElMessage.error('获取地址列表失败')
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  dialogType.value = 'add'
  form.id = null
  form.receiverName = ''
  form.phone = ''
  form.address = ''
  form.isDefault = 0
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  form.id = row.id
  form.receiverName = row.receiverName
  form.phone = row.phone
  form.address = row.address
  form.isDefault = row.isDefault
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await addressApi.delete(row.id)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        fetchAddressList()
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('删除失败')
    }
  })
}

const handleSetDefault = async (row) => {
  try {
    const res = await addressApi.setDefault(row.id)
    if (res.data.code === 200) {
      ElMessage.success('设置成功')
      fetchAddressList()
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('操作失败')
  }
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const res = dialogType.value === 'add'
          ? await addressApi.add(form)
          : await addressApi.update(form)
        if (res.data.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '添加成功' : '更新成功')
          dialogVisible.value = false
          fetchAddressList()
        } else {
          ElMessage.error(res.data.msg)
        }
      } catch (err) {
        ElMessage.error('操作失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchAddressList()
})
</script>

<style scoped>
.address-manage {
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
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
