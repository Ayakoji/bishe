<template>
  <div class="notice-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><Bell /></el-icon>
            公告列表
          </h1>
          <p class="page-subtitle">获取最新系统动态和运营信息</p>
        </div>
        <div class="header-decoration">
          <div class="notice-icon-large">📢</div>
        </div>
      </div>
    </div>

    <el-card class="notice-card" shadow="never">
      <!-- 公告列表 -->
      <div class="notice-items" v-loading="loading">
        <div
          v-for="item in noticeList"
          :key="item.id"
          :class="['notice-item', { 'notice-item-highlight': item.priority >= 3 }]"
          @click="viewDetail(item)"
        >
          <div class="notice-left">
            <div class="notice-icon-wrapper">
              <el-icon :size="32">
                <component :is="getNoticeIcon(item.noticeType)" />
              </el-icon>
            </div>
          </div>
          <div class="notice-center">
            <div class="notice-meta">
              <el-tag
                :type="item.noticeType === 1 ? 'primary' : item.noticeType === 2 ? 'success' : 'warning'"
                size="small"
                effect="light"
              >
                {{ item.noticeType === 1 ? '系统公告' : item.noticeType === 2 ? '运营公告' : '临时公告' }}
              </el-tag>
              <el-tag v-if="item.priority >= 3" type="danger" size="small" effect="dark">
                <el-icon><Warning /></el-icon> 重要
              </el-tag>
            </div>
            <h3 class="notice-title">{{ item.title }}</h3>
            <div class="notice-content" v-html="getPreviewContent(item.content)"></div>
          </div>
          <div class="notice-right">
            <div class="notice-date">{{ formatDate(item.publishTime || item.createTime) }}</div>
            <div class="notice-views">
              <el-icon><View /></el-icon>
              {{ item.viewCount || 0 }}
            </div>
            <el-button type="primary" link class="read-more">
              查看详情 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>

        <el-empty v-if="!loading && noticeList.length === 0" description="暂无公告" :image-size="100" />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title=""
      width="800px"
      top="5vh"
      class="notice-detail-dialog"
      :show-close="false"
    >
      <template #header>
        <div class="dialog-header">
          <span class="dialog-title">{{ currentNotice?.title }}</span>
          <el-button :icon="Close" circle @click="detailVisible = false" class="close-btn" />
        </div>
      </template>
      <div class="notice-detail" v-if="currentNotice">
        <div class="detail-meta">
          <el-tag
            :type="currentNotice.noticeType === 1 ? 'primary' : currentNotice.noticeType === 2 ? 'success' : 'warning'"
            size="small"
          >
            {{ currentNotice.noticeType === 1 ? '系统公告' : currentNotice.noticeType === 2 ? '运营公告' : '临时公告' }}
          </el-tag>
          <span class="meta-item">
            <el-icon><Clock /></el-icon>
            {{ currentNotice.publishTime || currentNotice.createTime }}
          </span>
          <span class="meta-item">
            <el-icon><View /></el-icon>
            {{ currentNotice.viewCount || 0 }} 次阅读
          </span>
          <el-tag v-if="currentNotice.priority >= 3" type="danger" size="small">重要</el-tag>
        </div>
        <el-divider />
        <div class="detail-content markdown-body" v-html="renderMarkdown(currentNotice.content)"></div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Bell, Warning, View, ArrowRight, Close, Clock,
  Message, Notification
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import MarkdownIt from 'markdown-it'
import dayjs from 'dayjs'

const md = new MarkdownIt()

const loading = ref(false)
const detailVisible = ref(false)
const currentNotice = ref(null)
const noticeList = ref([])

const fetchNotices = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/notice/list',
      method: 'get'
    })
    if (res.code === 200) {
      noticeList.value = res.data || []
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取公告列表失败')
  } finally {
    loading.value = false
  }
}

const viewDetail = async (notice) => {
  currentNotice.value = notice
  detailVisible.value = true
}

const getNoticeIcon = (type) => {
  const icons = { 1: Notification, 2: Bell, 3: Message }
  return icons[type] || Message
}

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const getPreviewContent = (content) => {
  if (!content) return ''
  const html = md.render(content)
  const text = html.replace(/<[^>]+>/g, '')
  return text.length > 180 ? text.substring(0, 180) + '...' : text
}

const renderMarkdown = (content) => {
  if (!content) return ''
  return md.render(content)
}

onMounted(() => {
  fetchNotices()
})
</script>

<style scoped>
.notice-list-page {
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

.notice-icon-large {
  font-size: 64px;
  animation: notice-bounce 2s ease-in-out infinite;
}

@keyframes notice-bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

/* 公告卡片 */
.notice-card {
  border-radius: 16px;
  overflow: hidden;
}

/* 公告列表 */
.notice-items {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 0;
}

.notice-item {
  display: flex;
  gap: 20px;
  padding: 24px;
  background: #fff;
  border: 1px solid #e6e6e6;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.notice-item:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  border-color: #409EFF;
  transform: translateY(-2px);
}

.notice-item-highlight {
  border-color: #f56c6c;
  background: linear-gradient(135deg, #fef0f0 0%, #fff 100%);
}

.notice-item-highlight:hover {
  box-shadow: 0 8px 24px rgba(245, 108, 108, 0.2);
}

.notice-left {
  flex-shrink: 0;
}

.notice-icon-wrapper {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.notice-item:not(.notice-item-highlight) .notice-icon-wrapper {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.notice-item-highlight .notice-icon-wrapper {
  background: linear-gradient(135deg, #f56c6c 0%, #e74c3c 100%);
}

.notice-center {
  flex: 1;
  min-width: 0;
}

.notice-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.notice-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 10px 0;
  line-height: 1.4;
}

.notice-content {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.notice-right {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  min-width: 120px;
}

.notice-date {
  font-size: 13px;
  color: #999;
}

.notice-views {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #999;
}

.read-more {
  font-size: 13px;
}

/* 详情对话框 */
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

.notice-detail {
  max-height: 60vh;
  overflow-y: auto;
  padding: 8px;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #888;
}

.detail-content {
  font-size: 15px;
  line-height: 1.8;
  color: #333;
}

/* Markdown 样式 */
.markdown-body {
  font-size: 15px;
  line-height: 1.8;
  color: #333;
}

.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3) {
  margin-top: 24px;
  margin-bottom: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.markdown-body :deep(p) {
  margin-bottom: 16px;
}

.markdown-body :deep(a) {
  color: #409EFF;
}

.markdown-body :deep(code) {
  background: #f6f8fa;
  padding: 2px 6px;
  border-radius: 4px;
}

.markdown-body :deep(pre) {
  background: #f6f8fa;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
}

.markdown-body :deep(ul),
.markdown-body :deep(ol) {
  padding-left: 24px;
  margin-bottom: 16px;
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

  .notice-item {
    flex-direction: column;
    gap: 16px;
  }

  .notice-right {
    flex-direction: row;
    justify-content: flex-start;
    width: 100%;
  }
}
</style>
