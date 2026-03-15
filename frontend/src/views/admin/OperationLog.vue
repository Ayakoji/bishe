<template>
  <div class="operation-log-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><Document /></el-icon>
            操作日志
          </h1>
          <p class="page-subtitle">查看系统操作记录和日志详情</p>
        </div>
        <el-button type="warning" @click="handleClean" class="clean-btn">
          <el-icon><Delete /></el-icon> 清理日志
        </el-button>
      </div>
    </div>

    <el-card class="log-card" shadow="never">
      <!-- 搜索栏 -->
      <div class="search-section">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="操作人">
            <el-input
              v-model="searchForm.operator"
              placeholder="请输入操作人"
              clearable
              prefix-icon="Search"
              style="width: 150px"
            />
          </el-form-item>
          <el-form-item label="模块">
            <el-select
              v-model="searchForm.module"
              placeholder="请选择模块"
              clearable
              @change="handleSearch"
              style="width: 130px"
            >
              <el-option label="用户管理" value="用户管理" />
              <el-option label="车次管理" value="车次管理" />
              <el-option label="站点管理" value="站点管理" />
              <el-option label="订单管理" value="订单管理" />
              <el-option label="乘客管理" value="乘客管理" />
              <el-option label="公告管理" value="公告管理" />
              <el-option label="黑名单管理" value="黑名单管理" />
              <el-option label="日志管理" value="日志管理" />
            </el-select>
          </el-form-item>
          <el-form-item label="操作方法">
            <el-input
              v-model="searchForm.operation"
              placeholder="请输入操作方法"
              clearable
              style="width: 150px"
            />
          </el-form-item>
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="dateRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 240px"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon> 查询
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon> 重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 表格 -->
      <el-table
        :data="tableData"
        border
        stripe
        v-loading="loading"
        class="log-table"
        header-cell-class-name="table-header-cell"
      >
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column prop="operator" label="操作人" width="100" align="center">
          <template #default="{ row }">
            <div class="operator-name">
              <el-icon><User /></el-icon>
              {{ row.operator }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="module" label="模块" width="110" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="light">{{ row.module }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operation" label="操作方法" width="130" show-overflow-tooltip />
        <el-table-column prop="requestMethod" label="请求方法" width="95" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.requestMethod === 'GET' ? 'success' : row.requestMethod === 'POST' ? 'primary' : row.requestMethod === 'PUT' ? 'warning' : 'danger'"
              size="small"
              effect="light"
            >
              {{ row.requestMethod }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestUri" label="请求 URI" min-width="160" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP 地址" width="140" align="center">
          <template #default="{ row }">
            <span class="ip-text">{{ row.ipAddress }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="costTime" label="耗时 (ms)" width="95" sortable align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.costTime < 100 ? 'success' : row.costTime < 500 ? 'warning' : 'danger'"
              size="small"
              effect="light"
            >
              <el-icon><Timer /></el-icon> {{ row.costTime }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="170" align="center" />
        <el-table-column label="操作" width="90" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">
              <el-icon><View /></el-icon> 详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="fetchData"
        @current-change="fetchData"
        class="pagination"
      />
    </el-card>

    <!-- 日志详情对话框 -->
    <el-dialog v-model="detailVisible" title="日志详情" width="850px" class="log-detail-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon><Document /></el-icon>
          日志详情
        </div>
      </template>
      <el-descriptions :column="2" border v-if="currentLog" class="log-descriptions">
        <el-descriptions-item label="操作人">{{ currentLog.operator }}</el-descriptions-item>
        <el-descriptions-item label="模块">
          <el-tag size="small">{{ currentLog.module }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="操作方法">{{ currentLog.operation }}</el-descriptions-item>
        <el-descriptions-item label="请求方法">
          <el-tag
            :type="currentLog.requestMethod === 'GET' ? 'success' : 'primary'"
            size="small"
          >
            {{ currentLog.requestMethod }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="请求 URI" :span="2" class="uri-cell">
          {{ currentLog.requestUri }}
        </el-descriptions-item>
        <el-descriptions-item label="IP 地址">
          <span class="ip-text">{{ currentLog.ipAddress }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="耗时">
          <el-tag :type="currentLog.costTime < 100 ? 'success' : 'warning'" size="small">
            {{ currentLog.costTime }} ms
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="响应状态">{{ currentLog.responseStatus }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ currentLog.createTime }}</el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <el-input
            v-model="currentLog.requestBody"
            type="textarea"
            :rows="6"
            readonly
            class="code-input"
          />
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 清理日志对话框 -->
    <el-dialog v-model="cleanVisible" title="清理日志" width="450px" class="clean-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon><WarningFilled /></el-icon>
          清理日志
        </div>
      </template>
      <el-form>
        <el-form-item label="清理天数">
          <el-input-number v-model="cleanDays" :min="1" :max="365" style="width: 100%" />
        </el-form-item>
        <div class="form-tip">
          <el-icon><InfoFilled /></el-icon>
          将清理 {{ cleanDays }} 天前的操作日志记录
        </div>
      </el-form>
      <template #footer>
        <el-button @click="cleanVisible = false">取消</el-button>
        <el-button type="warning" @click="confirmClean" :loading="cleaning">
          <el-icon><Delete /></el-icon> 确定清理
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Document, Delete, Search, Refresh, User, View, Timer,
  WarningFilled, InfoFilled
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const cleaning = ref(false)
const detailVisible = ref(false)
const cleanVisible = ref(false)
const cleanDays = ref(30)
const currentLog = ref(null)

const searchForm = reactive({
  operator: '',
  module: '',
  operation: ''
})

const dateRange = ref([])
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      operator: searchForm.operator,
      module: searchForm.module,
      operation: searchForm.operation
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }
    const res = await request({
      url: '/admin/operation-log/list',
      method: 'get',
      params
    })
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取操作日志失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchData()
}

const handleReset = () => {
  searchForm.operator = ''
  searchForm.module = ''
  searchForm.operation = ''
  dateRange.value = []
  fetchData()
}

const handleViewDetail = async (row) => {
  try {
    const res = await request({
      url: `/admin/operation-log/${row.id}`,
      method: 'get'
    })
    if (res.code === 200) {
      currentLog.value = res.data
      detailVisible.value = true
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取日志详情失败')
  }
}

const handleClean = () => {
  cleanVisible.value = true
}

const confirmClean = async () => {
  try {
    await ElMessageBox.confirm(`确定要清理${cleanDays.value}天前的操作日志吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    cleaning.value = true
    const res = await request({
      url: '/admin/operation-log/clean',
      method: 'post',
      data: { days: cleanDays.value }
    })
    if (res.code === 200) {
      ElMessage.success('清理成功')
      cleanVisible.value = false
      fetchData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
      ElMessage.error('清理失败')
    }
  } finally {
    cleaning.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.operation-log-page {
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

.clean-btn {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.3);
  color: #fff;
}

.clean-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 卡片样式 */
.log-card {
  border-radius: 16px;
  overflow: hidden;
}

/* 搜索区域 */
.search-section {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  padding: 20px;
  margin: -20px -20px 20px -20px;
  border-bottom: 1px solid #e6e6e6;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

/* 表格样式 */
.log-table {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.table-header-cell) {
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecef 100%);
  color: #1a1a1a;
  font-weight: 600;
  font-size: 14px;
}

.operator-name {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  color: #1a1a1a;
}

.operator-name .el-icon {
  color: #409EFF;
}

.ip-text {
  font-family: 'Courier New', monospace;
  font-size: 13px;
  color: #606266;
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
.log-detail-dialog :deep(.el-dialog__header),
.clean-dialog :deep(.el-dialog__header) {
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

.log-descriptions {
  margin-top: 10px;
}

.log-descriptions :deep(.el-descriptions__label) {
  font-weight: 500;
  width: 100px;
}

.uri-cell {
  word-break: break-all;
}

.code-input {
  font-family: 'Courier New', monospace;
}

.code-input :deep(.el-textarea__inner) {
  background: #f5f7fa;
  font-family: 'Courier New', monospace;
}

.form-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #999;
  padding: 10px 12px;
  background: #f0f9ff;
  border-radius: 6px;
  margin-top: 10px;
}

.form-tip .el-icon {
  color: #409EFF;
}

/* 响应式 */
@media (max-width: 1200px) {
  .search-form {
    flex-direction: column;
  }

  .search-form .el-form-item {
    width: 100%;
  }

  .search-form .el-input,
  .search-form .el-select {
    width: 100% !important;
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

  .clean-btn {
    width: 100%;
  }
}
</style>
