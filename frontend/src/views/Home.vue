<template>
  <div class="home-page">
    <!-- 顶部 Hero 区域 -->
    <div class="hero-section">
      <div class="hero-content">
        <div class="hero-text">
          <h1 class="hero-title">
            <span class="title-icon">🚄</span>
            车站售票系统
          </h1>
          <p class="hero-description">让出行更简单 —— 一站式火车票在线购票平台</p>
          <div class="hero-actions">
            <el-button type="primary" size="large" @click="$router.push('/tickets')" class="hero-btn">
              <el-icon><Ticket /></el-icon> 立即购票
            </el-button>
            <el-button size="large" @click="$router.push('/trains')" class="hero-btn secondary">
              <el-icon><Guide /></el-icon> 查询车次
            </el-button>
          </div>
        </div>
        <div class="hero-image">
          <div class="train-illustration">
            <div class="train-body">🚅</div>
            <div class="train-track"></div>
          </div>
        </div>
      </div>
    </div>

    <!-- 快捷服务 -->
    <div class="services-section">
      <div class="section-container">
        <h2 class="section-title">
          <el-icon><Menu /></el-icon>
          快捷服务
        </h2>
        <div class="services-grid">
          <div
            class="service-card"
            v-for="item in quickActions"
            :key="item.name"
            @click="handleAction(item)"
          >
            <div class="service-icon" :style="{ background: item.color }">
              <el-icon :size="36"><component :is="components[item.icon]" /></el-icon>
            </div>
            <div class="service-name">{{ item.name }}</div>
            <div class="service-desc">{{ item.description }}</div>
            <div class="service-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 主要内容区 -->
    <div class="content-section">
      <div class="section-container">
        <el-row :gutter="24">
          <!-- 最新公告 -->
          <el-col :span="12">
            <div class="info-card notice-card">
              <div class="card-header">
                <div class="header-left">
                  <div class="header-icon notice-icon">
                    <el-icon><Bell /></el-icon>
                  </div>
                  <div class="header-text">
                    <h3 class="card-title">最新公告</h3>
                    <span class="card-subtitle">了解最新系统动态</span>
                  </div>
                </div>
                <el-button type="primary" link @click="$router.push('/notice')" class="more-btn">
                  查看更多 <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>
              <div class="notice-list" v-loading="noticeLoading">
                <div
                  v-for="notice in noticeList"
                  :key="notice.id"
                  class="notice-item"
                  @click="viewNotice(notice)"
                >
                  <el-tag
                    :type="notice.noticeType === 1 ? 'primary' : notice.noticeType === 2 ? 'success' : 'warning'"
                    size="small"
                    class="notice-tag"
                  >
                    {{ notice.noticeType === 1 ? '系统' : notice.noticeType === 2 ? '运营' : '临时' }}
                  </el-tag>
                  <span class="notice-title">{{ notice.title }}</span>
                  <span class="notice-date">{{ formatDate(notice.publishTime || notice.createTime) }}</span>
                </div>
                <el-empty v-if="!noticeLoading && noticeList.length === 0" description="暂无公告" :image-size="80" />
              </div>
            </div>
          </el-col>

          <!-- 订单统计 -->
          <el-col :span="12">
            <div class="info-card order-card">
              <div class="card-header">
                <div class="header-left">
                  <div class="header-icon order-icon">
                    <el-icon><Document /></el-icon>
                  </div>
                  <div class="header-text">
                    <h3 class="card-title">我的订单</h3>
                    <span class="card-subtitle">随时掌握订单状态</span>
                  </div>
                </div>
                <el-button type="primary" link @click="$router.push('/orders')" class="more-btn">
                  查看全部 <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>
              <div class="order-stats" v-loading="orderStatsLoading">
                <div class="stat-row">
                  <div class="stat-item pending">
                    <div class="stat-value">{{ orderStats.pending }}</div>
                    <div class="stat-label"><el-icon><Clock /></el-icon> 待支付</div>
                  </div>
                  <div class="stat-divider"></div>
                  <div class="stat-item completed">
                    <div class="stat-value">{{ orderStats.paid }}</div>
                    <div class="stat-label"><el-icon><CircleCheck /></el-icon> 已完成</div>
                  </div>
                  <div class="stat-divider"></div>
                  <div class="stat-item upcoming">
                    <div class="stat-value">{{ orderStats.upcoming }}</div>
                    <div class="stat-label"><el-icon><Calendar /></el-icon> 待出行</div>
                  </div>
                  <div class="stat-divider"></div>
                  <div class="stat-item total">
                    <div class="stat-value">{{ orderStats.total }}</div>
                    <div class="stat-label"><el-icon><Tickets /></el-icon> 累计订单</div>
                  </div>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <!-- 常用功能 -->
    <div class="features-section">
      <div class="section-container">
        <h2 class="section-title">
          <el-icon><Star /></el-icon>
          常用功能
        </h2>
        <div class="features-grid">
          <div class="feature-tile" @click="$router.push('/profile')">
            <div class="tile-icon user-icon">
              <el-icon :size="48"><User /></el-icon>
            </div>
            <span class="tile-name">个人中心</span>
            <span class="tile-desc">管理个人信息</span>
          </div>
          <div class="feature-tile" @click="$router.push('/tickets')">
            <div class="tile-icon ticket-icon">
              <el-icon :size="48"><Ticket /></el-icon>
            </div>
            <span class="tile-name">在线购票</span>
            <span class="tile-desc">快速购买车票</span>
          </div>
          <div class="feature-tile" @click="$router.push('/orders')">
            <div class="tile-icon order-icon">
              <el-icon :size="48"><Document /></el-icon>
            </div>
            <span class="tile-name">订单管理</span>
            <span class="tile-desc">查看订单详情</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 公告详情对话框 -->
    <el-dialog v-model="noticeDialogVisible" title="" width="760px" class="notice-dialog" :show-close="false">
      <template #header>
        <div class="dialog-header">
          <span class="dialog-title">{{ currentNotice?.title }}</span>
          <el-button :icon="Close" circle @click="noticeDialogVisible = false" class="close-btn" />
        </div>
      </template>
      <div v-if="currentNotice" class="notice-detail">
        <div class="notice-meta">
          <el-tag :type="currentNotice.noticeType === 1 ? 'primary' : currentNotice.noticeType === 2 ? 'success' : 'warning'" size="small">
            {{ currentNotice.noticeType === 1 ? '系统公告' : currentNotice.noticeType === 2 ? '运营公告' : '临时公告' }}
          </el-tag>
          <span class="meta-item">
            <el-icon><Clock /></el-icon>
            {{ currentNotice.publishTime || currentNotice.createTime }}
          </span>
          <el-tag v-if="currentNotice.priority >= 3" type="danger" size="small">
            <el-icon><Warning /></el-icon> 重要
          </el-tag>
        </div>
        <el-divider />
        <div class="markdown-body" v-html="renderMarkdown(currentNotice.content)"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Ticket, Document, User, Menu, Bell, ArrowRight, Star, Guide,
  Clock, CircleCheck, Calendar, Tickets, Warning, Close
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
import MarkdownIt from 'markdown-it'
import dayjs from 'dayjs'

const md = new MarkdownIt()

const router = useRouter()
const userStore = useUserStore()

// 注册图标组件供动态组件使用
const components = {
  Guide,
  Ticket,
  Document,
  User,
  Menu,
  Bell,
  ArrowRight,
  Star,
  Clock,
  CircleCheck,
  Calendar,
  Tickets,
  Warning
}

const quickActions = [
  { name: '车次查询', description: '查看列车时刻表', icon: 'Guide', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', path: '/trains' },
  { name: '余票查询', description: '实时余票信息', icon: 'Ticket', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', path: '/tickets' },
  { name: '我的订单', description: '订单历史记录', icon: 'Document', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', path: '/orders' },
  { name: '个人中心', description: '个人信息管理', icon: 'User', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)', path: '/profile' }
]

const noticeLoading = ref(false)
const noticeList = ref([])
const noticeDialogVisible = ref(false)
const currentNotice = ref(null)

const orderStatsLoading = ref(false)
const orderStats = reactive({
  pending: 0,
  paid: 0,
  upcoming: 0,
  total: 0
})

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('MM-DD HH:mm')
}

const fetchNotices = async () => {
  noticeLoading.value = true
  try {
    const res = await request({
      url: '/notice/list',
      method: 'get'
    })
    if (res.code === 200) {
      noticeList.value = (res.data || []).slice(0, 5)
    }
  } catch (error) {
    console.error(error)
  } finally {
    noticeLoading.value = false
  }
}

const fetchOrderStats = async () => {
  orderStatsLoading.value = true
  try {
    const res = await request({
      url: '/order/list',
      method: 'get'
    })
    if (res.code === 200) {
      const orders = res.data || []
      orderStats.pending = orders.filter(o => o.orderStatus === 0).length
      orderStats.paid = orders.filter(o => o.orderStatus === 1 || o.orderStatus === 2).length
      orderStats.upcoming = orders.filter(o => o.orderStatus === 1 && new Date(o.trainDate) > new Date()).length
      orderStats.total = orders.length
    }
  } catch (error) {
    console.error(error)
  } finally {
    orderStatsLoading.value = false
  }
}

const handleAction = (item) => {
  router.push(item.path)
}

const viewNotice = (notice) => {
  currentNotice.value = notice
  noticeDialogVisible.value = true
}

const renderMarkdown = (content) => {
  if (!content) return ''
  return md.render(content)
}

onMounted(() => {
  fetchNotices()
  fetchOrderStats()
})
</script>

<style scoped>
/* 整体布局 */
.home-page {
  min-height: calc(100vh - 60px);
  background: linear-gradient(180deg, #f5f7fa 0%, #ffffff 100%);
  padding-bottom: 40px;
}

/* Hero 区域 */
.hero-section {
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 50%, #3d7ab5 100%);
  padding: 60px 0 80px;
  margin: -20px -20px 30px -20px;
}

.hero-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.hero-text {
  flex: 1;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.title-icon {
  font-size: 56px;
}

.hero-description {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 32px;
  font-weight: 300;
}

.hero-actions {
  display: flex;
  gap: 16px;
}

.hero-btn {
  height: 50px;
  padding: 0 32px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 10px;
  transition: all 0.3s;
}

.hero-btn.secondary {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.3);
  color: #fff;
}

.hero-btn.secondary:hover {
  background: rgba(255, 255, 255, 0.25);
}

.hero-image {
  flex: 0 0 400px;
  display: flex;
  justify-content: center;
}

.train-illustration {
  position: relative;
}

.train-body {
  font-size: 120px;
  animation: train-float 3s ease-in-out infinite;
}

@keyframes train-float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15px); }
}

.train-track {
  position: absolute;
  bottom: -20px;
  left: 50%;
  transform: translateX(-50%);
  width: 200px;
  height: 8px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 4px;
  animation: track-pulse 2s ease-in-out infinite;
}

@keyframes track-pulse {
  0%, 100% { opacity: 0.3; transform: translateX(-50%) scale(1); }
  50% { opacity: 0.6; transform: translateX(-50%) scale(1.05); }
}

/* Section 通用样式 */
.section-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 22px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 24px;
  padding-left: 12px;
  border-left: 4px solid #409EFF;
}

.section-title .el-icon {
  color: #409EFF;
  font-size: 24px;
}

/* 快捷服务 */
.services-section {
  margin-bottom: 40px;
}

.services-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.service-card {
  background: #fff;
  border-radius: 16px;
  padding: 28px 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #eaeef2;
  position: relative;
  overflow: hidden;
}

.service-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border-color: transparent;
}

.service-icon {
  width: 72px;
  height: 72px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  color: #fff;
  transition: all 0.3s;
}

.service-card:hover .service-icon {
  transform: scale(1.1) rotate(5deg);
}

.service-name {
  font-size: 17px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 6px;
}

.service-desc {
  font-size: 13px;
  color: #888;
  margin-bottom: 12px;
}

.service-arrow {
  position: absolute;
  bottom: 16px;
  right: 16px;
  opacity: 0;
  color: #409EFF;
  transition: all 0.3s;
}

.service-card:hover .service-arrow {
  opacity: 1;
  transform: translateX(-4px);
}

/* 信息卡片 */
.content-section {
  margin-bottom: 40px;
}

.info-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  border: 1px solid #eaeef2;
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.notice-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.order-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.header-text {
  display: flex;
  flex-direction: column;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
}

.card-subtitle {
  font-size: 13px;
  color: #888;
}

.more-btn {
  font-size: 14px;
  color: #409EFF;
}

/* 公告列表 */
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notice-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.notice-item:hover {
  background: #f5f7fa;
}

.notice-tag {
  flex-shrink: 0;
}

.notice-title {
  flex: 1;
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-date {
  font-size: 12px;
  color: #999;
  flex-shrink: 0;
}

/* 订单统计 */
.order-stats {
  padding: 8px 0;
}

.stat-row {
  display: flex;
  justify-content: space-around;
  align-items: center;
}

.stat-item {
  text-align: center;
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 6px;
}

.stat-item.pending .stat-value { color: #E6A23C; }
.stat-item.completed .stat-value { color: #67C23A; }
.stat-item.upcoming .stat-value { color: #409EFF; }
.stat-item.total .stat-value { color: #909399; }

.stat-label {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  font-size: 13px;
  color: #888;
}

.stat-divider {
  width: 1px;
  height: 60px;
  background: #eaeef2;
}

/* 常用功能 */
.features-section {
  margin-top: 20px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.feature-tile {
  background: #fff;
  border-radius: 16px;
  padding: 32px 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #eaeef2;
}

.feature-tile:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.1);
}

.tile-icon {
  width: 80px;
  height: 80px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  transition: all 0.3s;
}

.tile-icon:hover {
  transform: scale(1.1) rotate(-5deg);
}

.user-icon {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.ticket-icon {
  background: linear-gradient(135deg, #d299c2 0%, #fef9d7 100%);
}

.order-icon {
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
}

.tile-name {
  display: block;
  font-size: 17px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 6px;
}

.tile-desc {
  font-size: 13px;
  color: #888;
}

/* 公告对话框 */
.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}

.close-btn {
  border: none;
  background: #f5f7fa;
}

.close-btn:hover {
  background: #e4e7ed;
}

.notice-detail {
  max-height: 60vh;
  overflow-y: auto;
}

.notice-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #888;
}

/* Markdown 样式 */
.markdown-body {
  font-size: 15px;
  line-height: 1.8;
  color: #333;
}

.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3) {
  margin-top: 24px;
  margin-bottom: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.markdown-body :deep(p) {
  margin-bottom: 16px;
}

.markdown-body :deep(a) {
  color: #409EFF;
}

.markdown-body :deep(code) {
  background: #f6f8fa;
  padding: 2px 6px;
  border-radius: 4px;
}

.markdown-body :deep(pre) {
  background: #f6f8fa;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
}

.markdown-body :deep(ul),
.markdown-body :deep(ol) {
  padding-left: 24px;
  margin-bottom: 16px;
}

/* 响应式 */
@media (max-width: 1024px) {
  .services-grid,
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .hero-content {
    flex-direction: column;
    text-align: center;
  }

  .hero-image {
    margin-top: 40px;
  }
}

@media (max-width: 768px) {
  .services-grid,
  .features-grid {
    grid-template-columns: 1fr;
  }

  .hero-title {
    font-size: 32px;
  }

  .stat-row {
    flex-wrap: wrap;
    gap: 20px;
  }

  .stat-divider {
    display: none;
  }
}
</style>
