<template>
  <div class="login-container">
    <!-- 左侧装饰区 -->
    <div class="login-banner">
      <div class="banner-content">
        <div class="banner-logo">
          <div class="train-icon">🚄</div>
        </div>
        <h1 class="banner-title">车站售票系统</h1>
        <p class="banner-subtitle">便捷 · 高效 · 可靠的火车票在线购票平台</p>
        <div class="banner-features">
          <div class="feature-item">
            <el-icon><Ticket /></el-icon>
            <span>在线购票</span>
          </div>
          <div class="feature-item">
            <el-icon><Clock /></el-icon>
            <span>实时余票</span>
          </div>
          <div class="feature-item">
            <el-icon><Lock /></el-icon>
            <span>安全支付</span>
          </div>
          <div class="feature-item">
            <el-icon><Phone /></el-icon>
            <span>7×24 小时服务</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录区 -->
    <div class="login-wrapper">
      <div class="login-content">
        <div class="login-box">
          <div class="login-header">
            <h2 class="login-title">欢迎登录</h2>
            <p class="login-subtitle">请输入您的账号信息</p>
          </div>

          <el-form :model="form" :rules="rules" ref="loginFormRef" class="login-form">
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                placeholder="请输入用户名"
                prefix-icon="User"
                size="large"
                class="custom-input"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                size="large"
                show-password
                @keyup.enter="handleLogin"
                class="custom-input"
              />
            </el-form-item>
            <el-form-item>
              <div class="form-options">
                <el-checkbox v-model="rememberMe">记住我</el-checkbox>
                <el-link type="primary" :underline="false">忘记密码？</el-link>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                :loading="loading"
                @click="handleLogin"
                size="large"
                class="login-btn"
              >
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
          </el-form>

          <div class="login-footer">
            <span>还没有账号？</span>
            <el-link type="primary" @click="showRegister = true" :underline="false">立即注册</el-link>
          </div>

          <!-- 测试账号提示 -->
          <div class="test-accounts">
            <p class="test-title">测试账号</p>
            <div class="test-item">
              <span class="test-label">管理员:</span>
              <span class="test-value">admin / admin123</span>
            </div>
            <div class="test-item">
              <span class="test-label">普通用户:</span>
              <span class="test-value">user1 / user123</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 注册对话框 -->
    <el-dialog v-model="showRegister" title="用户注册" width="420px" :close-on-click-modal="false" class="register-dialog">
      <div class="register-header">
        <el-icon><User /></el-icon>
        <span>创建新账号</span>
      </div>
      <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" placeholder="请输入用户名" prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请确认密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号" prefix-icon="Phone" maxlength="11" clearable />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="registerForm.realName" placeholder="请输入真实姓名" prefix-icon="UserFilled" clearable />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="registerForm.email" placeholder="请输入邮箱地址" prefix-icon="Message" clearable />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRegister = false" size="default">取消</el-button>
        <el-button type="primary" @click="handleRegister" size="default">立即注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Ticket, Clock, Lock, Phone } from '@element-plus/icons-vue'
import { login, register } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const registerFormRef = ref(null)
const loading = ref(false)
const showRegister = ref(false)
const rememberMe = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  realName: '',
  email: ''
})

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6-20 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await login(form)
        userStore.setToken(res.data.token)
        userStore.setUserInfo({
          userId: res.data.userId,
          username: res.data.username,
          realName: res.data.realName,
          role: res.data.role
        })
        ElMessage.success('登录成功')
        router.push('/')
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}

const handleRegister = async () => {
  if (!registerFormRef.value) return

  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await register({
          username: registerForm.username,
          password: registerForm.password,
          phone: registerForm.phone,
          realName: registerForm.realName,
          email: registerForm.email
        })
        ElMessage.success('注册成功，请登录')
        showRegister.value = false
      } catch (error) {
        console.error(error)
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

/* 左侧装饰区 */
.login-banner {
  flex: 1;
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 35%, #3d7ab5 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-banner::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
  animation: pulse 15s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(-30px, -30px) scale(1.1); }
}

.banner-content {
  text-align: center;
  color: #fff;
  z-index: 1;
  padding: 40px;
}

.banner-logo {
  margin-bottom: 24px;
}

.train-icon {
  font-size: 80px;
  display: inline-block;
  animation: train-move 3s ease-in-out infinite;
}

@keyframes train-move {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(10px); }
}

.banner-title {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 12px;
  letter-spacing: 2px;
  text-shadow: 0 2px 20px rgba(0,0,0,0.2);
}

.banner-subtitle {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 40px;
  font-weight: 300;
}

.banner-features {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.feature-item .el-icon {
  font-size: 32px;
  opacity: 0.9;
}

.feature-item span {
  font-size: 14px;
  opacity: 0.85;
}

/* 右侧登录区 */
.login-wrapper {
  width: 520px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  box-shadow: -10px 0 40px rgba(0,0,0,0.1);
}

.login-content {
  width: 100%;
  max-width: 400px;
}

.login-box {
  padding: 20px;
}

.login-header {
  margin-bottom: 32px;
  text-align: center;
}

.login-title {
  font-size: 28px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.login-subtitle {
  font-size: 14px;
  color: #888;
}

/* 表单样式 */
.login-form {
  margin-top: 24px;
}

.custom-input :deep(.el-input__wrapper) {
  padding: 12px 16px;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s;
}

.custom-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.3);
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.form-options .el-checkbox {
  font-size: 14px;
  color: #666;
}

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 8px;
  background: linear-gradient(135deg, #409EFF 0%, #3a8ee6 100%);
  transition: all 0.3s;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.4);
}

/* 底部注册链接 */
.login-footer {
  text-align: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
  color: #666;
  font-size: 14px;
}

.login-footer .el-link {
  margin-left: 6px;
  font-weight: 500;
}

/* 测试账号提示 */
.test-accounts {
  margin-top: 24px;
  padding: 20px;
  background: linear-gradient(135deg, #f8f9fa 0%, #f0f2f5 100%);
  border-radius: 12px;
  border: 1px solid #eaeef2;
}

.test-title {
  font-size: 13px;
  font-weight: 600;
  color: #666;
  margin-bottom: 12px;
  text-align: center;
}

.test-item {
  display: flex;
  justify-content: center;
  gap: 8px;
  font-size: 13px;
  margin-bottom: 6px;
}

.test-item:last-child {
  margin-bottom: 0;
}

.test-label {
  color: #888;
}

.test-value {
  color: #409EFF;
  font-weight: 500;
  font-family: monospace;
}

/* 注册对话框 */
.register-dialog :deep(.el-dialog__header) {
  padding: 0;
  margin-bottom: 20px;
}

.register-header {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}

.register-header .el-icon {
  font-size: 28px;
  color: #409EFF;
}

.register-dialog :deep(.el-form-item__label) {
  font-weight: 500;
  color: #333;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .login-banner {
    display: none;
  }

  .login-wrapper {
    width: 100%;
  }
}

@media (max-width: 600px) {
  .login-wrapper {
    padding: 20px;
  }

  .banner-features {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
}
</style>
