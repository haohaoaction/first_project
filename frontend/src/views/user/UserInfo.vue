<template>
  <div class="user-info-page">
    <el-tabs v-model="activeTab" class="info-tabs">
      <el-tab-pane label="基本资料" name="basic">
        <div class="welcome-box">
          亲爱的 <span class="highlight">{{ maskUsername(userInfo.username) }}</span>，填写真实的资料，有助于好友找到你哦。
        </div>

        <div class="basic-info-container">
          <div class="left-form">
            <el-form :model="editForm" :rules="rules" ref="formRef" label-width="100px" class="user-form">
              <el-form-item label="当前头像">
                <div class="current-avatar">
                  <el-avatar :size="80" :src="userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                  <el-button type="text" @click="activeTab = 'avatar'">更换头像</el-button>
                </div>
              </el-form-item>
              
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
                <div class="form-tip">
                  与淘宝业务或卖家品牌冲突的昵称，淘宝将有可能收回；<br>
                  首次填写可不填写保存，昵称设置成功后无法不填写保存。
                </div>
              </el-form-item>

              <el-form-item label="性别" prop="gender" required>
                <el-radio-group v-model="editForm.gender">
                  <el-radio :label="1">男</el-radio>
                  <el-radio :label="0">女</el-radio>
                  <el-radio :label="2">保密</el-radio>
                </el-radio-group>
              </el-form-item>

              <el-form-item label="手机号">
                <el-input v-model="editForm.phone" placeholder="请输入手机号" />
              </el-form-item>

              <el-form-item label="邮箱">
                <el-input v-model="editForm.email" placeholder="请输入邮箱" />
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="saveInfo" :loading="saving" class="save-btn">保存</el-button>
              </el-form-item>
            </el-form>
          </div>
          
          <div class="right-avatar-preview">
             <!-- Could show larger preview or profile completion status here -->
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="头像照片" name="avatar">
        <div class="avatar-upload-container">
          <div class="upload-area">
            <el-upload
              class="avatar-uploader"
              action="#"
              :show-file-list="false"
              :auto-upload="false"
              :on-change="handleAvatarChange"
            >
              <img v-if="previewAvatar" :src="previewAvatar" class="avatar" />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <div class="upload-tip">支持 jpg/png 格式，大小不超过 2MB</div>
            <el-button type="primary" @click="saveAvatar" :loading="saving" :disabled="!previewAvatar">保存头像</el-button>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- Security Section kept below or moved to another tab if needed, keeping it simple for now -->
    <div class="security-section">
      <h3 class="sub-title">安全设置</h3>
      <div class="security-item">
        <span class="label">登录密码</span>
        <span class="desc">定期修改密码可以保护账户安全</span>
        <el-button type="primary" link @click="passwordDialogVisible = true">修改</el-button>
      </div>
    </div>

    <!-- Password Dialog -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="400px">
      <el-form :model="passwordForm" label-width="80px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="passwordDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="updatePassword">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { authApi, uploadApi } from '../../api'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const userInfo = ref({})
const activeTab = ref('basic')
const saving = ref(false)
const passwordDialogVisible = ref(false)
const formRef = ref(null)
const previewAvatar = ref('')

const editForm = reactive({
  nickname: '',
  phone: '',
  email: '',
  avatar: '',
  gender: 2
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const rules = {
  nickname: [
    { required: true, message: '昵称不能为空', trigger: 'blur' },
    { pattern: /^[^<>"']*$/, message: '昵称不能包含特殊字符', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ]
}

const maskUsername = (name) => {
  if (!name) return ''
  if (name.length <= 2) return name
  return name.substring(0, 1) + '****' + name.substring(name.length - 1)
}

const fetchUserInfo = async () => {
  try {
    const res = await authApi.getInfo()
    if (res.data.code === 200) {
      userInfo.value = res.data.data
      Object.assign(editForm, userInfo.value)
      // Ensure gender has default
      if (editForm.gender === undefined || editForm.gender === null) {
        editForm.gender = 2
      }
      previewAvatar.value = userInfo.value.avatar
    }
  } catch (err) {
    // 401 will be handled by global interceptor
    console.error('Fetch user info failed', err)
  }
}

const saveInfo = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      saving.value = true
      try {
        const res = await authApi.updateInfo(editForm)
        if (res.data.code === 200) {
          ElMessage.success('修改成功')
          userInfo.value = res.data.data
          userStore.setUserInfo(res.data.data)
        } else {
          ElMessage.error(res.data.msg)
        }
      } catch (err) {
        ElMessage.error('保存失败')
      } finally {
        saving.value = false
      }
    }
  })
}

const handleAvatarChange = async (file) => {
  const isJPG = file.raw.type === 'image/jpeg' || file.raw.type === 'image/png'
  const isLt2M = file.raw.size / 1024 / 1024 < 2;

  if (!isJPG) {
    ElMessage.error('头像只能是 JPG/PNG 格式!')
    return
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!')
    return
  }

  // Upload to server
  const formData = new FormData()
  formData.append('file', file.raw)

  try {
    const res = await uploadApi.uploadAvatar(formData)
    if (res.data.code === 200) {
      previewAvatar.value = res.data.data
      ElMessage.success('图片上传成功')
    } else {
      ElMessage.error(res.data.msg || '上传失败')
    }
  } catch (err) {
    ElMessage.error('上传请求失败')
  }
}

const saveAvatar = async () => {
  // Update avatar URL in editForm and save
  editForm.avatar = previewAvatar.value
  await saveInfo()
  activeTab.value = 'basic'
}

const updatePassword = async () => {
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入密码不一致')
    return
  }
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    ElMessage.error('请填写完整')
    return
  }

  try {
    const res = await authApi.updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    if (res.data.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      passwordDialogVisible.value = false
      sessionStorage.clear()
      window.location.href = '/login'
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('修改失败')
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleDateString()
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.user-info-page {
  padding: 0 20px;
}

.info-tabs {
  margin-bottom: 30px;
}

.welcome-box {
  background-color: #fffdee;
  border: 1px solid #edd28b;
  padding: 10px 15px;
  color: #666;
  font-size: 12px;
  margin-bottom: 20px;
}

.welcome-box .highlight {
  color: #ff5000;
  font-weight: bold;
}

.basic-info-container {
  display: flex;
}

.user-form {
  max-width: 500px;
}

.current-avatar {
  display: flex;
  align-items: center;
  gap: 15px;
}

.form-tip {
  font-size: 12px;
  color: #999;
  line-height: 1.5;
  margin-top: 5px;
}

.save-btn {
  width: 100px;
  background-color: #ff5000;
  border-color: #ff5000;
}
.save-btn:hover {
  background-color: #ff6a00;
  border-color: #ff6a00;
}

.avatar-upload-container {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

.upload-area {
  text-align: center;
}

.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 178px;
  height: 178px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0 auto 20px;
}
.avatar-uploader:hover {
  border-color: #ff5000;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
}
.avatar {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: cover;
}
.upload-tip {
  color: #999;
  font-size: 12px;
  margin-bottom: 20px;
}

.security-section {
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.sub-title {
  font-size: 16px;
  margin-bottom: 15px;
  padding-left: 10px;
  border-left: 3px solid #ff5000;
}

.security-item {
  display: flex;
  align-items: center;
  gap: 20px;
  font-size: 14px;
  padding-left: 15px;
}

.security-item .label {
  font-weight: bold;
}

.security-item .desc {
  color: #999;
  flex: 1;
}
</style>
