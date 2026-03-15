<template>
  <div class="order-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><Document /></el-icon>
            我的订单
          </h1>
          <p class="page-subtitle">查看和管理您的订单记录</p>
        </div>
        <div class="header-decoration">
          <div class="order-icon-large">📋</div>
        </div>
      </div>
    </div>

    <el-card class="order-card" shadow="never">
      <!-- 状态筛选 -->
      <div class="filter-section">
        <div class="filter-label">
          <el-icon><Filter /></el-icon>
          <span>订单状态：</span>
        </div>
        <el-radio-group v-model="statusFilter" size="large" @change="fetchOrders" class="filter-radio">
          <el-radio-button :label="null">全部</el-radio-button>
          <el-radio-button :label="0">
            <el-icon><Clock /></el-icon> 待支付
          </el-radio-button>
          <el-radio-button :label="1">
            <el-icon><CircleCheck /></el-icon> 已支付
          </el-radio-button>
          <el-radio-button :label="2">
            <el-icon><Ticket /></el-icon> 已出票
          </el-radio-button>
          <el-radio-button :label="3">
            <el-icon><Close /></el-icon> 已取消
          </el-radio-button>
          <el-radio-button :label="4">
            <el-icon><RefreshLeft /></el-icon> 已退票
          </el-radio-button>
        </el-radio-group>
      </div>

      <!-- 订单表格 -->
      <div class="table-section" v-loading="loading">
        <el-table
          :data="tableData"
          border
          stripe
          class="order-table"
          :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }"
        >
          <el-table-column prop="orderNo" label="订单号" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">
              <span class="order-no-text">{{ row.orderNo }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="trainCode" label="车次" width="90" align="center">
            <template #default="{ row }">
              <span class="train-code">{{ row.trainCode }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="fromStation" label="出发站" width="100" align="center" />
          <el-table-column prop="toStation" label="到达站" width="100" align="center" />
          <el-table-column prop="trainDate" label="乘车日期" width="110" align="center">
            <template #default="{ row }">
              <span class="date-text">{{ row.trainDate }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="ticketCount" label="票数" width="70" align="center" />
          <el-table-column prop="totalAmount" label="金额" width="90" align="center">
            <template #default="{ row }">
              <span class="amount-text">¥{{ row.totalAmount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="orderStatus" label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.orderStatus)" size="small" effect="light">
                {{ getStatusName(row.orderStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="下单时间" width="160" align="center" />
          <el-table-column label="操作" width="240" fixed="right" align="center">
            <template #default="{ row }">
              <div class="action-buttons">
                <el-button type="primary" link @click="handleViewDetail(row)">详情</el-button>
                <el-button
                  v-if="row.orderStatus === 0"
                  type="success"
                  link
                  @click="handlePay(row)"
                >支付</el-button>
                <el-button
                  v-if="row.orderStatus === 1 || row.orderStatus === 2"
                  type="warning"
                  link
                  @click="handleRefund(row)"
                >退票</el-button>
                <el-button
                  v-if="row.orderStatus === 1 || row.orderStatus === 2"
                  type="primary"
                  link
                  @click="handleChange(row)"
                >改签</el-button>
                <el-button
                  v-if="row.orderStatus === 0 || row.orderStatus === 1"
                  type="danger"
                  link
                  @click="handleCancel(row)"
                >取消</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <!-- 空状态 -->
        <el-empty v-if="!loading && tableData.length === 0" description="暂无订单记录" :image-size="120">
          <el-button type="primary" @click="$router.push('/tickets')">去购买车票</el-button>
        </el-empty>
      </div>
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="" width="720px" class="order-detail-dialog" :show-close="false">
      <template #header>
        <div class="dialog-header">
          <span class="dialog-title">订单详情</span>
          <el-button :icon="Close" circle @click="detailVisible = false" class="close-btn" />
        </div>
      </template>
      <el-descriptions :column="2" border v-if="currentOrder" class="order-descriptions">
        <el-descriptions-item label="订单号" label-align="center">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="车次" label-align="center">{{ currentOrder.trainCode }}</el-descriptions-item>
        <el-descriptions-item label="出发站" label-align="center">{{ currentOrder.fromStation }}</el-descriptions-item>
        <el-descriptions-item label="到达站" label-align="center">{{ currentOrder.toStation }}</el-descriptions-item>
        <el-descriptions-item label="乘车日期" label-align="center">{{ currentOrder.trainDate }}</el-descriptions-item>
        <el-descriptions-item label="发车时间" label-align="center">{{ currentOrder.departureTime }}</el-descriptions-item>
        <el-descriptions-item label="到达时间" label-align="center">{{ currentOrder.arrivalTime }}</el-descriptions-item>
        <el-descriptions-item label="票数" label-align="center">{{ currentOrder.ticketCount }}</el-descriptions-item>
        <el-descriptions-item label="座位类型" label-align="center">{{ getSeatTypeName(currentOrder.seatType) }}</el-descriptions-item>
        <el-descriptions-item label="金额" label-align="center">
          <span class="amount-text">¥{{ currentOrder.totalAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态" label-align="center">
          <el-tag :type="getStatusType(currentOrder.orderStatus)" size="small">
            {{ getStatusName(currentOrder.orderStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="下单时间" label-align="center">{{ currentOrder.createTime }}</el-descriptions-item>
        <el-descriptions-item label="支付时间" label-align="center" v-if="currentOrder.paymentTime">
          {{ currentOrder.paymentTime }}
        </el-descriptions-item>
        <el-descriptions-item label="退票金额" label-align="center" v-if="currentOrder.refundAmount">
          <span class="amount-text">¥{{ currentOrder.refundAmount }}</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 退票确认对话框 -->
    <el-dialog v-model="refundVisible" title="退票申请" width="480px" class="refund-dialog">
      <el-form :model="refundForm" label-width="90px">
        <el-form-item label="订单号">
          <span class="form-text">{{ refundForm.orderNo }}</span>
        </el-form-item>
        <el-form-item label="退票类型">
          <el-select v-model="refundForm.refundType" style="width: 100%">
            <el-option label="开车前 8 天以上（免手续费）" :value="1" />
            <el-option label="开车前 48 小时以上（5% 手续费）" :value="2" />
            <el-option label="开车前 24 小时以上（10% 手续费）" :value="3" />
            <el-option label="开车前不足 24 小时（20% 手续费）" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="退票原因">
          <el-input
            v-model="refundForm.reason"
            type="textarea"
            rows="3"
            placeholder="请输入退票原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmRefund" :loading="refundLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 改签对话框 -->
    <el-dialog v-model="changeVisible" title="改签申请" width="580px" class="change-dialog">
      <el-form :model="changeForm" label-width="90px">
        <el-form-item label="原订单">
          <span class="form-text">{{ changeForm.orderNo }}</span>
        </el-form-item>
        <el-form-item label="新车次">
          <el-input v-model="changeForm.newTrainCode" placeholder="车次号" style="width: 120px" />
          <el-button type="primary" @click="searchTrain" style="margin-left: 10px">
            <el-icon><Search /></el-icon> 查询
          </el-button>
        </el-form-item>
        <el-form-item label="乘车日期">
          <el-date-picker
            v-model="changeForm.newTrainDate"
            type="date"
            placeholder="选择日期"
            style="width: 180px"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="出发站">
              <el-input v-model="changeForm.newFromStation" placeholder="出发站" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="到达站">
              <el-input v-model="changeForm.newToStation" placeholder="到达站" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="座位类型">
          <el-select v-model="changeForm.newSeatType" style="width: 150px">
            <el-option label="二等座" :value="1" />
            <el-option label="一等座" :value="2" />
            <el-option label="商务座" :value="3" />
            <el-option label="硬座" :value="4" />
            <el-option label="硬卧" :value="5" />
            <el-option label="软卧" :value="6" />
          </el-select>
        </el-form-item>
        <el-alert
          v-if="priceDifference !== null"
          :title="priceDifference >= 0 ? `需补差价：¥${priceDifference}` : `将退还：¥${Math.abs(priceDifference)}`"
          :type="priceDifference >= 0 ? 'warning' : 'success'"
          show-icon
          :closable="false"
        />
      </el-form>
      <template #footer>
        <el-button @click="changeVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmChange" :loading="changeLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Document, Filter, Clock, CircleCheck, Ticket, Close, RefreshLeft,
  Search
} from '@element-plus/icons-vue'
import { getOrderList, payOrder, cancelOrder, refundOrder, changeOrder, getTicketStock } from '@/api'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const userStore = useUserStore()
const statusFilter = ref(null)
const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const currentOrder = ref(null)

const refundVisible = ref(false)
const refundLoading = ref(false)
const refundForm = reactive({
  orderNo: '',
  refundType: 4,
  reason: ''
})

const changeVisible = ref(false)
const changeLoading = ref(false)
const changeForm = reactive({
  orderNo: '',
  newTrainId: null,
  newTrainCode: '',
  newTrainDate: dayjs().format('YYYY-MM-DD'),
  newFromStation: '',
  newToStation: '',
  newSeatType: 1,
  price: 0
})
const priceDifference = ref(null)

const fetchOrders = async () => {
  loading.value = true
  try {
    const params = {}
    if (statusFilter.value !== null) {
      params.status = statusFilter.value
    }
    const res = await getOrderList(params)
    tableData.value = res.data || []
  } catch (error) {
    console.error(error)
    ElMessage.error('加载订单失败')
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'success', 3: 'info', 4: 'danger', 5: 'info' }
  return types[status] || 'info'
}

const getStatusName = (status) => {
  const names = { 0: '待支付', 1: '已支付', 2: '已出票', 3: '已取消', 4: '已退票', 5: '已改签' }
  return names[status] || '未知'
}

const getSeatTypeName = (seatType) => {
  const names = { 1: '二等座', 2: '一等座', 3: '商务座', 4: '硬座', 5: '硬卧', 6: '软卧' }
  return names[seatType] || '未知'
}

const handleViewDetail = (row) => {
  currentOrder.value = row
  detailVisible.value = true
}

const handlePay = async (row) => {
  try {
    await ElMessageBox.confirm('确认支付该订单吗？', '支付确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await payOrder(row.orderNo, 1)
    ElMessage.success('支付成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
      ElMessage.error('支付失败')
    }
  }
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确认取消该订单吗？', '取消确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrder(row.orderNo, '用户主动取消')
    ElMessage.success('取消成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
      ElMessage.error('取消失败')
    }
  }
}

const handleRefund = (row) => {
  refundForm.orderNo = row.orderNo
  refundForm.refundType = 4
  refundForm.reason = ''
  refundVisible.value = true
}

const confirmRefund = async () => {
  refundLoading.value = true
  try {
    const res = await refundOrder(refundForm.orderNo, refundForm.refundType, refundForm.reason)
    if (res.code === 200) {
      ElMessage.success('退票成功')
      refundVisible.value = false
      fetchOrders()
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('退票失败')
  } finally {
    refundLoading.value = false
  }
}

const handleChange = (row) => {
  changeForm.orderNo = row.orderNo
  changeForm.newTrainId = row.trainId
  changeForm.newTrainCode = row.trainCode
  changeForm.newFromStation = row.fromStation
  changeForm.newToStation = row.toStation
  changeForm.newSeatType = row.seatType
  changeForm.newTrainDate = row.trainDate
  priceDifference.value = null
  changeVisible.value = true
}

const searchTrain = async () => {
  try {
    const res = await getTicketStock({
      fromStation: changeForm.newFromStation,
      toStation: changeForm.newToStation,
      trainDate: changeForm.newTrainDate
    })
    if (res.data && res.data.length > 0) {
      const train = res.data.find(t => t.trainCode === changeForm.newTrainCode)
      if (train) {
        changeForm.newTrainId = train.trainId
        changeForm.price = train.price
        const currentOrder = tableData.value.find(o => o.orderNo === changeForm.orderNo)
        if (currentOrder) {
          priceDifference.value = (train.price - currentOrder.totalAmount / currentOrder.ticketCount).toFixed(2)
        }
        ElMessage.success('找到车次')
      } else {
        ElMessage.warning('未找到指定车次')
      }
    } else {
      ElMessage.warning('暂无余票信息')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('查询失败')
  }
}

const confirmChange = async () => {
  if (!changeForm.newTrainId) {
    ElMessage.warning('请先查询并选择新车次')
    return
  }
  changeLoading.value = true
  try {
    await changeOrder(changeForm.orderNo, {
      newTrainId: changeForm.newTrainId,
      newTrainDate: changeForm.newTrainDate,
      newFromStation: changeForm.newFromStation,
      newToStation: changeForm.newToStation,
      newSeatType: changeForm.newSeatType
    })
    ElMessage.success('改签成功')
    changeVisible.value = false
    fetchOrders()
  } catch (error) {
    console.error(error)
    ElMessage.error('改签失败')
  } finally {
    changeLoading.value = false
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order-list-page {
  padding: 0;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

/* 页面头部 */
.page-header {
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 50%, #3d7ab5 100%);
  padding: 30px 24px;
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
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  margin: 0;
}

.page-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 0 16px;
  padding-left: 16px;
  border-left: 1px solid rgba(255, 255, 255, 0.3);
}

.header-decoration {
  display: flex;
  align-items: center;
}

.order-icon-large {
  font-size: 64px;
  animation: order-float 3s ease-in-out infinite;
}

@keyframes order-float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-10px) rotate(5deg); }
}

/* 订单卡片 */
.order-card {
  border-radius: 16px;
  overflow: hidden;
}

/* 筛选区域 */
.filter-section {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #f8f9fa 0%, #f0f2f5 100%);
  border-radius: 12px;
  margin-bottom: 20px;
}

.filter-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #333;
  flex-shrink: 0;
}

.filter-label .el-icon {
  color: #409EFF;
}

.filter-radio {
  flex: 1;
}

.filter-radio :deep(.el-radio-button__inner) {
  border-radius: 8px;
  padding: 10px 16px;
  font-weight: 500;
}

.filter-radio :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, #409EFF 0%, #3a8ee6 100%);
  border-color: #409EFF;
}

/* 表格区域 */
.table-section {
  background: #fff;
  border-radius: 12px;
  padding: 0;
}

.order-table {
  font-size: 14px;
}

.order-no-text {
  font-family: 'Courier New', monospace;
  color: #525c6b;
}

.train-code {
  font-weight: 600;
  color: #1a1a1a;
}

.date-text {
  color: #666;
}

.amount-text {
  color: #f56c6c;
  font-weight: 600;
  font-size: 15px;
}

.action-buttons {
  display: flex;
  gap: 4px;
  justify-content: center;
  flex-wrap: wrap;
}

/* 对话框样式 */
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

.order-descriptions {
  margin-top: 16px;
}

.order-descriptions :deep(.el-descriptions__label) {
  font-weight: 500;
  width: 100px;
}

.form-text {
  color: #333;
  font-weight: 500;
}

/* 响应式 */
@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    gap: 20px;
  }

  .page-subtitle {
    margin: 8px 0 0 0;
    padding: 8px 0 0 0;
    border: none;
    border-top: 1px solid rgba(255, 255, 255, 0.3);
  }

  .filter-section {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-radio {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
}
</style>
