<template>
  <div class="notice-manage-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><Bell /></el-icon>
            公告管理
          </h1>
          <p class="page-subtitle">发布和管理系统公告信息</p>
        </div>
        <el-button type="primary" @click="handleAdd" class="add-btn">
          <el-icon><Plus /></el-icon>
          发布公告
        </el-button>
      </div>
    </div>

    <el-card class="notice-card" shadow="never">
      <!-- 搜索栏 -->
      <div class="search-section">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="公告类型">
            <el-select
              v-model="searchForm.noticeType"
              placeholder="请选择公告类型"
              clearable
              @change="handleSearch"
              style="width: 140px"
            >
              <el-option label="系统公告" :value="1" />
              <el-option label="运营公告" :value="2" />
              <el-option label="临时公告" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="发布状态">
            <el-select
              v-model="searchForm.publishStatus"
              placeholder="请选择发布状态"
              clearable
              @change="handleSearch"
              style="width: 120px"
            >
              <el-option label="已发布" value="1" />
              <el-option label="未发布" value="0" />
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
        class="notice-table"
        header-cell-class-name="table-header-cell"
      >
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column prop="title" label="公告标题" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="notice-title">
              <el-icon><Document /></el-icon>
              {{ row.title }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="noticeType" label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.noticeType === 1 ? 'primary' : row.noticeType === 2 ? 'success' : 'warning'"
              size="small"
              effect="light"
            >
              {{ row.noticeType === 1 ? '系统' : row.noticeType === 2 ? '运营' : '临时' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.priority >= 3 ? 'danger' : 'info'" size="small">
              {{ '★'.repeat(row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishStatus" label="状态" width="85" align="center">
          <template #default="{ row }">
            <el-tag :type="row.publishStatus === 1 ? 'success' : 'info'" size="small" effect="light">
              {{ row.publishStatus === 1 ? '已发布' : '未发布' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="阅读量" width="85" sortable align="center">
          <template #default="{ row }">
            <span class="view-count">
              <el-icon><View /></el-icon> {{ row.viewCount || 0 }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="160" sortable align="center">
          <template #default="{ row }">
            {{ row.publishTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" sortable align="center" />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button
              type="success"
              link
              @click="handlePublish(row)"
              v-if="row.publishStatus === 0"
            >
              <el-icon><Upload /></el-icon> 发布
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
      :title="isEdit ? '编辑公告' : '发布公告'"
      width="900px"
      @close="handleDialogClose"
      class="notice-dialog"
    >
      <template #header>
        <div class="dialog-header">
          <el-icon><Bell /></el-icon>
          {{ isEdit ? '编辑公告' : '发布公告' }}
        </div>
      </template>
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="16">
            <el-form-item label="公告标题" prop="title">
              <el-input v-model="formData.title" placeholder="请输入公告标题" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="公告类型" prop="noticeType">
              <el-select v-model="formData.noticeType" style="width: 100%">
                <el-option label="系统公告" :value="1" />
                <el-option label="运营公告" :value="2" />
                <el-option label="临时公告" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-rate v-model="formData.priority" :max="5" show-text />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发布状态" prop="publishStatus">
              <el-radio-group v-model="formData.publishStatus" class="radio-group">
                <el-radio :label="1">立即发布</el-radio>
                <el-radio :label="0">暂存</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="公告内容" prop="content">
          <el-alert
            title="支持 Markdown 语法"
            type="info"
            :closable="false"
            show-icon
            style="margin-bottom: 10px"
          >
            <template #default>
              支持标题、粗体、斜体、列表、链接、代码块等语法
            </template>
          </el-alert>
          <MarkdownEditor
            ref="editorRef"
            v-model="formData.content"
            :initial-value="editorContent"
            height="400px"
          />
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
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Bell, Plus, Search, Refresh, Document, View, Edit, Upload, Delete, Check
} from '@element-plus/icons-vue'
import MarkdownEditor from '@/components/MarkdownEditor.vue'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const editorRef = ref(null)
const editorContent = ref('')

const searchForm = reactive({
  noticeType: undefined,
  publishStatus: undefined
})

const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const formData = reactive({
  id: null,
  title: '',
  content: '',
  noticeType: 1,
  priority: 1,
  publishStatus: 0
})

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/notice/admin/list',
      method: 'get',
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        noticeType: searchForm.noticeType !== undefined && searchForm.noticeType !== null ? Number(searchForm.noticeType) : undefined,
        publishStatus: searchForm.publishStatus !== undefined && searchForm.publishStatus !== null ? Number(searchForm.publishStatus) : undefined
      }
    })
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.rows || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取公告列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  fetchData()
}

const handleReset = () => {
  searchForm.noticeType = undefined
  searchForm.publishStatus = undefined
  pageNum.value = 1
  fetchData()
}

const handleAdd = () => {
  isEdit.value = false
  formData.id = null
  formData.title = ''
  formData.content = ''
  formData.noticeType = 1
  formData.priority = 1
  formData.publishStatus = 0
  editorContent.value = ''
  dialogVisible.value = true
  nextTick(() => {
    if (editorRef.value) {
      editorRef.value.focus()
    }
  })
}

const handleEdit = (row) => {
  isEdit.value = true
  formData.id = row.id
  formData.title = row.title
  formData.content = row.content
  formData.noticeType = Number(row.noticeType) || 1
  formData.priority = Number(row.priority) || 1
  formData.publishStatus = Number(row.publishStatus) !== undefined ? Number(row.publishStatus) : 0
  editorContent.value = row.content || ''
  dialogVisible.value = true
  nextTick(() => {
    if (editorRef.value && row.content) {
      editorRef.value.setMarkdown(row.content)
    }
  })
}

const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm('确定要发布该公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const publishData = { ...row, publishStatus: 1 }
    const res = await request({
      url: '/notice',
      method: 'put',
      data: publishData
    })
    if (res.code === 200) {
      ElMessage.success('发布成功')
      fetchData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
      ElMessage.error('发布失败')
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await request({
      url: `/notice/${row.id}`,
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
    if (!formData.content || !formData.content.trim()) {
      ElMessage.warning('请输入公告内容')
      return
    }
    submitting.value = true
    const res = await request({
      url: '/notice',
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
  formData.id = null
  formData.title = ''
  formData.content = ''
  formData.noticeType = 1
  formData.priority = 1
  formData.publishStatus = 0
  editorContent.value = ''
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.notice-manage-page {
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
.notice-card {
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
.notice-table {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.table-header-cell) {
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecef 100%);
  color: #1a1a1a;
  font-weight: 600;
  font-size: 14px;
}

.notice-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  color: #1a1a1a;
}

.notice-title .el-icon {
  color: #409EFF;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #909399;
  font-size: 13px;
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
.notice-dialog :deep(.el-dialog__header) {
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
