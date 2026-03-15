<template>
  <div class="ticket-query-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><Ticket /></el-icon>
            余票查询
          </h1>
          <p class="page-subtitle">实时查询列车余票信息，快速购票</p>
        </div>
        <div class="header-decoration">
          <div class="ticket-icon-large">🎫</div>
        </div>
      </div>
    </div>

    <el-card class="query-card" shadow="never">
      <!-- 搜索区域 -->
      <div class="search-section">
        <div class="search-title">
          <el-icon><Search /></el-icon>
          <span>查询条件</span>
        </div>
        <el-form :inline="true" :model="queryForm" class="search-form" size="large">
          <el-form-item label="出发站">
            <el-input
              v-model="queryForm.fromStation"
              placeholder="如 北京南"
              clearable
              prefix-icon="Location"
              style="width: 180px"
            />
          </el-form-item>
          <el-form-item label="到达站">
            <el-input
              v-model="queryForm.toStation"
              placeholder="如 上海虹桥"
              clearable
              prefix-icon="Location"
              style="width: 180px"
            />
          </el-form-item>
          <el-form-item label="出发日期">
            <el-date-picker
              v-model="queryForm.trainDate"
              type="date"
              placeholder="选择日期"
              :disabled-date="disabledDate"
              style="width: 180px"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch" :loading="loading" class="search-btn">
              <el-icon><Search /></el-icon> 查询余票
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 结果表格 -->
      <div class="table-section" v-loading="loading">
        <!-- 结果统计 -->
        <div class="result-summary" v-if="tableData.length > 0">
          <el-icon><CircleCheck /></el-icon>
          <span>已找到 <strong>{{ tableData.length }}</strong> 条余票信息</span>
        </div>

        <el-table
          :data="tableData"
          border
          stripe
          class="ticket-table"
          :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }"
          :cell-style="{ padding: '12px 0' }"
          row-key="trainId"
          :expand-row-keys="expandedRowKeys"
          @expand-change="handleExpandChange"
        >
          <el-table-column type="expand" :width="70" align="center">
            <template #default="{ row, $index }">
              <div class="expand-content">
                <div class="expand-header">
                  <el-icon><Ticket /></el-icon>
                  <span>车次详情：{{ row.trainCode }}</span>
                </div>
                <div class="expand-body">
                  <div class="detail-row">
                    <div class="detail-item">
                      <span class="detail-label"><el-icon><Clock /></el-icon> 发车时间</span>
                      <span class="detail-value">{{ row.departureTime }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label"><el-icon><Clock /></el-icon> 到达时间</span>
                      <span class="detail-value">{{ row.arrivalTime }}</span>
                    </div>
                  </div>
                  <div class="detail-row">
                    <div class="detail-item">
                      <span class="detail-label"><el-icon><Location /></el-icon> 出发站</span>
                      <span class="detail-value highlight">{{ row.fromStation }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label"><el-icon><Location /></el-icon> 到达站</span>
                      <span class="detail-value highlight">{{ row.toStation }}</span>
                    </div>
                  </div>
                  <div class="detail-row">
                    <div class="detail-item">
                      <span class="detail-label"><el-icon><Van /></el-icon> 座位类型</span>
                      <span class="detail-value">
                        <el-tag :type="getSeatTypeTag(row.seatType)" size="small" round>
                          {{ row.seatTypeName }}
                        </el-tag>
                      </span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label"><el-icon><ShoppingCart /></el-icon> 余票数量</span>
                      <span class="detail-value">
                        <el-tag
                          :type="row.availableStock > 10 ? 'success' : row.availableStock > 0 ? 'warning' : 'danger'"
                          size="small"
                          effect="dark"
                        >
                          {{ row.availableStock > 0 ? row.availableStock : '无票' }}
                        </el-tag>
                      </span>
                    </div>
                  </div>
                  <div class="detail-row">
                    <div class="detail-item full-width">
                      <span class="detail-label"><el-icon><Money /></el-icon> 票价</span>
                      <span class="detail-value price-large">¥{{ row.price }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="trainCode" label="车次号" min-width="100" align="center">
            <template #default="{ row }">
              <span class="train-code-text">{{ row.trainCode }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="fromStation" label="出发站" min-width="130" align="center">
            <template #default="{ row }">
              <span class="station-text"><el-icon><Location /></el-icon> {{ row.fromStation }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="toStation" label="到达站" min-width="130" align="center">
            <template #default="{ row }">
              <span class="station-text"><el-icon><Location /></el-icon> {{ row.toStation }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="departureTime" label="发车时间" min-width="110" align="center">
            <template #default="{ row }">
              <span class="time-text dept">{{ row.departureTime }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="arrivalTime" label="到达时间" min-width="110" align="center">
            <template #default="{ row }">
              <span class="time-text arrival">{{ row.arrivalTime }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="seatTypeName" label="座位类型" min-width="120" align="center">
            <template #default="{ row }">
              <el-tag :type="getSeatTypeTag(row.seatType)" size="small" round>
                {{ row.seatTypeName }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="availableStock" label="余票数量" min-width="110" align="center">
            <template #default="{ row }">
              <el-tag
                :type="row.availableStock > 10 ? 'success' : row.availableStock > 0 ? 'warning' : 'danger'"
                size="small"
                effect="light"
              >
                {{ row.availableStock > 0 ? row.availableStock : '无票' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="price" label="票价" min-width="100" align="center">
            <template #default="{ row }">
              <span class="price-text">¥{{ row.price }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" min-width="120" fixed="right" align="center">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="default"
                @click="handleBook(row)"
                :disabled="row.availableStock === 0"
                class="book-btn"
              >
                {{ row.availableStock === 0 ? '无票' : '预订' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 空状态 -->
        <el-empty
          v-if="!loading && tableData.length === 0"
          description="暂无余票信息，请更换查询条件"
          :image-size="120"
        >
          <div class="empty-actions">
            <el-button type="primary" @click="handleUseDefault">使用默认查询</el-button>
            <el-button @click="handleReset">重置条件</el-button>
          </div>
        </el-empty>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Ticket, Search, Location, CircleCheck, Clock, Van, ShoppingCart, Money } from '@element-plus/icons-vue'
import { getTicketStock } from '@/api'
import dayjs from 'dayjs'

const router = useRouter()

const queryForm = reactive({
  fromStation: '北京南',
  toStation: '上海虹桥',
  trainDate: dayjs().format('YYYY-MM-DD')
})

const loading = ref(false)
const tableData = ref([])
const expandedRowKeys = ref([])

const handleExpandChange = (row, expandedRows) => {
  expandedRowKeys.value = expandedRows.map(item => item.trainId)
}

const disabledDate = (date) => {
  return date.getTime() < Date.now() - 86400000
}

const handleSearch = async () => {
  if (!queryForm.fromStation || !queryForm.toStation) {
    ElMessage.warning('请输入出发站和到达站')
    return
  }

  loading.value = true
  try {
    const trainDate = typeof queryForm.trainDate === 'string'
      ? queryForm.trainDate
      : dayjs(queryForm.trainDate).format('YYYY-MM-DD')

    const res = await getTicketStock({
      fromStation: queryForm.fromStation,
      toStation: queryForm.toStation,
      trainDate
    })
    tableData.value = res.data || []
    if (tableData.value.length === 0) {
      ElMessage.info('暂无余票信息')
    } else {
      ElMessage.success(`查询到 ${tableData.value.length} 条余票信息`)
    }
  } catch (error) {
    console.error('查询错误:', error)
    ElMessage.error('查询失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const handleBook = (row) => {
  router.push({
    path: '/orders/confirm',
    query: {
      trainId: row.trainId,
      trainCode: row.trainCode,
      fromStation: row.fromStation,
      toStation: row.toStation,
      seatType: row.seatType,
      price: row.price
    }
  })
}

const handleUseDefault = () => {
  queryForm.fromStation = '北京南'
  queryForm.toStation = '上海虹桥'
  queryForm.trainDate = dayjs().format('YYYY-MM-DD')
  handleSearch()
}

const handleReset = () => {
  queryForm.fromStation = ''
  queryForm.toStation = ''
  queryForm.trainDate = dayjs().format('YYYY-MM-DD')
  tableData.value = []
}

const getSeatTypeTag = (seatType) => {
  const tags = { 1: 'success', 2: 'primary', 3: 'danger', 4: 'warning', 5: '', 6: '' }
  return tags[seatType] || 'info'
}

onMounted(() => {
  // 可选：自动执行一次默认查询
  // handleSearch()
})
</script>

<style scoped>
.ticket-query-page {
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

.page-title .el-icon {
  font-size: 32px;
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

.ticket-icon-large {
  font-size: 64px;
  animation: ticket-float 3s ease-in-out infinite;
}

@keyframes ticket-float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-10px) rotate(5deg); }
}

/* 查询卡片 */
.query-card {
  border-radius: 16px;
  overflow: hidden;
}

/* 搜索区域 */
.search-section {
  background: linear-gradient(135deg, #f8f9fa 0%, #f0f2f5 100%);
  padding: 24px;
  border-radius: 12px;
  margin-bottom: 20px;
}

.search-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

.search-title .el-icon {
  color: #409EFF;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.search-form .el-form-item {
  margin-bottom: 0;
}

.search-form .el-form-item__label {
  font-weight: 500;
  color: #525c6b;
}

.search-btn {
  height: 40px;
  padding: 0 24px;
  background: linear-gradient(135deg, #409EFF 0%, #3a8ee6 100%);
  border: none;
  font-weight: 500;
}

/* 结果统计 */
.result-summary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 0;
  color: #525c6b;
  font-size: 14px;
}

.result-summary .el-icon {
  color: #67C23A;
  font-size: 18px;
}

.result-summary strong {
  color: #409EFF;
  font-size: 18px;
}

/* 表格区域 */
.table-section {
  background: #fff;
  border-radius: 12px;
  padding: 0;
  width: 100%;
  overflow: hidden;
}

.ticket-table {
  font-size: 14px;
  width: 100%;
}

.ticket-table :deep(.el-table__inner-wrapper) {
  width: 100%;
}

.ticket-table :deep(.el-table__cell) {
  padding: 12px 0;
}

.train-code-text {
  font-weight: 600;
  color: #1a1a1a;
  font-size: 15px;
}

.station-text {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #525c6b;
}

.time-text {
  font-family: 'Courier New', monospace;
  font-weight: 500;
}

.time-text.dept {
  color: #67C23A;
}

.time-text.arrival {
  color: #409EFF;
}

.price-text {
  color: #f56c6c;
  font-weight: 600;
  font-size: 15px;
}

.book-btn {
  min-width: 60px;
}

/* 空状态 */
.empty-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

/* 展开内容样式 */
.expand-content {
  padding: 20px 24px;
  background: linear-gradient(135deg, #f8f9fa 0%, #fafbfc 100%);
  border-radius: 8px;
  margin: 0 12px;
}

.expand-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #1e3a5f;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px dashed #e0e6ed;
}

.expand-header .el-icon {
  color: #409EFF;
  font-size: 18px;
}

.expand-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-row {
  display: flex;
  gap: 24px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.detail-item.full-width {
  flex: none;
  width: 100%;
  justify-content: center;
  padding-top: 8px;
  border-top: 1px dashed #e0e6ed;
}

.detail-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
  min-width: 80px;
}

.detail-label .el-icon {
  font-size: 16px;
}

.detail-value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.detail-value.highlight {
  color: #1e3a5f;
  font-weight: 600;
}

.detail-value.price-large {
  font-size: 20px;
  color: #f56c6c;
  font-weight: 700;
}

/* 表格展开箭头优化 */
.ticket-table :deep(.el-table__expand-icon) {
  font-size: 14px;
  color: #409EFF;
  transition: all 0.3s ease;
  cursor: pointer;
}

.ticket-table :deep(.el-table__expand-icon.el-table__expand-icon--expanded) {
  color: #67C23A;
  transform: rotate(90deg);
}

.ticket-table :deep(.el-table__expand-column .el-table__cell) {
  background: #f5f7fa;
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

  .search-form {
    flex-direction: column;
  }

  .search-form .el-form-item {
    width: 100%;
  }
}
</style>
