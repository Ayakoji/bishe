<template>
  <div class="train-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><Guide /></el-icon>
            车次查询
          </h1>
          <p class="page-subtitle">查询全国铁路列车时刻表</p>
        </div>
        <div class="header-decoration">
          <div class="train-icon-large">🚄</div>
        </div>
      </div>
    </div>

    <el-card class="search-card" shadow="never">
      <!-- 搜索区域 -->
      <div class="search-section">
        <el-form :inline="true" :model="queryForm" class="search-form" size="large">
          <el-form-item label="车次号">
            <el-input
              v-model="queryForm.trainCode"
              placeholder="如 G101"
              clearable
              prefix-icon="Search"
              style="width: 180px"
            />
          </el-form-item>
          <el-form-item label="始发站">
            <el-input
              v-model="queryForm.startStation"
              placeholder="如 北京南"
              clearable
              prefix-icon="Location"
              style="width: 180px"
            />
          </el-form-item>
          <el-form-item label="终点站">
            <el-input
              v-model="queryForm.endStation"
              placeholder="如 上海虹桥"
              clearable
              prefix-icon="Location"
              style="width: 180px"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch" :loading="loading" class="search-btn">
              <el-icon><Search /></el-icon> 查询
            </el-button>
            <el-button @click="handleReset" class="reset-btn">
              <el-icon><Refresh /></el-icon> 重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 结果表格 -->
      <div class="table-section" v-loading="loading">
        <el-table
          :data="tableData"
          border
          stripe
          class="train-table"
          :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }"
          :cell-style="{ padding: '12px 0' }"
        >
          <el-table-column prop="trainCode" label="车次号" width="110" align="center">
            <template #default="{ row }">
              <span class="train-code-text">{{ row.trainCode }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="trainType" label="类型" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getTrainTypeTag(row.trainType)" size="small" round>
                {{ getTrainTypeName(row.trainType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="startStation" label="始发站" width="130" align="center">
            <template #default="{ row }">
              <span class="station-text"><el-icon><Location /></el-icon> {{ row.startStation }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="endStation" label="终点站" width="130" align="center">
            <template #default="{ row }">
              <span class="station-text"><el-icon><Location /></el-icon> {{ row.endStation }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="startTime" label="发车时间" width="110" align="center">
            <template #default="{ row }">
              <span class="time-text">{{ row.startTime }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="endTime" label="到达时间" width="110" align="center">
            <template #default="{ row }">
              <span class="time-text">{{ row.endTime }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="duration" label="运行时长" align="center" min-width="120">
            <template #default="{ row }">
              <span class="duration-text">{{ formatDuration(row.duration) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right" align="center">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleViewDetail(row)" class="action-btn">
                <el-icon><View /></el-icon> 详情
              </el-button>
              <el-button type="success" link @click="handleQueryTicket(row)" class="action-btn">
                <el-icon><Ticket /></el-icon> 查余票
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="pagination.pageNum"
            v-model:page-size="pagination.pageSize"
            :total="pagination.total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="handlePageChange"
            @size-change="handleSizeChange"
            class="custom-pagination"
          />
        </div>

        <!-- 空状态 -->
        <el-empty v-if="!loading && tableData.length === 0" description="暂无车次信息">
          <el-button type="primary" @click="handleReset">查看全部车次</el-button>
        </el-empty>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Guide, Search, Location, Refresh, View, Ticket } from '@element-plus/icons-vue'
import { getTrainList } from '@/api'

const router = useRouter()

const queryForm = reactive({
  trainCode: '',
  startStation: '',
  endStation: ''
})

const loading = ref(false)
const tableData = ref([])
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getTrainList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...queryForm
    })
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  queryForm.trainCode = ''
  queryForm.startStation = ''
  queryForm.endStation = ''
  pagination.pageNum = 1
  fetchData()
}

const handlePageChange = (page) => {
  pagination.pageNum = page
  fetchData()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.pageNum = 1
  fetchData()
}

const getTrainTypeTag = (type) => {
  const tags = { 1: 'success', 2: 'primary', 3: 'warning', 4: 'info' }
  return tags[type] || 'info'
}

const getTrainTypeName = (type) => {
  const names = { 1: '高铁', 2: '动车', 3: '普快', 4: '特快' }
  return names[type] || '未知'
}

const formatDuration = (minutes) => {
  if (!minutes) return '-'
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  return `${h}小时${m}分`
}

const handleViewDetail = (row) => {
  console.log('查看详情', row)
}

const handleQueryTicket = (row) => {
  router.push({
    path: '/tickets',
    query: {
      trainId: row.id,
      fromStation: row.startStation,
      toStation: row.endStation
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.train-list-page {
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

.train-icon-large {
  font-size: 64px;
  animation: train-move 3s ease-in-out infinite;
}

@keyframes train-move {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(10px); }
}

/* 搜索卡片 */
.search-card {
  border-radius: 16px;
  overflow: hidden;
}

.search-section {
  background: linear-gradient(135deg, #f8f9fa 0%, #f0f2f5 100%);
  padding: 24px;
  border-radius: 12px;
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.search-form .el-form-item {
  margin-bottom: 0;
}

.search-form .el-form-item__label {
  font-weight: 500;
  color: #525c6b;
}

.search-btn {
  background: linear-gradient(135deg, #409EFF 0%, #3a8ee6 100%);
  border: none;
}

.reset-btn {
  border-color: #e4e7ed;
}

/* 表格区域 */
.table-section {
  background: #fff;
  border-radius: 12px;
}

.train-table {
  font-size: 14px;
}

.train-table :deep(.el-table__cell) {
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
  color: #333;
  font-family: 'Courier New', monospace;
  font-weight: 500;
}

.duration-text {
  color: #666;
  font-size: 13px;
}

.action-btn {
  font-size: 13px;
  padding: 4px 8px;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 20px 0;
}

.custom-pagination :deep(.el-pagination__total) {
  color: #888;
}

.custom-pagination :deep(.el-pager li) {
  border-radius: 6px;
}

.custom-pagination :deep(.el-pager li.active) {
  background: linear-gradient(135deg, #409EFF 0%, #3a8ee6 100%);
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
