<template>
  <div class="order-manage-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><Document /></el-icon>
            订单管理
          </h1>
          <p class="page-subtitle">查看和管理所有订单记录</p>
        </div>
        <el-button type="success" @click="handleExport" class="export-btn">
          <el-icon><Download /></el-icon> 导出订单
        </el-button>
      </div>
    </div>

    <el-card class="order-card" shadow="never">
      <!-- 状态筛选 -->
      <div class="filter-section">
        <div class="filter-label">
          <el-icon><Filter /></el-icon>
          订单状态：
        </div>
        <el-radio-group v-model="statusFilter" class="status-filter" @change="fetchData">
          <el-radio-button :label="null">
            <el-icon><Grid /></el-icon> 全部
          </el-radio-button>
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
            <el-icon><CircleClose /></el-icon> 已取消
          </el-radio-button>
          <el-radio-button :label="4">
            <el-icon><RefreshLeft /></el-icon> 已退票
          </el-radio-button>
        </el-radio-group>
      </div>

      <!-- 表格 -->
      <el-table
        :data="tableData"
        v-loading="loading"
        border
        stripe
        class="order-table"
        header-cell-class-name="table-header-cell"
      >
        <el-table-column prop="orderNo" label="订单号" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="order-no">{{ row.orderNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="用户 ID" width="85" align="center" />
        <el-table-column prop="trainCode" label="车次" width="90" align="center">
          <template #default="{ row }">
            <span class="train-code">{{ row.trainCode }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="fromStation" label="出发站" width="100" align="center" />
        <el-table-column prop="toStation" label="到达站" width="100" align="center" />
        <el-table-column prop="trainDate" label="乘车日期" width="110" align="center" />
        <el-table-column prop="totalAmount" label="金额" width="90" align="center">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderStatus" label="状态" width="95" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.orderStatus)" size="small" effect="light">
              {{ getStatusName(row.orderStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="160" align="center" />
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">
              <el-icon><View /></el-icon> 详情
            </el-button>
            <el-button
              type="warning"
              link
              @click="handleRefund(row)"
              v-if="row.orderStatus === 1 || row.orderStatus === 2"
            >
              <el-icon><RefreshLeft /></el-icon> 退票
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @current-change="fetchData"
        @size-change="fetchData"
        class="pagination"
      />
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="750px" class="order-detail-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon><Document /></el-icon>
          订单详情
        </div>
      </template>
      <el-descriptions :column="2" border v-if="currentOrder" class="order-descriptions">
        <el-descriptions-item label="订单号" :span="2">
          <span class="order-no">{{ currentOrder.orderNo }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="用户 ID">{{ currentOrder.userId }}</el-descriptions-item>
        <el-descriptions-item label="车次">
          <span class="train-code">{{ currentOrder.trainCode }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="出发站">{{ currentOrder.fromStation }}</el-descriptions-item>
        <el-descriptions-item label="到达站">{{ currentOrder.toStation }}</el-descriptions-item>
        <el-descriptions-item label="乘车日期">{{ currentOrder.trainDate }}</el-descriptions-item>
        <el-descriptions-item label="发车时间">{{ currentOrder.departureTime }}</el-descriptions-item>
        <el-descriptions-item label="到达时间">{{ currentOrder.arrivalTime }}</el-descriptions-item>
        <el-descriptions-item label="金额">
          <span class="price-text">¥{{ currentOrder.totalAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="票数">{{ currentOrder.ticketCount }} 张</el-descriptions-item>
        <el-descriptions-item label="座位类型">{{ getSeatTypeName(currentOrder.seatType) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOrder.orderStatus)" size="small">
            {{ getStatusName(currentOrder.orderStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ currentOrder.createTime }}</el-descriptions-item>
        <el-descriptions-item label="支付时间" v-if="currentOrder.paymentTime">
          {{ currentOrder.paymentTime }}
        </el-descriptions-item>
        <el-descriptions-item label="退票金额" v-if="currentOrder.refundAmount">
          <span class="price-text">¥{{ currentOrder.refundAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="退票时间" v-if="currentOrder.refundTime">
          {{ currentOrder.refundTime }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 退票确认对话框 -->
    <el-dialog v-model="refundVisible" title="退票确认" width="500px" class="refund-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon><WarningFilled /></el-icon>
          退票确认
        </div>
      </template>
      <el-form :model="refundForm" label-width="100px">
        <el-form-item label="订单号">
          <span class="order-no">{{ refundForm.orderNo }}</span>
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
        <el-button type="primary" @click="confirmRefund" :loading="refundLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllOrders, refundOrder } from '@/api'
import request from '@/utils/request'
import {
  Document, Download, Filter, Grid, Clock, CircleCheck, Ticket,
  CircleClose, RefreshLeft, View, WarningFilled
} from '@element-plus/icons-vue'

const statusFilter = ref(null)
const loading = ref(false)
const tableData = ref([])
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})
const detailVisible = ref(false)
const currentOrder = ref(null)
const refundVisible = ref(false)
const refundLoading = ref(false)
const refundForm = reactive({
  orderNo: '',
  refundType: 4,
  reason: ''
})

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

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAllOrders({
      status: statusFilter.value,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    if (res.code === 200) {
      tableData.value = res.data || []
      pagination.total = tableData.value.length
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取订单列表失败')
  } finally {
    loading.value = false
  }
}

const handleViewDetail = (row) => {
  currentOrder.value = row
  detailVisible.value = true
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
      fetchData()
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('退票失败')
  } finally {
    refundLoading.value = false
  }
}

// 导出订单数据
const handleExport = async () => {
  try {
    const res = await request({
      url: '/order/export',
      method: 'get',
      params: { status: statusFilter.value },
      responseType: 'blob'
    })
    // 检查返回的是否为错误信息（可能是 text/plain）
    if (res.data.type === 'application/json') {
      const reader = new FileReader()
      reader.onload = async () => {
        const error = JSON.parse(reader.result)
        ElMessage.error(error.message || '导出失败')
      }
      reader.readAsText(res.data)
      return
    }
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `订单数据_${new Date().toISOString().split('T')[0]}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error(error)
    ElMessage.error('导出失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.order-manage-page {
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

.export-btn {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.3);
  color: #fff;
}

.export-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 卡片样式 */
.order-card {
  border-radius: 16px;
  overflow: hidden;
}

/* 状态筛选 */
.filter-section {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  margin: -20px -20px 20px -20px;
  border-bottom: 1px solid #e6e6e6;
}

.filter-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #1e3a5f;
  white-space: nowrap;
}

.filter-label .el-icon {
  color: #409EFF;
}

.status-filter {
  flex: 1;
}

.status-filter :deep(.el-radio-button__inner) {
  background: #fff;
  border-color: #dcdfe6;
  color: #606266;
  transition: all 0.3s;
}

.status-filter :deep(.el-radio-button__inner:hover) {
  color: #409EFF;
}

.status-filter :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, #409EFF 0%, #00C6FB 100%);
  border-color: #409EFF;
  color: #fff;
}

/* 表格样式 */
.order-table {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.table-header-cell) {
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecef 100%);
  color: #1a1a1a;
  font-weight: 600;
  font-size: 14px;
}

.order-no {
  font-family: 'Courier New', monospace;
  color: #409EFF;
  font-weight: 500;
}

.train-code {
  font-weight: 600;
  color: #1e3a5f;
  background: #f0f9ff;
  padding: 4px 8px;
  border-radius: 4px;
}

.amount-text {
  color: #f56c6c;
  font-weight: 600;
  font-family: 'DIN Alternate', 'Arial', sans-serif;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e6e6e6;
}

/* 对话框 */
.order-detail-dialog :deep(.el-dialog__header),
.refund-dialog :deep(.el-dialog__header) {
  padding: 20px 24px;
  border-bottom: 1px solid #e6e6e6;
}

.dialog-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}

.dialog-header .el-icon {
  color: #409EFF;
}

.order-descriptions {
  margin-top: 10px;
}

.order-descriptions :deep(.el-descriptions__label) {
  font-weight: 500;
  width: 100px;
}

.price-text {
  color: #f56c6c;
  font-weight: 600;
  font-size: 16px;
  font-family: 'DIN Alternate', 'Arial', sans-serif;
}

/* 响应式 */
@media (max-width: 1200px) {
  .filter-section {
    flex-direction: column;
    align-items: flex-start;
  }

  .status-filter {
    width: 100%;
  }
}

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

  .export-btn {
    width: 100%;
  }
}
</style>
