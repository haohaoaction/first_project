<template>
  <div class="register-page">
    <div class="header">
      <div class="header-content">
        <h1 class="logo">
          <el-icon class="logo-icon"><Shop /></el-icon>
          Global Shop
        </h1>
        <div class="login-link">
          已有账号？ <router-link to="/login">请登录 ></router-link>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="register-box">
        <h2 class="title">用户注册</h2>
        
        <el-form 
          ref="registerFormRef"
          :model="registerForm"
          :rules="rules"
          label-width="0"
          class="register-form"
        >
          <el-form-item prop="username">
            <div class="input-label">用户名</div>
            <el-input 
              v-model="registerForm.username" 
              placeholder="请输入用户名" 
              size="large"
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="phone">
            <div class="input-label">手机号</div>
            <el-input 
              v-model="registerForm.phone" 
              placeholder="请输入11位手机号" 
              size="large"
            >
              <template #prefix>
                <el-icon><Iphone /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="email">
            <div class="input-label">邮箱（选填）</div>
            <el-input 
              v-model="registerForm.email" 
              placeholder="请输入邮箱" 
              size="large"
            >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <div class="input-label">设置密码</div>
            <el-input 
              v-model="registerForm.password" 
              type="password" 
              placeholder="请输入密码" 
              show-password
              size="large"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <div class="input-label">确认密码</div>
            <el-input 
              v-model="registerForm.confirmPassword" 
              type="password" 
              placeholder="请再次输入密码" 
              show-password
              size="large"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="role">
            <div class="input-label">注册角色</div>
            <el-radio-group v-model="registerForm.role">
              <el-radio label="USER" border>我是买家</el-radio>
              <el-radio label="MERCHANT" border>我是商家</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item prop="agreement">
             <el-checkbox v-model="registerForm.agreement">
               我已阅读并同意 <a href="#">《Global Shop用户协议》</a>
             </el-checkbox>
          </el-form-item>

          <el-form-item>
            <el-button 
              type="primary" 
              class="submit-btn" 
              :loading="loading"
              @click="handleRegister(registerFormRef)"
            >
              立即注册
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { authApi, smsApi } from '../api'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, Shop, Iphone } from '@element-plus/icons-vue'

const router = useRouter()
const registerFormRef = ref()
const loading = ref(false)
const countdown = ref(0)
const timer = ref(null)

const registerForm = reactive({
  username: '',
  phone: '',
  email: '',
  password: '',
  confirmPassword: '',
  role: 'USER',
  agreement: false
})

const canSendCode = computed(() => {
    return /^1[3-9]\d{9}$/.test(registerForm.phone)
})

const handleSendCode = async () => {
    if (!canSendCode.value) return
    try {
        const response = await smsApi.sendCode(registerForm.phone)
        if (response.data.code === 200) {
            ElMessage.success('验证码发送成功')
            countdown.value = 60
            timer.value = setInterval(() => {
                countdown.value--
                if (countdown.value <= 0) {
                    clearInterval(timer.value)
                }
            }, 1000)
        } else {
            ElMessage.error(response.data.msg || '发送失败')
        }
    } catch (e) {
        if (e.response && e.response.data && e.response.data.msg) {
             ElMessage.error(e.response.data.msg)
        } else {
             ElMessage.error('发送失败')
        }
    }
}

const validatePass2 = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致!'))
  } else {
    callback()
  }
}

const rules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validatePass2, trigger: 'blur' }
  ],
  agreement: [
    { 
      validator: (rule, value, callback) => {
        if (!value) {
          callback(new Error('请阅读并同意协议'))
        } else {
          callback()
        }
      }, 
      trigger: 'change' 
    }
  ]
})

const handleRegister = async (formEl) => {
  if (!formEl) return
  
  await formEl.validate(async (valid, fields) => {
    if (valid) {
      if (!registerForm.agreement) {
         ElMessage.warning('请先同意用户协议')
         return
      }
      loading.value = true
      try {
        const response = await authApi.register({
            username: registerForm.username,
            phone: registerForm.phone,
            email: registerForm.email,
            password: registerForm.password,
            role: registerForm.role,
            nickname: registerForm.username
        })
        
        if (response.data.code === 200) {
            ElMessage.success('注册成功！正在跳转登录页...')
            setTimeout(() => {
                router.push('/login')
            }, 1500)
        } else {
            ElMessage.error(response.data.msg || '注册失败')
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.msg || '注册请求失败')
      } finally {
        loading.value = false
      }
    } else {
      console.log('error submit!', fields)
    }
  })
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  background-color: #f0f2f5;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
}

.header {
  background: white;
  padding: 20px 0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.header-content {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  color: #FF5000;
  font-size: 24px;
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
}
.logo-icon {
    font-size: 30px;
}

.login-link {
    font-size: 14px;
    color: #666;
}
.login-link a {
    color: #FF5000;
    text-decoration: none;
    font-weight: bold;
}

.main-content {
    padding: 50px 0;
    display: flex;
    justify-content: center;
}

.register-box {
    width: 400px; /* Compact width like many registration forms */
    background: white;
    padding: 40px;
    border-radius: 4px;
    box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.title {
    text-align: center;
    color: #333;
    margin-bottom: 30px;
    font-size: 24px;
}

.register-form {
    margin-top: 20px;
}

.input-label {
    font-size: 14px;
    color: #333;
    margin-bottom: 8px;
    line-height: 1;
}

.submit-btn {
    width: 100%;
    height: 40px;
    font-size: 16px;
    background-color: #FF5000;
    border-color: #FF5000;
    margin-top: 10px;
}
.submit-btn:hover {
    background-color: #ff7000;
    border-color: #ff7000;
}

:deep(.el-form-item) {
    margin-bottom: 25px;
}
:deep(.el-checkbox__label) {
    color: #666;
}
:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
    background-color: #FF5000;
    border-color: #FF5000;
}
a {
    color: #FF5000;
    text-decoration: none;
}
</style>
