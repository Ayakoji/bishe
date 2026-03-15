<template>
  <div class="train-manage-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><Train /></el-icon>
            车次管理
          </h1>
          <p class="page-subtitle">管理所有车次信息和运营状态</p>
        </div>
        <div class="header-actions">
          <el-button type="warning" @click="handleBatchGenerate" class="header-btn">
            <el-icon><Operation /></el-icon> 批量生成
          </el-button>
          <el-button type="primary" @click="handleAdd" class="header-btn">
            <el-icon><Plus /></el-icon> 添加车次
          </el-button>
          <el-button type="success" @click="handleExport" class="header-btn">
            <el-icon><Download /></el-icon> 导出
          </el-button>
        </div>
      </div>
    </div>

    <el-card class="content-card" shadow="never">
      <!-- 查询条件 -->
      <div class="search-section">
        <div class="search-title">
          <el-icon><Search /></el-icon>
          <span>查询条件</span>
        </div>
        <el-form :inline="true" :model="queryForm" class="query-form">
          <el-form-item label="车次号">
            <el-input v-model="queryForm.trainCode" placeholder="如 G101" clearable style="width: 140px" prefix-icon="Search" />
          </el-form-item>
          <el-form-item label="始发站">
            <el-input v-model="queryForm.startStation" placeholder="如 北京南" clearable style="width: 140px" prefix-icon="Location" />
          </el-form-item>
          <el-form-item label="终点站">
            <el-input v-model="queryForm.endStation" placeholder="如 上海虹桥" clearable style="width: 140px" prefix-icon="Location" />
          </el-form-item>
          <el-form-item label="车次类型">
            <el-select v-model="queryForm.trainType" placeholder="全部" clearable style="width: 120px">
              <el-option label="高铁" :value="1" />
              <el-option label="动车" :value="2" />
              <el-option label="普快" :value="3" />
              <el-option label="特快" :value="4" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryForm.status" placeholder="全部" clearable style="width: 100px">
              <el-option label="运营中" :value="1" />
              <el-option label="停运" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="fetchData">
              <el-icon><Search /></el-icon> 查询
            </el-button>
            <el-button @click="resetQuery">
              <el-icon><Refresh /></el-icon> 重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 车次列表 -->
      <div class="table-section" v-loading="loading">
        <div class="table-toolbar" v-if="selectedRows.length > 0">
          <span class="selected-text"><el-icon><CircleCheckFilled /></el-icon> 已选择 {{ selectedRows.length }} 条记录</span>
          <div class="selected-actions">
            <el-button type="danger" size="small" @click="handleBatchDelete">批量删除</el-button>
            <el-button type="warning" size="small" @click="handleBatchToggleStatus">批量启停</el-button>
          </div>
        </div>

        <el-table
          :data="tableData"
          border
          stripe
          class="train-table"
          @selection-change="handleSelectionChange"
          :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }"
        >
          <el-table-column type="selection" width="50" />
          <el-table-column prop="trainCode" label="车次号" width="110" sortable>
            <template #default="{ row }">
              <el-tag :type="getTrainTypeColor(row.trainType)" effect="dark" round size="small">
                {{ row.trainCode }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="trainType" label="类型" width="90" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="getTrainTypeColor(row.trainType)">
                {{ getTrainTypeName(row.trainType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="startStation" label="始发站" min-width="120">
            <template #default="{ row }">
              <span class="station-text"><el-icon><Location /></el-icon> {{ row.startStation }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="endStation" label="终点站" min-width="120">
            <template #default="{ row }">
              <span class="station-text"><el-icon><Location /></el-icon> {{ row.endStation }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="startTime" label="发车时间" width="100" sortable align="center">
            <template #default="{ row }">
              <span class="time-text dept">{{ formatTime(row.startTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="endTime" label="到达时间" width="100" sortable align="center">
            <template #default="{ row }">
              <span class="time-text arrival">{{ formatTime(row.endTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="duration" label="运行时长" width="100" sortable align="center">
            <template #default="{ row }">
              <el-tag size="small" effect="plain">{{ formatDuration(row.duration) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small" effect="light">
                {{ row.status === 1 ? '运营中' : '停运' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="280" fixed="right" align="center">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleView(row)">详情</el-button>
              <el-button type="warning" link @click="handleEdit(row)">编辑</el-button>
              <el-button type="success" link @click="handleToggleStatus(row)" v-if="row.status === 1">停运</el-button>
              <el-button type="info" link @click="handleToggleStatus(row)" v-if="row.status === 0">复运</el-button>
              <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <span class="total-text">共 {{ pagination.total }} 条记录</span>
          <el-pagination
            v-model:current-page="pagination.pageNum"
            v-model:page-size="pagination.pageSize"
            :total="pagination.total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="fetchData"
            @size-change="fetchData"
            class="custom-pagination"
          />
        </div>
      </div>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="650px"
      :close-on-click-modal="false"
      class="train-dialog"
    >
      <template #header>
        <div class="dialog-header">
          <el-icon><Train /></el-icon>
          <span>{{ dialogTitle }}</span>
        </div>
      </template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="车次号" prop="trainCode">
              <el-input v-model="form.trainCode" placeholder="如 G101" maxlength="10" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="车次类型" prop="trainType">
              <el-select v-model="form.trainType" style="width: 100%">
                <el-option label="高铁" :value="1" />
                <el-option label="动车" :value="2" />
                <el-option label="普快" :value="3" />
                <el-option label="特快" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="始发站" prop="startStation">
              <el-input v-model="form.startStation" placeholder="如 北京南" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="终点站" prop="endStation">
              <el-input v-model="form.endStation" placeholder="如 上海虹桥" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发车时间" prop="startTime">
              <el-time-picker
                v-model="form.startTime"
                format="HH:mm"
                value-format="HH:mm:ss"
                style="width: 100%"
                placeholder="选择时间"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="到达时间" prop="endTime">
              <el-time-picker
                v-model="form.endTime"
                format="HH:mm"
                value-format="HH:mm:ss"
                style="width: 100%"
                placeholder="选择时间"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="运行时长" prop="duration">
              <el-input-number
                v-model="form.duration"
                :min="1"
                :max="1440"
                placeholder="分钟"
                style="width: 100%"
              />
              <div class="form-tip">单位：分钟</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">运营中</el-radio>
                <el-radio :label="0">停运</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="车次详情"
      width="550px"
      class="train-detail-dialog"
    >
      <el-descriptions :column="1" border v-if="currentTrain" class="train-descriptions">
        <el-descriptions-item label="车次号">
          <el-tag :type="getTrainTypeColor(currentTrain.trainType)" effect="dark">
            {{ currentTrain.trainCode }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="车次类型">{{ getTrainTypeName(currentTrain.trainType) }}</el-descriptions-item>
        <el-descriptions-item label="始发站">
          <el-icon><Location /></el-icon> {{ currentTrain.startStation }}
        </el-descriptions-item>
        <el-descriptions-item label="终点站">
          <el-icon><Location /></el-icon> {{ currentTrain.endStation }}
        </el-descriptions-item>
        <el-descriptions-item label="发车时间">
          <span class="time-text dept">{{ formatTime(currentTrain.startTime) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="到达时间">
          <span class="time-text arrival">{{ formatTime(currentTrain.endTime) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="运行时长">{{ formatDuration(currentTrain.duration) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentTrain.status === 1 ? 'success' : 'danger'" size="small">
            {{ currentTrain.status === 1 ? '运营中' : '停运' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentTrain.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentTrain.updateTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 批量生成对话框 -->
    <el-dialog
      v-model="generateDialogVisible"
      title="批量生成车次"
      width="500px"
      class="generate-dialog"
    >
      <el-form :model="generateForm" label-width="100px">
        <el-form-item label="生成数量">
          <el-input-number v-model="generateForm.count" :min="1" :max="50" />
          <div class="form-tip">每次最多生成 50 条车次数据</div>
        </el-form-item>
        <el-form-item label="车次类型">
          <el-checkbox-group v-model="generateForm.trainTypes">
            <el-checkbox label="G">高铁</el-checkbox>
            <el-checkbox label="D">动车</el-checkbox>
            <el-checkbox label="K">普快</el-checkbox>
            <el-checkbox label="Z">特快</el-checkbox>
            <el-checkbox label="T">特快</el-checkbox>
          </el-checkbox-group>
          <div class="form-tip">可多选，不选则默认全部类型</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="generateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitGenerate" :loading="generating">开始生成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
// 保持原有逻辑不变，仅修改样式
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminTrainList, addTrain, updateTrain, deleteTrain, batchGenerateTrains } from '@/api'

const queryForm = reactive({
  trainCode: '',
  startStation: '',
  endStation: '',
  trainType: null,
  status: null
})

const loading = ref(false)
const tableData = ref([])
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const dialogVisible = ref(false)
const detailVisible = ref(false)
const generateDialogVisible = ref(false)
const dialogTitle = ref('添加车次')
const submitting = ref(false)
const generating = ref(false)
const formRef = ref(null)
const currentTrain = ref(null)
const selectedRows = ref([])

const form = reactive({
  id: null,
  trainCode: '',
  trainType: 1,
  startStation: '',
  endStation: '',
  startTime: null,
  endTime: null,
  duration: 0,
  status: 1
})

const generateForm = reactive({
  count: 10,
  trainTypes: []
})

const rules = {
  trainCode: [{ required: true, message: '请输入车次号', trigger: 'blur' }],
  startStation: [{ required: true, message: '请输入始发站', trigger: 'blur' }],
  endStation: [{ required: true, message: '请输入终点站', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择发车时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择到达时间', trigger: 'change' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAdminTrainList({
      trainCode: queryForm.trainCode,
      startStation: queryForm.startStation,
      endStation: queryForm.endStation,
      trainType: queryForm.trainType,
      status: queryForm.status,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    if (res.code === 200) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取车次列表失败')
  } finally {
    loading.value = false
  }
}

const getTrainTypeName = (type) => {
  const names = { 1: '高铁', 2: '动车', 3: '普快', 4: '特快' }
  return names[type] || '未知'
}

const getTrainTypeColor = (type) => {
  const colors = { 1: 'primary', 2: 'success', 3: 'warning', 4: 'danger' }
  return colors[type] || 'info'
}

const formatTime = (time) => {
  if (!time) return '-'
  return time.substring(0, 5)
}

const formatDuration = (minutes) => {
  if (!minutes) return '-'
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  if (h > 0) return `${h}小时${m}分`
  return `${m}分钟`
}

const resetQuery = () => {
  queryForm.trainCode = ''
  queryForm.startStation = ''
  queryForm.endStation = ''
  queryForm.trainType = null
  queryForm.status = null
  pagination.pageNum = 1
  fetchData()
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const handleAdd = () => {
  dialogTitle.value = '添加车次'
  form.id = null
  form.trainCode = ''
  form.trainType = 1
  form.startStation = ''
  form.endStation = ''
  form.startTime = null
  form.endTime = null
  form.duration = 0
  form.status = 1
  dialogVisible.value = true
}

const handleView = (row) => {
  currentTrain.value = row
  detailVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑车次'
  form.id = row.id
  form.trainCode = row.trainCode
  form.trainType = row.trainType
  form.startStation = row.startStation
  form.endStation = row.endStation
  form.startTime = row.startTime
  form.endTime = row.endTime
  form.duration = row.duration
  form.status = row.status
  dialogVisible.value = true
}

const handleToggleStatus = async (row) => {
  const action = row.status === 1 ? '停运' : '复运'
  try {
    await ElMessageBox.confirm(`确认${action}车次 ${row.trainCode} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateTrain({ ...row, status: row.status === 1 ? 0 : 1 })
    ElMessage.success(`${action}成功`)
    fetchData()
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该车次吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteTrain(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchData()
    }
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确认删除选中的 ${selectedRows.value.length} 条记录吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    for (const row of selectedRows.value) {
      await deleteTrain(row.id)
    }
    ElMessage.success('批量删除成功')
    selectedRows.value = []
    fetchData()
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

const handleBatchToggleStatus = async () => {
  try {
    await ElMessageBox.confirm(`确认批量切换选中的 ${selectedRows.value.length} 条记录状态吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    for (const row of selectedRows.value) {
      await updateTrain({ ...row, status: row.status === 1 ? 0 : 1 })
    }
    ElMessage.success('批量操作成功')
    selectedRows.value = []
    fetchData()
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

const handleExport = () => {
  const headers = ['车次号', '类型', '始发站', '终点站', '发车时间', '到达时间', '运行时长 (分钟)', '状态']
  const rows = tableData.value.map(row => [
    row.trainCode,
    getTrainTypeName(row.trainType),
    row.startStation,
    row.endStation,
    formatTime(row.startTime),
    formatTime(row.endTime),
    row.duration,
    row.status === 1 ? '运营中' : '停运'
  ])
  const csvContent = [headers.join(','), ...rows.map(row => row.join(','))].join('\n')
  const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = `车次数据_${new Date().toLocaleDateString()}.csv`
  link.click()
  ElMessage.success('导出成功')
}

const handleBatchGenerate = () => {
  generateForm.count = 10
  generateForm.trainTypes = []
  generateDialogVisible.value = true
}

const submitGenerate = async () => {
  generating.value = true
  try {
    const res = await batchGenerateTrains({
      count: generateForm.count,
      trainTypes: generateForm.trainTypes.length > 0 ? generateForm.trainTypes : null
    })
    if (res.code === 200) {
      ElMessage.success(`成功生成 ${res.data.generatedCount} 条车次数据`)
      generateDialogVisible.value = false
      fetchData()
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('生成失败')
  } finally {
    generating.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const api = form.id ? updateTrain : addTrain
        const res = await api({
          ...form,
          startTime: typeof form.startTime === 'string' ? form.startTime : formatTime(form.startTime) + ':00',
          endTime: typeof form.endTime === 'string' ? form.endTime : formatTime(form.endTime) + ':00'
        })
        if (res.code === 200) {
          ElMessage.success('操作成功')
          dialogVisible.value = false
          fetchData()
        }
      } catch (error) {
        console.error(error)
        ElMessage.error('操作失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.train-manage-page {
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

.header-actions {
  display: flex;
  gap: 10px;
}

.header-btn {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.3);
  color: #fff;
}

.header-btn:hover {
  background: rgba(255, 255, 255, 0.25);
}

/* 内容卡片 */
.content-card {
  border-radius: 16px;
  overflow: hidden;
}

/* 搜索区域 */
.search-section {
  background: linear-gradient(135deg, #f8f9fa 0%, #f0f2f5 100%);
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
}

.search-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

.search-title .el-icon {
  color: #409EFF;
}

.query-form {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.query-form .el-form-item {
  margin-bottom: 0;
}

/* 表格区域 */
.table-section {
  background: #fff;
  border-radius: 12px;
  padding: 0;
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, #fef0f0 0%, #fff5f5 100%);
  border: 1px solid #fde2e2;
  border-radius: 8px;
  margin-bottom: 16px;
}

.selected-text {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  color: #F56C6C;
}

.selected-actions {
  display: flex;
  gap: 8px;
}

.train-table {
  font-size: 14px;
}

.station-text {
  display: flex;
  align-items: center;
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

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0;
}

.total-text {
  color: #888;
  font-size: 14px;
}

.custom-pagination :deep(.el-pagination__total) {
  color: #888;
}

/* 对话框 */
.dialog-header {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}

.dialog-header .el-icon {
  color: #409EFF;
  font-size: 22px;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.train-descriptions :deep(.el-descriptions__label) {
  font-weight: 500;
  width: 100px;
}

/* 响应式 */
@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    gap: 16px;
  }

  .header-actions {
    flex-wrap: wrap;
    justify-content: center;
  }

  .page-subtitle {
    margin: 8px 0 0 0;
    padding: 8px 0 0 0;
    border: none;
    border-top: 1px solid rgba(255, 255, 255, 0.3);
  }
}
</style>
