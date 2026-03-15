<template>
  <div class="dashboard-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><DataAnalysis /></el-icon>
            数据大屏
          </h1>
          <p class="page-subtitle">实时掌握运营数据和业务指标</p>
        </div>
        <div class="header-time">
          <el-icon><Clock /></el-icon>
          <span>{{ currentTime }}</span>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stat-card stat-card-train">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-icon">
                <el-icon><Ticket /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-label">车次总数</div>
                <div class="stat-value">{{ stats.trainCount }}</div>
              </div>
            </div>
            <div class="stat-trend" :class="stats.trainTrend >= 0 ? 'trend-up' : 'trend-down'">
              <el-icon><Top v-if="stats.trainTrend >= 0" /><Bottom v-else /></el-icon>
              <span>{{ Math.abs(stats.trainTrend) }}%</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card-order">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-icon">
                <el-icon><Document /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-label">订单总数</div>
                <div class="stat-value">{{ stats.orderCount }}</div>
              </div>
            </div>
            <div class="stat-trend" :class="stats.orderTrend >= 0 ? 'trend-up' : 'trend-down'">
              <el-icon><Top v-if="stats.orderTrend >= 0" /><Bottom v-else /></el-icon>
              <span>{{ Math.abs(stats.orderTrend) }}%</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card-passenger">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-icon">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-label">旅客人数</div>
                <div class="stat-value">{{ stats.passengerCount }}</div>
              </div>
            </div>
            <div class="stat-trend" :class="stats.passengerTrend >= 0 ? 'trend-up' : 'trend-down'">
              <el-icon><Top v-if="stats.passengerTrend >= 0" /><Bottom v-else /></el-icon>
              <span>{{ Math.abs(stats.passengerTrend) }}%</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card-revenue">
          <div class="stat-content">
            <div class="stat-left">
              <div class="stat-icon">
                <el-icon><Money /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-label">总收入</div>
                <div class="stat-value">¥{{ stats.totalRevenue }}</div>
              </div>
            </div>
            <div class="stat-trend" :class="stats.revenueTrend >= 0 ? 'trend-up' : 'trend-down'">
              <el-icon><Top v-if="stats.revenueTrend >= 0" /><Bottom v-else /></el-icon>
              <span>{{ Math.abs(stats.revenueTrend) }}%</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><TrendCharts /></el-icon>
                <span>订单趋势</span>
              </div>
              <el-radio-group v-model="chartPeriod" size="small" @change="fetchChartData">
                <el-radio-button label="week">近 7 天</el-radio-button>
                <el-radio-button label="month">近 30 天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="orderChartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><PieChart /></el-icon>
                <span>订单状态分布</span>
              </div>
            </div>
          </template>
          <div ref="statusChartRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><Medal /></el-icon>
                <span>热门路线 TOP5</span>
              </div>
            </div>
          </template>
          <div ref="routeChartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><Coin /></el-icon>
                <span>收入构成</span>
              </div>
            </div>
          </template>
          <div ref="revenueChartRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-card class="quick-actions-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon><Menu /></el-icon>
            <span>快捷操作</span>
          </div>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="action-item" @click="$router.push('/admin/orders')">
            <div class="action-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Document /></el-icon>
            </div>
            <span class="action-name">订单管理</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="action-item" @click="$router.push('/admin/trains')">
            <div class="action-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><Ticket /></el-icon>
            </div>
            <span class="action-name">车次管理</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="action-item" @click="$router.push('/admin/notice')">
            <div class="action-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon><Bell /></el-icon>
            </div>
            <span class="action-name">公告管理</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="action-item" @click="$router.push('/admin/station')">
            <div class="action-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              <el-icon><Location /></el-icon>
            </div>
            <span class="action-name">站点管理</span>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import request from '@/utils/request'
import {
  Document, User, Money, Top, Bottom, Clock,
  DataAnalysis, TrendCharts, PieChart, Medal, Coin, Menu, Ticket
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const chartPeriod = ref('week')
const orderChartRef = ref(null)
const statusChartRef = ref(null)
const routeChartRef = ref(null)
const revenueChartRef = ref(null)
const currentTime = ref(dayjs().format('YYYY-MM-DD HH:mm:ss'))

const stats = reactive({
  trainCount: 0,
  trainTrend: 0,
  orderCount: 0,
  orderTrend: 0,
  passengerCount: 0,
  passengerTrend: 0,
  totalRevenue: 0,
  revenueTrend: 0
})

const mockData = {
  week: {
    dates: ['12-06', '12-07', '12-08', '12-09', '12-10', '12-11', '12-12'],
    orders: [120, 132, 101, 134, 190, 230, 210],
    revenue: [24000, 26400, 20200, 26800, 38000, 46000, 42000]
  },
  month: {
    dates: ['11-12', '11-19', '11-26', '12-03', '12-10'],
    orders: [820, 932, 901, 934, 1290],
    revenue: [164000, 186400, 180200, 186800, 258000]
  }
}

const fetchStats = async () => {
  try {
    const res = await request({
      url: '/admin/statistics',
      method: 'get'
    })
    if (res.code === 200) {
      const data = res.data || {}
      stats.trainCount = data.trainCount || 3
      stats.orderCount = data.orderCount || 156
      stats.passengerCount = data.passengerCount || 89
      stats.totalRevenue = data.totalRevenue || 31200
      stats.trainTrend = data.trainTrend || 5.2
      stats.orderTrend = data.orderTrend || 12.8
      stats.passengerTrend = data.passengerTrend || 8.5
      stats.revenueTrend = data.revenueTrend || 15.3
    }
  } catch (error) {
    console.error(error)
    stats.trainCount = 3
    stats.orderCount = 156
    stats.passengerCount = 89
    stats.totalRevenue = 31200
    stats.trainTrend = 5.2
    stats.orderTrend = 12.8
    stats.passengerTrend = 8.5
    stats.revenueTrend = 15.3
  }
}

const fetchChartData = () => {
  initOrderChart()
  initStatusChart()
  initRouteChart()
  initRevenueChart()
}

const initOrderChart = () => {
  if (!orderChartRef.value) return
  const chart = echarts.init(orderChartRef.value)
  const data = mockData[chartPeriod.value]
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: data.dates },
    yAxis: { type: 'value' },
    series: [{
      name: '订单数',
      type: 'line',
      smooth: true,
      data: data.orders,
      itemStyle: { color: '#409EFF' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ])
      }
    }]
  })
}

const initStatusChart = () => {
  if (!statusChartRef.value) return
  const chart = echarts.init(statusChartRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      name: '订单状态',
      type: 'pie',
      radius: '50%',
      data: [
        { value: 1048, name: '已完成', itemStyle: { color: '#67C23A' } },
        { value: 735, name: '待支付', itemStyle: { color: '#E6A23C' } },
        { value: 180, name: '已取消', itemStyle: { color: '#909399' } },
        { value: 48, name: '已退款', itemStyle: { color: '#F56C6C' } }
      ]
    }]
  })
}

const initRouteChart = () => {
  if (!routeChartRef.value) return
  const chart = echarts.init(routeChartRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: {
      type: 'category',
      data: ['广州南→深圳北', '上海虹桥→杭州东', '北京南→上海虹桥', '南京南→杭州东', '北京南→南京南']
    },
    series: [{
      name: '订单数',
      type: 'bar',
      data: [820, 932, 1201, 1290, 1490],
      barWidth: '60%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#83bff6' },
          { offset: 0.5, color: '#188df0' },
          { offset: 1, color: '#188df0' }
        ])
      }
    }]
  })
}

const initRevenueChart = () => {
  if (!revenueChartRef.value) return
  const chart = echarts.init(revenueChartRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: '5%', left: 'center' },
    series: [{
      name: '收入构成',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false, position: 'center' },
      emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
      labelLine: { show: false },
      data: [
        { value: 1048, name: '商务座', itemStyle: { color: '#E6A23C' } },
        { value: 735, name: '一等座', itemStyle: { color: '#409EFF' } },
        { value: 1580, name: '二等座', itemStyle: { color: '#67C23A' } },
        { value: 484, name: '无座', itemStyle: { color: '#909399' } }
      ]
    }]
  })
}

onMounted(() => {
  fetchStats()
  nextTick(() => {
    fetchChartData()
    setInterval(() => {
      currentTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')
    }, 1000)
    window.addEventListener('resize', () => {
      orderChartRef.value && echarts.getInstanceByDom(orderChartRef.value)?.resize()
      statusChartRef.value && echarts.getInstanceByDom(statusChartRef.value)?.resize()
      routeChartRef.value && echarts.getInstanceByDom(routeChartRef.value)?.resize()
      revenueChartRef.value && echarts.getInstanceByDom(revenueChartRef.value)?.resize()
    })
  })
})
</script>

<style scoped>
.dashboard-page {
  padding: 0;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

/* 页面头部 */
.page-header {
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 50%, #3d7ab5 100%);
  padding: 24px 24px;
  margin: -20px -20px 20px -20px;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-text {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: 700;
  color: #fff;
  margin: 0;
}

.page-subtitle {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 0 16px;
  padding-left: 16px;
  border-left: 1px solid rgba(255, 255, 255, 0.3);
}

.header-time {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  font-size: 14px;
  background: rgba(255, 255, 255, 0.15);
  padding: 8px 16px;
  border-radius: 8px;
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-card-train { border-left: 4px solid #667eea; }
.stat-card-order { border-left: 4px solid #f56c6c; }
.stat-card-passenger { border-left: 4px solid #409EFF; }
.stat-card-revenue { border-left: 4px solid #67C23A; }

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
}

.stat-card-train .stat-icon { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-card-order .stat-icon { background: linear-gradient(135deg, #f56c6c 0%, #e74c3c 100%); }
.stat-card-passenger .stat-icon { background: linear-gradient(135deg, #409EFF 0%, #3a8ee6 100%); }
.stat-card-revenue .stat-icon { background: linear-gradient(135deg, #67C23A 0%, #52c41a 100%); }

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: 14px;
  color: #888;
  margin-bottom: 6px;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a1a;
}

.stat-trend {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  padding: 8px 12px;
  border-radius: 8px;
}

.stat-trend.trend-up {
  background: #f0f9ff;
  color: #67C23A;
}

.stat-trend.trend-down {
  background: #fef0f0;
  color: #F56C6C;
}

/* 图表卡片 */
.charts-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 12px;
}

.chart-card :deep(.el-card__header) {
  background: #f8f9fa;
  border-bottom: none;
  padding: 16px 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.header-left .el-icon {
  color: #409EFF;
  font-size: 20px;
}

.chart {
  height: 320px;
  width: 100%;
}

/* 快捷操作 */
.quick-actions-card {
  border-radius: 12px;
}

.quick-actions-card :deep(.el-card__header) {
  background: #f8f9fa;
  border-bottom: none;
  padding: 16px 20px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px;
  border-radius: 12px;
  background: #f8f9fa;
  cursor: pointer;
  transition: all 0.3s;
  gap: 12px;
}

.action-item:hover {
  background: #f0f2f5;
  transform: translateY(-4px);
}

.action-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  color: #fff;
}

.action-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}
</style>
