<template>
  <div class="station-manage-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><Location /></el-icon>
            站点管理
          </h1>
          <p class="page-subtitle">管理车站信息和站点配置</p>
        </div>
        <el-button type="primary" @click="handleAdd" class="add-btn">
          <el-icon><Plus /></el-icon>
          添加站点
        </el-button>
      </div>
    </div>

    <el-card class="station-card" shadow="never">
      <!-- 搜索栏 -->
      <div class="search-section">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="站点名称">
            <el-input
              v-model="searchForm.stationName"
              placeholder="请输入站点名称"
              clearable
              prefix-icon="Search"
              style="width: 200px"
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
        class="station-table"
        header-cell-class-name="table-header-cell"
      >
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column prop="stationCode" label="站点编码" width="120" align="center">
          <template #default="{ row }">
            <span class="code-text">{{ row.stationCode }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stationName" label="站点名称" min-width="150">
          <template #default="{ row }">
            <div class="station-name">
              <el-icon><Location /></el-icon>
              {{ row.stationName }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="province" label="所属省份" width="110" align="center">
          <template #default="{ row }">
            <el-tag type="info" size="small">{{ row.province }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="city" label="所在城市" width="110" align="center">
          <template #default="{ row }">
            {{ row.city }}
          </template>
        </el-table-column>
        <el-table-column prop="address" label="详细地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="stationType" label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.stationType === 1 ? 'primary' : 'info'" size="small">
              {{ row.stationType === 1 ? '高铁' : '普通' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">
              <el-icon><Delete /></el-icon> 删除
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

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑站点' : '添加站点'"
      width="650px"
      @close="handleDialogClose"
      class="station-dialog"
    >
      <template #header>
        <div class="dialog-header">
          <span class="dialog-title">
            <el-icon><Location /></el-icon>
            {{ isEdit ? '编辑站点' : '添加站点' }}
          </span>
        </div>
      </template>
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="站点编码" prop="stationCode">
              <el-input v-model="formData.stationCode" placeholder="如：BJHDP" />
              <div class="form-tip">站点唯一编码，建议使用大写字母</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="站点名称" prop="stationName">
              <el-input v-model="formData.stationName" placeholder="如：北京海淀站" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属省份" prop="province">
              <el-input v-model="formData.province" placeholder="如：北京市" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所在城市" prop="city">
              <el-input v-model="formData.city" placeholder="如：北京市" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="详细地址" prop="address">
          <el-input
            v-model="formData.address"
            type="textarea"
            :rows="3"
            placeholder="详细地址"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="站点类型" prop="stationType">
              <el-radio-group v-model="formData.stationType" class="radio-group">
                <el-radio :label="1">高铁站</el-radio>
                <el-radio :label="0">普通站</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="formData.status" class="radio-group">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          <el-icon><Check /></el-icon> 确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Location, Plus, Search, Refresh, Edit, Delete, Check
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  stationName: ''
})

const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const formData = reactive({
  id: null,
  stationCode: '',
  stationName: '',
  province: '',
  city: '',
  address: '',
  stationType: 1,
  status: 1
})

const rules = {
  stationCode: [{ required: true, message: '请输入站点编码', trigger: 'blur' }],
  stationName: [{ required: true, message: '请输入站点名称', trigger: 'blur' }],
  province: [{ required: true, message: '请输入所属省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入所在城市', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/admin/station/list',
      method: 'get',
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        stationName: searchForm.stationName
      }
    })
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.rows || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取站点列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  fetchData()
}

const handleReset = () => {
  searchForm.stationName = ''
  pageNum.value = 1
  fetchData()
}

const handleAdd = () => {
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该站点吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await request({
      url: `/admin/station/${row.id}`,
      method: 'delete'
    })
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true
    const res = await request({
      url: '/admin/station',
      method: isEdit.value ? 'put' : 'post',
      data: formData
    })
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
      dialogVisible.value = false
      fetchData()
    }
  } catch (error) {
    if (error !== false) {
      console.error(error)
      ElMessage.error('操作失败')
    }
  } finally {
    submitting.value = false
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.keys(formData).forEach(key => {
    formData[key] = null
  })
  formData.stationType = 1
  formData.status = 1
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.station-manage-page {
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

.add-btn {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.3);
  color: #fff;
}

.add-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 卡片样式 */
.station-card {
  border-radius: 16px;
  overflow: hidden;
}

/* 搜索区域 */
.search-section {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  padding: 20px 20px 10px 20px;
  margin: -20px -20px 20px -20px;
  border-bottom: 1px solid #e6e6e6;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
}

/* 表格样式 */
.station-table {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.table-header-cell) {
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecef 100%);
  color: #1a1a1a;
  font-weight: 600;
  font-size: 14px;
}

.code-text {
  font-family: 'Courier New', monospace;
  font-weight: 600;
  color: #409EFF;
  background: #e3f2fd;
  padding: 4px 8px;
  border-radius: 4px;
}

.station-name {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  color: #1a1a1a;
}

.station-name .el-icon {
  color: #409EFF;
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
.station-dialog :deep(.el-dialog__header) {
  padding: 20px 24px;
  border-bottom: 1px solid #e6e6e6;
}

.dialog-header {
  display: flex;
  align-items: center;
}

.dialog-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}

.dialog-title .el-icon {
  color: #409EFF;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.radio-group {
  display: flex;
  gap: 20px;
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

  .add-btn {
    width: 100%;
  }
}
</style>
