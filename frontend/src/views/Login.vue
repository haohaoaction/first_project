<template>
  <div class="login-page">
    <!-- Top Header -->
    <div class="top-header">
      <div class="header-content">
        <h1 class="logo">
          <el-icon class="logo-icon"><Shop /></el-icon>
          Global Shop
        </h1>
        <div class="feedback">
          <el-icon><Comment /></el-icon> "登录页面"改进建议
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <div class="main-content">
      <div class="login-box">
        <!-- Left Side: QR Code (Mock) -->
        <div class="login-qr">
          <div class="qr-title">手机扫码登录</div>
          <div class="qr-img-box">
            <el-icon :size="150" color="#333"><FullScreen /></el-icon>
            <div class="qr-center-icon">
              <el-icon color="#FF5000" :size="30"><Shop /></el-icon>
            </div>
          </div>
          <div class="qr-desc">
            打开 <span class="highlight">Global Shop App</span> 扫一扫登录
          </div>
        </div>

        <!-- Right Side: Login Form -->
        <div class="login-form-container">
          <div class="form-tabs">
            <span 
              :class="{ active: activeTab === 'password' }" 
              @click="activeTab = 'password'"
            >密码登录</span>
            <span class="divider">|</span>
            <span 
              :class="{ active: activeTab === 'sms' }" 
              @click="activeTab = 'sms'"
            >短信登录</span>
          </div>

          <!-- Password Login Form -->
          <div v-if="activeTab === 'password'" class="form-body">
            <div class="input-group">
              <el-icon class="input-icon"><User /></el-icon>
              <input v-model="loginForm.account" placeholder="请输入用户名/手机号/邮箱" />
            </div>
            <div class="input-group">
              <el-icon class="input-icon"><Lock /></el-icon>
              <input v-model="loginForm.password" type="password" placeholder="请输入登录密码" />
            </div>
            
            <button class="submit-btn" @click="handleLogin">登录</button>
            
            <div class="form-footer">
              <div class="social-login">
                <el-icon class="social-icon"><Platform /></el-icon>
                <el-icon class="social-icon"><Promotion /></el-icon>
              </div>
              <div class="links">
                <a href="#">忘记密码</a>
                <a href="#" @click.prevent="switchToRegister">免费注册</a>
              </div>
            </div>
          </div>

          <!-- SMS Login Form -->
          <div v-else class="form-body">
            <div class="input-group mobile-group">
              <el-select v-model="smsForm.countryCode" class="country-select" :popper-append-to-body="false">
                <el-option label="+86" value="+86">
                   <span style="float: left">+86</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">中国大陆</span>
                </el-option>
                <el-option label="+852" value="+852">
                   <span style="float: left">+852</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">中国香港</span>
                </el-option>
                <el-option label="+853" value="+853">
                   <span style="float: left">+853</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">中国澳门</span>
                </el-option>
                <el-option label="+886" value="+886">
                   <span style="float: left">+886</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">中国台湾</span>
                </el-option>
                <el-option label="+82" value="+82">
                   <span style="float: left">+82</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">韩国</span>
                </el-option>
                <el-option label="+81" value="+81">
                   <span style="float: left">+81</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">日本</span>
                </el-option>
                <el-option label="+1" value="+1">
                   <span style="float: left">+1</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">美国</span>
                </el-option>
                <el-option label="+44" value="+44">
                   <span style="float: left">+44</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">英国</span>
                </el-option>
                <el-option label="+61" value="+61">
                   <span style="float: left">+61</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">澳大利亚</span>
                </el-option>
                <el-option label="+65" value="+65">
                   <span style="float: left">+65</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">新加坡</span>
                </el-option>
                <el-option label="+60" value="+60">
                   <span style="float: left">+60</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">马来西亚</span>
                </el-option>
                <el-option label="+66" value="+66">
                   <span style="float: left">+66</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">泰国</span>
                </el-option>
                <el-option label="+84" value="+84">
                   <span style="float: left">+84</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">越南</span>
                </el-option>
                <el-option label="+63" value="+63">
                   <span style="float: left">+63</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">菲律宾</span>
                </el-option>
                <el-option label="+62" value="+62">
                   <span style="float: left">+62</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">印度尼西亚</span>
                </el-option>
                <el-option label="+49" value="+49">
                   <span style="float: left">+49</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">德国</span>
                </el-option>
                <el-option label="+39" value="+39">
                   <span style="float: left">+39</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">意大利</span>
                </el-option>
                <el-option label="+33" value="+33">
                   <span style="float: left">+33</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">法国</span>
                </el-option>
                <el-option label="+7" value="+7">
                   <span style="float: left">+7</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">俄罗斯</span>
                </el-option>
                <el-option label="+64" value="+64">
                   <span style="float: left">+64</span>
                   <span style="float: right; color: #8492a6; font-size: 13px">新西兰</span>
                </el-option>
              </el-select>
              <input v-model="smsForm.mobile" placeholder="请输入手机号" />
            </div>
            <div class="input-group verify-group">
              <input v-model="smsForm.code" placeholder="请输入验证码" />
              <span class="get-code-btn">获取验证码</span>
            </div>
            
            <button class="submit-btn" @click="handleSmsLogin">登录</button>
            
            <div class="form-footer">
               <div class="social-login">
                <el-icon class="social-icon"><Platform /></el-icon>
                <el-icon class="social-icon"><Promotion /></el-icon>
              </div>
              <div class="links">
                <a href="#">忘记密码</a>
                <a href="#" @click.prevent="switchToRegister">免费注册</a>
              </div>
            </div>
          </div>
          
          <!-- Agreement Checkbox -->
          <div class="agreement-box">
             <el-checkbox v-model="agreementChecked" class="custom-checkbox">
               已阅读并同意 <a href="#">《服务协议》</a>、<a href="#">《隐私政策》</a>
             </el-checkbox>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Shop, User, Lock, Comment, FullScreen, Platform, Promotion } from '@element-plus/icons-vue'
import { authApi } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('password')
const loginForm = reactive({
  account: '',
  password: ''
})
const smsForm = reactive({
  countryCode: '+86',
  mobile: '',
  code: ''
})
const agreementChecked = ref(false)

const handleLogin = async () => {
  if (!agreementChecked.value) {
    ElMessage.warning('请先阅读并同意服务协议')
    return
  }
  if (!loginForm.account || !loginForm.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }

  try {
    const response = await authApi.login({
      account: loginForm.account,
      password: loginForm.password,
      type: 'password'
    })
    
    if (response.data.code === 200) {
      const { token, userInfo } = response.data.data
      
      // Store token based on role (using sessionStorage for tab isolation)
      if (userInfo.role === 'ADMIN') {
        sessionStorage.setItem('adminToken', token)
        sessionStorage.setItem('adminUser', JSON.stringify(userInfo))
        ElMessage.success('管理员登录成功')
        router.push('/admin/dashboard')
      } else {
        userStore.setToken(token)
        userStore.setUserInfo(userInfo)
        ElMessage.success('登录成功')
        router.push('/')
      }
    } else {
      ElMessage.error(response.data.msg || '登录失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error(error.response?.data?.msg || '登录请求失败')
  }
}

const handleSmsLogin = async () => {
  if (!agreementChecked.value) {
    ElMessage.warning('请先阅读并同意服务协议')
    return
  }
  if (!smsForm.mobile || !smsForm.code) {
    ElMessage.warning('请输入手机号和验证码')
    return
  }

  try {
    const response = await authApi.login({
      phone: smsForm.mobile,
      code: smsForm.code,
      type: 'sms'
    })
    
    if (response.data.code === 200) {
      const { token, userInfo } = response.data.data
      
      if (userInfo.role === 'ADMIN') {
        sessionStorage.setItem('adminToken', token)
        sessionStorage.setItem('adminUser', JSON.stringify(userInfo))
        ElMessage.success('管理员登录成功')
        router.push('/admin/dashboard')
      } else {
        userStore.setToken(token)
        userStore.setUserInfo(userInfo)
        ElMessage.success('登录成功')
        router.push('/')
      }
    } else {
      ElMessage.error(response.data.msg || '登录失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error(error.response?.data?.msg || '登录请求失败')
  }
}

const switchToRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background-color: #f5f5f5; /* Light gray background as requested */
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
  display: flex;
  flex-direction: column;
}

/* Header */
.top-header {
  background: white;
  padding: 22px 0;
  width: 100%;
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
  font-weight: bold;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}
.logo-icon {
    font-size: 28px;
}
.feedback {
  color: #666;
  font-size: 12px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
}

/* Main Content */
.main-content {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  padding-bottom: 50px; /* Visual balance */
}

.login-box {
  width: 1000px;
  background: white;
  border-radius: 20px; /* Slightly rounded corners */
  display: flex;
  height: 480px; /* Taller to fit content */
  box-shadow: 0 0 20px rgba(0,0,0,0.02); /* Very subtle shadow */
  padding: 0; /* Remove internal padding to manage layout better */
  overflow: hidden;
}

/* Left Side - QR */
.login-qr {
  width: 500px; /* Fixed width half */
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-right: 1px solid #f0f0f0;
  padding: 40px;
}
.qr-title {
  font-size: 18px;
  font-weight: 500;
  color: #3c3c3c;
  margin-bottom: 30px;
}
.qr-img-box {
  border: 1px solid #f2f2f2;
  padding: 15px;
  border-radius: 4px;
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
}
.qr-center-icon {
    position: absolute;
    background: white;
    padding: 2px;
    border-radius: 4px;
}
.qr-desc {
  margin-top: 25px;
  font-size: 14px;
  color: #3c3c3c;
}
.highlight {
  color: #FF5000;
  font-weight: bold;
}

/* Right Side - Form */
.login-form-container {
  flex: 1;
  padding: 50px 60px; /* More padding */
  display: flex;
  flex-direction: column;
}

.form-tabs {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  font-size: 18px;
  font-weight: bold;
}
.form-tabs span {
  cursor: pointer;
  padding-bottom: 2px;
}
.form-tabs span.active {
  color: #FF5000; /* Orange for active */
}
.form-tabs span:not(.active) {
  color: #3c3c3c; /* Black for inactive */
}
.divider {
  margin: 0 15px;
  color: #ddd;
  font-weight: normal;
  font-size: 14px;
}

/* Input Groups */
.input-group {
  display: flex;
  align-items: center;
  background: #f7f9fa; /* Light gray background input */
  border: 1px solid #f7f9fa; /* Transparent border initially */
  border-radius: 4px;
  margin-bottom: 20px;
  height: 48px; /* Taller inputs */
  padding: 0 15px;
  transition: all 0.3s;
}
.input-group:focus-within {
  background: white;
  border-color: #FF5000;
  box-shadow: 0 0 0 2px rgba(255,80,0,0.1);
}
.input-icon {
  font-size: 20px;
  color: #ccc;
  margin-right: 12px;
}
.input-group input {
  border: none;
  outline: none;
  width: 100%;
  font-size: 14px;
  background: transparent;
  color: #333;
}
.input-group input::placeholder {
    color: #ccc;
}

/* Mobile Group Special Styling */
.mobile-group {
    padding-left: 0;
}
.country-select {
    width: 90px; /* Increased slightly to fit 3-4 digits */
    height: 100%;
}
:deep(.country-select .el-input__wrapper) {
    box-shadow: none !important;
    background-color: transparent;
    padding: 0 0 0 5px;
}
:deep(.country-select .el-input__inner) {
    font-weight: bold;
    color: #3c3c3c;
    font-size: 16px;
    height: 48px;
    text-align: right; 
    padding-right: 22px; /* Space for arrow */
    text-overflow: clip; /* Prevent ellipsis (...) */
}
:deep(.country-select .el-select__suffix) {
    position: absolute;
    right: 5px;
    top: 50%;
    transform: translateY(-50%);
    margin: 0;
}

/* Verify Code Group */
.verify-group {
    justify-content: space-between;
}
.get-code-btn {
    color: #FF5000;
    cursor: pointer;
    font-size: 14px;
    white-space: nowrap;
    margin-left: 10px;
}

/* Submit Button */
.submit-btn {
  width: 100%;
  height: 48px; /* Taller button */
  background-color: #FF5000;
  background-image: linear-gradient(to right, #ff9000, #ff5000); /* Taobao gradient button */
  color: white;
  border: none;
  border-radius: 24px; /* Pill shape */
  font-size: 18px;
  font-weight: bold;
  cursor: pointer;
  margin-top: 15px;
  box-shadow: 0 4px 10px rgba(255, 80, 0, 0.3);
}
.submit-btn:hover {
  background-image: linear-gradient(to right, #ff7000, #ff3000);
}

/* Footer Links */
.form-footer {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
}
.social-login {
    display: flex;
    gap: 10px;
}
.social-icon {
    font-size: 20px;
    color: #FF5000; /* Use orange theme */
    background: #fff0e8;
    padding: 4px;
    border-radius: 50%;
    cursor: pointer;
}
.links a {
  text-decoration: none;
  color: #666;
  margin-left: 20px;
}
.links a:hover {
  color: #FF5000;
}

/* Agreement Checkbox */
.agreement-box {
    margin-top: auto; /* Push to bottom */
    padding-top: 20px;
    font-size: 12px;
}
.agreement-box a {
    color: #FF5000;
    text-decoration: none;
}
:deep(.el-checkbox__label) {
    font-size: 12px;
    color: #999;
}
:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
    background-color: #FF5000;
    border-color: #FF5000;
}
</style>
