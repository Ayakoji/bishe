<template>
  <div class="passenger-manage-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><User /></el-icon>
            乘客管理
          </h1>
          <p class="page-subtitle">管理常用乘客信息</p>
        </div>
        <el-button type="primary" @click="handleAdd" class="add-btn">
          <el-icon><Plus /></el-icon>
          添加乘客
        </el-button>
      </div>
    </div>

    <el-card class="passenger-card" shadow="never">
      <!-- 搜索栏 -->
      <div class="search-section">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="乘客姓名">
            <el-input
              v-model="searchForm.passengerName"
              placeholder="请输入乘客姓名"
              clearable
              prefix-icon="Search"
              style="width: 160px"
            />
          </el-form-item>
          <el-form-item label="证件类型">
            <el-select
              v-model="searchForm.idType"
              placeholder="请选择证件类型"
              clearable
              @change="handleSearch"
              style="width: 140px"
            >
              <el-option label="身份证" :value="1" />
              <el-option label="护照" :value="2" />
              <el-option label="港澳通行证" :value="3" />
              <el-option label="台湾通行证" :value="4" />
            </el-select>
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
        class="passenger-table"
        header-cell-class-name="table-header-cell"
      >
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column prop="passengerName" label="姓名" width="100" align="center">
          <template #default="{ row }">
            <div class="passenger-name">
              <el-icon><User /></el-icon>
              {{ row.passengerName }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="idCard" label="证件号码" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="id-card-text">{{ row.idCard }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="passengerType" label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.passengerType === 1 ? 'primary' : 'info'" size="small" effect="light">
              {{ row.passengerType === 1 ? '成人' : '儿童' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" align="center">
          <template #default="{ row }">
            <span class="phone-text">{{ row.phone }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="isDefault" label="默认" width="75" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isDefault === 1" type="success" size="small" effect="dark">
              <el-icon><Star /></el-icon> 是
            </el-tag>
            <span v-else class="default-text">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="添加时间" width="160" align="center" />
        <el-table-column label="操作" width="160" fixed="right" align="center">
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
      :title="isEdit ? '编辑乘客' : '添加乘客'"
      width="650px"
      @close="handleDialogClose"
      class="passenger-dialog"
    >
      <template #header>
        <div class="dialog-header">
          <el-icon><User /></el-icon>
          {{ isEdit ? '编辑乘客' : '添加乘客' }}
        </div>
      </template>
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-form-item label="姓名" prop="passengerName">
          <el-input v-model="formData.passengerName" placeholder="请输入乘客姓名" />
        </el-form-item>
        <el-form-item label="证件类型" prop="idType">
          <el-select v-model="formData.idType" style="width: 100%">
            <el-option label="身份证" :value="1" />
            <el-option label="护照" :value="2" />
            <el-option label="港澳通行证" :value="3" />
            <el-option label="台湾通行证" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="证件号码" prop="idCard">
          <el-input v-model="formData.idCard" placeholder="请输入证件号码" />
          <div class="form-tip" v-if="formData.idType === 1">18 位身份证号码</div>
        </el-form-item>
        <el-form-item label="乘客类型" prop="passengerType">
          <el-radio-group v-model="formData.passengerType" class="radio-group">
            <el-radio :label="1">成人</el-radio>
            <el-radio :label="0">儿童</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="设为默认" prop="isDefault">
          <el-switch v-model="formData.isDefault" :active-value="1" :inactive-value="0" />
          <div class="form-tip">设为默认后，购票时将优先选择该乘客</div>
        </el-form-item>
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
  User, Plus, Search, Refresh, Edit, Delete, Star, Check
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const userStore = useUserStore()

const searchForm = reactive({
  passengerName: '',
  idType: undefined
})

const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const formData = reactive({
  id: null,
  passengerName: '',
  idType: 1,
  idCard: '',
  passengerType: 1,
  phone: '',
  email: '',
  isDefault: 0
})

const rules = {
  passengerName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  idCard: [
    { required: true, message: '请输入证件号码', trigger: 'blur' },
    {
      pattern: /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/,
      message: '请输入正确的身份证号码',
      trigger: 'blur'
    }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    {
      pattern: /^1[3-9]\d{9}$/,
      message: '请输入正确的手机号',
      trigger: 'blur'
    }
  ]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/passenger/list',
      method: 'get'
    })
    if (res.code === 200) {
      tableData.value = res.data || []
      total.value = res.data.length
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取乘客列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchData()
}

const handleReset = () => {
  searchForm.passengerName = ''
  searchForm.idType = undefined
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
    await ElMessageBox.confirm('确定要删除该乘客吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await request({
      url: `/passenger/${row.id}`,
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
      url: '/passenger',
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
  formData.idType = 1
  formData.passengerType = 1
  formData.isDefault = 0
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.passenger-manage-page {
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
.passenger-card {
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
.passenger-table {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.table-header-cell) {
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecef 100%);
  color: #1a1a1a;
  font-weight: 600;
  font-size: 14px;
}

.passenger-name {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  color: #1a1a1a;
}

.passenger-name .el-icon {
  color: #409EFF;
}

.id-card-text {
  font-family: 'Courier New', monospace;
  font-size: 13px;
  color: #606266;
}

.phone-text {
  font-weight: 500;
  color: #409EFF;
}

.default-text {
  color: #c0c4cc;
  font-size: 18px;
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
.passenger-dialog :deep(.el-dialog__header) {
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
