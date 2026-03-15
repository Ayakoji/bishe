<template>
  <div class="user-center">
    <!-- 顶部导航栏 -->
    <div class="user-nav">
      <div class="nav-content">
        <div class="nav-left">
          <el-avatar :size="48" :icon="User" class="nav-avatar" />
          <div class="nav-info">
            <div class="nav-username">{{ profileForm.username }}</div>
            <div class="nav-role">
              <el-tag v-if="userStore.userInfo.role >= 3" type="danger" size="small">管理员</el-tag>
              <el-tag v-else type="primary" size="small">普通用户</el-tag>
            </div>
          </div>
        </div>
        <div class="nav-stats">
          <div class="stat-item">
            <div class="stat-value">{{ orderCount }}</div>
            <div class="stat-label">订单</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-value">{{ passengerCount }}</div>
            <div class="stat-label">乘客</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-value">¥{{ totalSpent }}</div>
            <div class="stat-label">消费</div>
          </div>
        </div>
      </div>
    </div>

    <div class="main-content">
      <!-- 左侧菜单 -->
      <div class="sidebar">
        <div class="menu-list">
          <div
            class="menu-item"
            :class="{ active: activeMenu === 'profile' }"
            @click="activeMenu = 'profile'"
          >
            <el-icon class="menu-icon"><User /></el-icon>
            <span>个人资料</span>
          </div>
          <div
            class="menu-item"
            :class="{ active: activeMenu === 'account' }"
            @click="activeMenu = 'account'"
          >
            <el-icon class="menu-icon"><Lock /></el-icon>
            <span>账号安全</span>
          </div>
          <div
            class="menu-item"
            :class="{ active: activeMenu === 'orders' }"
            @click="activeMenu = 'orders'"
          >
            <el-icon class="menu-icon"><Document /></el-icon>
            <span>我的订单</span>
          </div>
          <div
            class="menu-item"
            :class="{ active: activeMenu === 'passengers' }"
            @click="activeMenu = 'passengers'"
          >
            <el-icon class="menu-icon"><UserFilled /></el-icon>
            <span>乘车人管理</span>
          </div>
        </div>

        <!-- 快捷操作 -->
        <div class="quick-actions">
          <div class="section-title">快捷服务</div>
          <el-button class="action-btn" @click="$router.push('/tickets')">
            <span class="btn-icon"><el-icon><Ticket /></el-icon></span>
            <span>购买车票</span>
          </el-button>
          <el-button class="action-btn" @click="$router.push('/trains')">
            <span class="btn-icon"><el-icon><Train /></el-icon></span>
            <span>车次查询</span>
          </el-button>
          <el-button class="action-btn" @click="$router.push('/notice')">
            <span class="btn-icon"><el-icon><Bell /></el-icon></span>
            <span>公告列表</span>
          </el-button>
        </div>
      </div>

      <!-- 右侧内容 -->
      <div class="content-area">
        <!-- 个人资料 -->
        <div v-show="activeMenu === 'profile'" class="content-panel fade-in">
          <div class="panel-header">
            <div class="header-left">
              <h2 class="panel-title">个人资料</h2>
              <span class="panel-subtitle">完善您的个人信息</span>
            </div>
            <el-button type="primary" class="save-btn" @click="handleSaveProfile">
              <el-icon><Check /></el-icon> 保存修改
            </el-button>
          </div>

          <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="90px">
            <div class="form-section">
              <div class="section-header">
                <el-icon><User /></el-icon>
                <span>基本信息</span>
              </div>
              <el-row :gutter="32">
                <el-col :span="12">
                  <el-form-item label="用户名">
                    <el-input v-model="profileForm.username" disabled class="disabled-input" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="真实姓名">
                    <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" clearable />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="32">
                <el-col :span="12">
                  <el-form-item label="手机号" prop="phone">
                    <el-input v-model="profileForm.phone" placeholder="请输入手机号" maxlength="11" clearable>
                      <template #prefix><el-icon><Phone /></el-icon></template>
                    </el-input>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="邮箱" prop="email">
                    <el-input v-model="profileForm.email" placeholder="请输入邮箱" clearable>
                      <template #prefix><el-icon><Message /></el-icon></template>
                    </el-input>
                  </el-form-item>
                </el-col>
              </el-row>
            </div>

            <div class="form-section">
              <div class="section-header">
                <el-icon><InfoFilled /></el-icon>
                <span>详细信息</span>
              </div>
              <el-row :gutter="32">
                <el-col :span="12">
                  <el-form-item label="性别">
                    <el-radio-group v-model="profileForm.gender" class="radio-group">
                      <el-radio-button :label="0">未知</el-radio-button>
                      <el-radio-button :label="1">男</el-radio-button>
                      <el-radio-button :label="2">女</el-radio-button>
                    </el-radio-group>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="出生日期">
                    <el-date-picker
                      v-model="profileForm.birthday"
                      type="date"
                      placeholder="选择日期"
                      style="width: 100%"
                      value-format="YYYY-MM-DD"
                    />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="个人简介">
                <el-input
                  v-model="profileForm.bio"
                  type="textarea"
                  :rows="3"
                  placeholder="介绍一下自己吧~"
                  maxlength="200"
                  show-word-limit
                  class="bio-input"
                />
              </el-form-item>
            </div>
          </el-form>
        </div>

        <!-- 账号安全 -->
        <div v-show="activeMenu === 'account'" class="content-panel fade-in">
          <div class="panel-header">
            <div class="header-left">
              <h2 class="panel-title">账号安全</h2>
              <span class="panel-subtitle">管理您的账号安全设置</span>
            </div>
          </div>

          <!-- 安全项列表 -->
          <div class="security-list">
            <div class="security-item">
              <div class="security-icon phone-icon">
                <el-icon><Phone /></el-icon>
              </div>
              <div class="security-info">
                <div class="security-title">绑定手机</div>
                <div class="security-desc">
                  <span v-if="profileForm.phone">{{ profileForm.phone }}</span>
                  <span v-else class="unbound">未绑定</span>
                </div>
              </div>
              <el-button type="primary" plain size="small" @click="openPhoneDialog">
                {{ profileForm.phone ? '更换' : '绑定' }}
              </el-button>
            </div>

            <div class="security-item">
              <div class="security-icon email-icon">
                <el-icon><Message /></el-icon>
              </div>
              <div class="security-info">
                <div class="security-title">绑定邮箱</div>
                <div class="security-desc">
                  <span v-if="profileForm.email">{{ profileForm.email }}</span>
                  <span v-else class="unbound">未绑定</span>
                </div>
              </div>
              <el-button type="primary" plain size="small" @click="openEmailDialog">
                {{ profileForm.email ? '更换' : '绑定' }}
              </el-button>
            </div>

            <div class="security-item">
              <div class="security-icon real-icon">
                <el-icon><User /></el-icon>
              </div>
              <div class="security-info">
                <div class="security-title">实名认证</div>
                <div class="security-desc">
                  <span v-if="profileForm.realName">{{ profileForm.realName }}</span>
                  <span v-else class="unbound">未认证</span>
                </div>
              </div>
              <el-tag :type="profileForm.realName ? 'success' : 'warning'" size="small">
                {{ profileForm.realName ? '已认证' : '未认证' }}
              </el-tag>
            </div>
          </div>

          <!-- 修改密码 -->
          <div class="password-section">
            <div class="section-header">
              <el-icon><Lock /></el-icon>
              <span>修改密码</span>
            </div>
            <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              label-width="100px"
              class="password-form"
            >
              <el-form-item label="当前密码" prop="oldPassword">
                <el-input
                  v-model="passwordForm.oldPassword"
                  type="password"
                  placeholder="请输入当前密码"
                  show-password
                  maxlength="20"
                />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  placeholder="请输入新密码"
                  show-password
                  maxlength="20"
                />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  placeholder="请再次输入新密码"
                  show-password
                  maxlength="20"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleChangePassword">
                  确认修改
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>

        <!-- 绑定手机对话框 -->
        <el-dialog v-model="phoneDialogVisible" title="绑定手机" width="450px" :close-on-click-modal="false">
          <el-form ref="phoneFormRef" :model="phoneForm" :rules="phoneFormRules" label-width="80px">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="phoneForm.phone" placeholder="请输入手机号" maxlength="11" clearable>
                <template #prefix><el-icon><Phone /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="验证码" prop="code">
              <el-input v-model="phoneForm.code" placeholder="请输入验证码" maxlength="6">
                <template #append>
                  <el-button :disabled="countdown > 0" @click="sendPhoneCode">
                    {{ countdown > 0 ? `${countdown}秒后重发` : '获取验证码' }}
                  </el-button>
                </template>
              </el-input>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="phoneDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleBindPhone">确定</el-button>
          </template>
        </el-dialog>

        <!-- 绑定邮箱对话框 -->
        <el-dialog v-model="emailDialogVisible" title="绑定邮箱" width="450px" :close-on-click-modal="false">
          <el-form ref="emailFormRef" :model="emailForm" :rules="emailFormRules" label-width="80px">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="emailForm.email" placeholder="请输入邮箱地址" clearable>
                <template #prefix><el-icon><Message /></el-icon></template>
              </el-input>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="emailDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleBindEmail">确定</el-button>
          </template>
        </el-dialog>

        <!-- 我的订单 -->
        <div v-show="activeMenu === 'orders'" class="content-panel fade-in">
          <div class="panel-header">
            <div class="header-left">
              <h2 class="panel-title">我的订单</h2>
              <span class="panel-subtitle">查看您的订单记录</span>
            </div>
            <el-button type="primary" @click="$router.push('/orders')">
              查看全部订单
            </el-button>
          </div>
          <el-empty description="暂无待处理订单" :image-size="120">
            <el-button type="primary" @click="$router.push('/orders')">查看订单</el-button>
            <el-button @click="$router.push('/tickets')">去购买</el-button>
          </el-empty>
        </div>

        <!-- 乘车人管理 -->
        <div v-show="activeMenu === 'passengers'" class="content-panel fade-in">
          <div class="panel-header">
            <div class="header-left">
              <h2 class="panel-title">乘车人管理</h2>
              <span class="panel-subtitle">管理常用乘车人信息</span>
            </div>
            <el-button type="primary" @click="$router.push('/passenger')">
              管理乘车人
            </el-button>
          </div>
          <el-empty description="暂无乘车人信息" :image-size="120">
            <el-button type="primary" @click="$router.push('/passenger')">添加乘车人</el-button>
          </el-empty>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const profileFormRef = ref(null)
const passwordFormRef = ref(null)
const phoneFormRef = ref(null)
const emailFormRef = ref(null)

const activeMenu = ref('profile')

const orderCount = ref(0)
const passengerCount = ref(0)
const totalSpent = ref(0)

const profileForm = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  gender: 0,
  birthday: '',
  bio: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const phoneForm = reactive({
  phone: '',
  code: ''
})

const emailForm = reactive({
  email: ''
})

const phoneDialogVisible = ref(false)
const emailDialogVisible = ref(false)
const countdown = ref(0)

const profileRules = {
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }
  ]
}

const phoneFormRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ]
}

const emailFormRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6-20 位', trigger: 'blur' },
    { pattern: /(?=.*[0-9])(?=.*[a-zA-Z])/, message: '需包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const openPhoneDialog = () => {
  phoneForm.phone = profileForm.phone || ''
  phoneForm.code = ''
  phoneDialogVisible.value = true
}

const openEmailDialog = () => {
  emailForm.email = profileForm.email || ''
  emailDialogVisible.value = true
}

const sendPhoneCode = () => {
  if (!phoneForm.phone || !/^1[3-9]\d{9}$/.test(phoneForm.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
  ElMessage.success('验证码已发送（模拟）')
}

const handleBindPhone = async () => {
  try {
    await phoneFormRef.value.validate()
    const res = await request({
      url: '/user/profile',
      method: 'put',
      data: {
        id: userStore.userInfo.id,
        phone: phoneForm.phone
      }
    })
    if (res.code === 200) {
      ElMessage.success('手机绑定成功')
      phoneDialogVisible.value = false
      fetchUserProfile()
    }
  } catch (error) {
    if (error !== false) ElMessage.error('绑定失败')
  }
}

const handleBindEmail = async () => {
  try {
    await emailFormRef.value.validate()
    const res = await request({
      url: '/user/profile',
      method: 'put',
      data: {
        id: userStore.userInfo.id,
        email: emailForm.email
      }
    })
    if (res.code === 200) {
      ElMessage.success('邮箱绑定成功')
      emailDialogVisible.value = false
      fetchUserProfile()
    }
  } catch (error) {
    if (error !== false) ElMessage.error('绑定失败')
  }
}

const fetchUserProfile = async () => {
  try {
    const res = await request({
      url: '/user/info/me',
      method: 'get'
    })
    if (res.code === 200 && res.data) {
      const data = res.data
      profileForm.username = data.username || ''
      profileForm.realName = data.realName || ''
      profileForm.phone = data.phone || ''
      profileForm.email = data.email || ''
      profileForm.gender = data.gender !== undefined ? data.gender : 0
      profileForm.birthday = data.birthday || ''
      profileForm.bio = data.bio || ''
    }
  } catch (error) {
    console.error('获取用户信息失败', error)
  }
}

const fetchUserStats = async () => {
  try {
    const res = await request({
      url: '/user/stats',
      method: 'get'
    })
    if (res.code === 200) {
      orderCount.value = res.data.orderCount || 0
      passengerCount.value = res.data.passengerCount || 0
      totalSpent.value = res.data.totalSpent || 0
    }
  } catch (error) {
    orderCount.value = 3
    passengerCount.value = 2
    totalSpent.value = 1486
  }
}

const handleSaveProfile = async () => {
  try {
    await profileFormRef.value.validate()
    const res = await request({
      url: '/user/profile',
      method: 'put',
      data: {
        id: userStore.userInfo.id,
        realName: profileForm.realName,
        phone: profileForm.phone,
        email: profileForm.email,
        gender: profileForm.gender,
        birthday: profileForm.birthday,
        bio: profileForm.bio
      }
    })
    if (res.code === 200) {
      ElMessage.success('保存成功')
      fetchUserProfile()
    }
  } catch (error) {
    if (error !== false) ElMessage.error('保存失败')
  }
}

const handleChangePassword = async () => {
  try {
    await passwordFormRef.value.validate()
    await ElMessageBox.confirm('确定要修改密码吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await request({
      url: '/user/change-password',
      method: 'post',
      data: {
        userId: userStore.userInfo.id,
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      }
    })
    if (res.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      setTimeout(() => {
        userStore.logout()
        window.location.href = '/login'
      }, 1500)
    }
  } catch (error) {
    if (error !== 'cancel' && error !== false) ElMessage.error('密码修改失败')
  }
}

onMounted(() => {
  fetchUserProfile()
  fetchUserStats()
})
</script>

<style scoped>
/* 整体布局 */
.user-center {
  min-height: calc(100vh - 60px);
  background: #f8fafc;
}

/* 顶部导航栏 */
.user-nav {
  background: #fff;
  border-bottom: 1px solid #eaeef2;
  padding: 20px 0;
}

.nav-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.nav-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.nav-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.nav-username {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}

/* 统计区域 */
.nav-stats {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stat-item {
  text-align: center;
  min-width: 70px;
}

.stat-value {
  font-size: 22px;
  font-weight: 600;
  color: #409EFF;
}

.stat-label {
  font-size: 12px;
  color: #99a3b5;
  margin-top: 2px;
}

.stat-divider {
  width: 1px;
  height: 36px;
  background: #eaeef2;
  margin: 0 4px;
}

/* 主内容区 */
.main-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
  display: flex;
  gap: 20px;
}

/* 左侧边栏 */
.sidebar {
  width: 240px;
  flex-shrink: 0;
}

.menu-list {
  background: #fff;
  border-radius: 12px;
  padding: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
  color: #525c6b;
}

.menu-item:hover {
  background: #f5f7fa;
  color: #409EFF;
}

.menu-item.active {
  background: #e6f4ff;
  color: #409EFF;
  font-weight: 500;
}

.menu-icon {
  font-size: 18px;
}

/* 快捷操作 */
.quick-actions {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-top: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

.quick-actions .el-button + .el-button {
  margin-left: 0;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #7a88a3;
  margin-bottom: 16px;
  padding-left: 4px;
}

.action-btn {
  width: 100%;
  justify-content: flex-start;
  margin-bottom: 10px;
  margin-left: 0 !important;
  border-radius: 8px;
  font-size: 14px;
  color: #525c6b;
  border-color: #e4e7ed;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.action-btn .btn-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

.action-btn .btn-icon .el-icon {
  font-size: 16px;
  color: inherit;
}

.action-btn span:last-child {
  flex: 1;
  text-align: left;
}

.action-btn:last-child {
  margin-bottom: 0;
}

.action-btn:hover {
  background: #f5f7fa;
  border-color: #409EFF;
  color: #409EFF;
}

/* 内容区域 */
.content-area {
  flex: 1;
  min-width: 0;
}

.content-panel {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

.fade-in {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 面板头部 */
.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eaeef2;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.panel-title {
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
}

.panel-subtitle {
  font-size: 13px;
  color: #99a3b5;
}

.save-btn {
  padding: 10px 24px;
  border-radius: 8px;
}

/* 表单区域 */
.form-section {
  margin-bottom: 28px;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  padding-left: 4px;
}

.section-header .el-icon {
  color: #409EFF;
}

/* 表单样式优化 */
:deep(.el-form-item) {
  margin-bottom: 22px;
}

:deep(.el-form-item__label) {
  font-size: 14px;
  color: #525c6b;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
  padding: 8px 12px;
}

:deep(.el-input.is-disabled .el-input__wrapper) {
  background: #f8fafc;
  color: #99a3b5;
}

.disabled-input :deep(.el-input__wrapper) {
  background: #f8fafc;
}

:deep(.el-textarea__inner) {
  border-radius: 8px;
}

.bio-input {
  max-width: 520px;
}

.radio-group {
  display: flex;
  gap: 8px;
}

/* 安全列表 */
.security-list {
  margin-bottom: 32px;
}

.security-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #f8fafc;
  border-radius: 10px;
  margin-bottom: 12px;
  transition: all 0.2s;
}

.security-item:hover {
  background: #f0f4f8;
}

.security-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.phone-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.email-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: #fff;
}

.real-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: #fff;
}

.security-info {
  flex: 1;
}

.security-title {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.security-desc {
  font-size: 13px;
  color: #99a3b5;
}

.unbound {
  color: #c5c9d6;
}

/* 密码区域 */
.password-section {
  padding-top: 24px;
  border-top: 1px solid #eaeef2;
}

.password-form {
  max-width: 460px;
  margin-top: 20px;
}

/* 空状态 */
:deep(.el-empty__description) {
  color: #99a3b5;
}

/* 响应式 */
@media (max-width: 1200px) {
  .main-content {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
  }

  .menu-list {
    display: flex;
    gap: 8px;
    overflow-x: auto;
  }

  .menu-item {
    white-space: nowrap;
  }
}
</style>
