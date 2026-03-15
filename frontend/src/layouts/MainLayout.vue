<template>
  <el-container class="main-layout">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '70px' : '220px'" class="sidebar">
      <div class="logo">
        <div class="logo-icon">🚄</div>
        <span v-show="!isCollapse" class="logo-text">车站售票系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="side-menu"
        :collapse="isCollapse"
        router
      >
        <el-menu-item index="/home">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/trains">
          <el-icon><Guide /></el-icon>
          <span>车次查询</span>
        </el-menu-item>
        <el-menu-item index="/tickets">
          <el-icon><Ticket /></el-icon>
          <span>余票查询</span>
        </el-menu-item>
        <el-menu-item index="/notice">
          <el-icon><Bell /></el-icon>
          <span>公告列表</span>
        </el-menu-item>
        <el-menu-item index="/orders">
          <el-icon><Document /></el-icon>
          <span>我的订单</span>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>

        <!-- 管理员菜单 -->
        <el-sub-menu index="admin" v-if="userStore.userInfo.role >= 3">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>后台管理</span>
          </template>
          <el-menu-item index="/admin/dashboard">数据大屏</el-menu-item>
          <el-menu-item index="/admin/trains">车次管理</el-menu-item>
          <el-menu-item index="/admin/orders">订单管理</el-menu-item>
          <el-menu-item index="/admin/station">站点管理</el-menu-item>
          <el-menu-item index="/admin/notice">公告管理</el-menu-item>
          <el-menu-item index="/admin/passenger">乘客管理</el-menu-item>
          <el-menu-item index="/admin/blacklist">黑名单管理</el-menu-item>
          <el-menu-item index="/admin/log">操作日志</el-menu-item>
          <el-menu-item index="/admin/statistics">运营统计</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container class="main-container">
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <div class="collapse-btn" @click="toggleCollapse">
            <el-icon :size="20">
              <Fold v-if="!isCollapse" />
              <Expand v-else />
            </el-icon>
          </div>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="breadcrumbName">{{ breadcrumbName }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <div class="header-item">
            <el-badge :value="3" :hidden="true" class="notification-btn">
              <el-icon :size="20"><Bell /></el-icon>
            </el-badge>
          </div>
          <el-dropdown>
            <div class="user-info">
              <el-avatar :size="36" :icon="User" class="user-avatar" />
              <span class="username">{{ userStore.userInfo.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><User /></el-icon> 个人中心
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  House, Guide, Ticket, Bell, Document, User, Setting,
  Fold, Expand, ArrowDown, SwitchButton
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const activeMenu = computed(() => route.path)
const breadcrumbName = ref('')

// 监听路由变化，更新面包屑
watch(() => route.path, (newPath) => {
  const routeMap = {
    '/home': '首页',
    '/trains': '车次查询',
    '/tickets': '余票查询',
    '/notice': '公告列表',
    '/orders': '我的订单',
    '/profile': '个人中心',
    '/admin/dashboard': '数据大屏',
    '/admin/trains': '车次管理',
    '/admin/orders': '订单管理',
    '/admin/station': '站点管理',
    '/admin/notice': '公告管理',
    '/admin/passenger': '乘客管理',
    '/admin/blacklist': '黑名单管理',
    '/admin/log': '操作日志',
    '/admin/statistics': '运营统计'
  }
  breadcrumbName.value = routeMap[newPath] || ''
}, { immediate: true })

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    userStore.logout()
    router.push('/login')
  } catch {
    // 取消退出
  }
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
  overflow: hidden;
}

/* 侧边栏 */
.sidebar {
  background: linear-gradient(180deg, #1e3a5f 0%, #2d4a6f 100%);
  transition: width 0.3s ease;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.logo {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  background: rgba(0, 0, 0, 0.2);
}

.logo-icon {
  font-size: 36px;
  flex-shrink: 0;
}

.logo-text {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  white-space: nowrap;
}

.side-menu {
  border-right: none;
  background: transparent;
}

.side-menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.7);
  padding: 0 24px;
  height: 56px;
  line-height: 56px;
  border-radius: 8px;
  margin: 4px 12px;
  transition: all 0.3s;
}

.side-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.side-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(64, 158, 255, 0.3), rgba(64, 158, 255, 0.1));
  color: #409EFF;
}

.side-menu :deep(.el-menu-item .el-icon) {
  font-size: 20px;
  margin-right: 12px;
}

.side-menu :deep(.el-sub-menu__title) {
  color: rgba(255, 255, 255, 0.7);
  padding: 0 24px;
  height: 56px;
  line-height: 56px;
  border-radius: 8px;
  margin: 4px 12px;
  transition: all 0.3s;
}

.side-menu :deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.side-menu :deep(.el-sub-menu .el-menu-item) {
  background: rgba(0, 0, 0, 0.15);
  min-width: 180px;
  margin: 4px 12px;
}

.side-menu :deep(.el-sub-menu .el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.side-menu :deep(.el-sub-menu .el-menu-item.is-active) {
  background: rgba(64, 158, 255, 0.3);
  color: #409EFF;
}

/* 子菜单背景 */
.side-menu :deep(.el-sub-menu__content) {
  background: rgba(0, 0, 0, 0.1);
}

/* 主容器 */
.main-container {
  background: #f5f7fa;
}

/* 顶部导航 */
.header {
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  height: 70px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.collapse-btn {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  color: #525c6b;
}

.collapse-btn:hover {
  background: #f5f7fa;
  color: #409EFF;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-item {
  display: flex;
  align-items: center;
}

.notification-btn {
  cursor: pointer;
  color: #525c6b;
  transition: color 0.3s;
}

.notification-btn:hover {
  color: #409EFF;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: all 0.3s;
}

.user-info:hover {
  background: #f5f7fa;
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.username {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

/* 主内容区 */
.main-content {
  padding: 20px;
  overflow-y: auto;
}

/* 面包屑 */
:deep(.el-breadcrumb) {
  font-size: 14px;
}

:deep(.el-breadcrumb__inner) {
  color: #888;
}

:deep(.el-breadcrumb__inner a) {
  color: #888;
}

:deep(.el-breadcrumb__inner a:hover) {
  color: #409EFF;
}

:deep(.el-breadcrumb__separator) {
  color: #ccc;
}
</style>
