<template>
  <div class="order-confirm-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-text">
          <h1 class="page-title">
            <el-icon><Document /></el-icon>
            订单确认
          </h1>
          <p class="page-subtitle">填写乘客信息并完成支付</p>
        </div>
        <div class="header-decoration">
          <div class="order-icon">📝</div>
        </div>
      </div>
    </div>

    <el-card class="confirm-card" shadow="never">
      <!-- 步骤条 -->
      <div class="steps-wrapper">
        <el-steps :active="activeStep" finish-status="success" align-center>
          <el-step title="填写订单" description="填写乘客信息">
            <template #icon>
              <div class="step-icon"><el-icon><Edit /></el-icon></div>
            </template>
          </el-step>
          <el-step title="支付订单" description="选择支付方式">
            <template #icon>
              <div class="step-icon"><el-icon><Wallet /></el-icon></div>
            </template>
          </el-step>
          <el-step title="完成" description="购票成功">
            <template #icon>
              <div class="step-icon"><el-icon><CircleCheck /></el-icon></div>
            </template>
          </el-step>
        </el-steps>
      </div>

      <!-- 步骤 1: 填写订单 -->
      <div v-show="activeStep === 0" class="step-content">
        <!-- 车次信息卡片 -->
        <div class="train-info-card">
          <div class="card-title">
            <el-icon><Ticket /></el-icon>
            车次信息
          </div>
          <el-descriptions :column="3" border class="train-descriptions">
            <el-descriptions-item label="车次">{{ route.query.trainCode }}</el-descriptions-item>
            <el-descriptions-item label="座位类型">{{ seatTypeName }}</el-descriptions-item>
            <el-descriptions-item label="乘车日期">{{ route.query.trainDate || '今日' }}</el-descriptions-item>
            <el-descriptions-item label="出发站">{{ route.query.fromStation }}</el-descriptions-item>
            <el-descriptions-item label="到达站">{{ route.query.toStation }}</el-descriptions-item>
            <el-descriptions-item label="票价">
              <span class="price-text">¥{{ route.query.price }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 乘客信息 -->
        <div class="passenger-section">
          <div class="section-title">
            <el-icon><User /></el-icon>
            乘客信息
            <span class="passenger-count">共 {{ passengers.length }} 人</span>
          </div>

          <div class="passenger-list">
            <div
              v-for="(passenger, index) in passengers"
              :key="index"
              class="passenger-card"
            >
              <div class="passenger-header">
                <div class="passenger-index">
                  <el-icon><UserFilled /></el-icon>
                  乘客 {{ index + 1 }}
                </div>
                <el-button
                  v-if="passengers.length > 1"
                  type="danger"
                  link
                  @click="removePassenger(index)"
                >
                  <el-icon><Delete /></el-icon> 删除
                </el-button>
              </div>
              <el-form :inline="true">
                <el-form-item label="姓名">
                  <el-input
                    v-model="passenger.name"
                    placeholder="请输入姓名"
                    prefix-icon="User"
                    style="width: 160px"
                  />
                </el-form-item>
                <el-form-item label="身份证号">
                  <el-input
                    v-model="passenger.idCard"
                    placeholder="请输入身份证号"
                    style="width: 220px"
                  />
                </el-form-item>
                <el-form-item label="类型">
                  <el-select v-model="passenger.passengerType" style="width: 110px">
                    <el-option label="成人" :value="1" />
                    <el-option label="儿童" :value="2" />
                    <el-option label="学生" :value="3" />
                  </el-select>
                </el-form-item>
              </el-form>
            </div>
          </div>

          <el-button type="primary" plain @click="addPassenger" class="add-passenger-btn">
            <el-icon><Plus /></el-icon> 添加乘客
          </el-button>
        </div>

        <!-- 总计金额 -->
        <div class="total-section">
          <div class="total-content">
            <span class="total-label">订单总计：</span>
            <span class="total-price">¥{{ totalPrice }}</span>
          </div>
          <el-button type="primary" size="large" @click="submitOrder" :loading="submitting" class="submit-btn">
            <el-icon><Check /></el-icon> 提交订单
          </el-button>
        </div>
      </div>

      <!-- 步骤 2: 支付 -->
      <div v-show="activeStep === 1" class="step-content step-success">
        <div class="success-wrapper">
          <div class="success-icon">
            <el-icon><CircleCheckFilled /></el-icon>
          </div>
          <h2 class="success-title">订单提交成功</h2>
          <p class="success-subtitle">订单号：{{ orderNo }}</p>
          <div class="success-actions">
            <el-button type="primary" size="large" @click="handlePay">
              <el-icon><Wallet /></el-icon> 立即支付
            </el-button>
            <el-button size="large" @click="skipPay">稍后支付</el-button>
          </div>
        </div>
      </div>

      <!-- 步骤 3: 完成 -->
      <div v-show="activeStep === 2" class="step-content step-success">
        <div class="success-wrapper">
          <div class="success-icon">
            <el-icon><SuccessFilled /></el-icon>
          </div>
          <h2 class="success-title">支付成功</h2>
          <p class="success-subtitle">祝您旅途愉快！</p>
          <div class="success-actions">
            <el-button type="primary" size="large" @click="goToOrders">
              <el-icon><Document /></el-icon> 查看订单
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createOrder, payOrder } from '@/api'
import { useUserStore } from '@/stores/user'
import {
  Document, Ticket, User, UserFilled, Edit, Wallet, CircleCheck,
  CircleCheckFilled, SuccessFilled, Check, Delete, Plus
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeStep = ref(0)
const orderNo = ref('')
const submitting = ref(false)

const passengers = ref([
  { name: '', idCard: '', passengerType: 1 }
])

const seatTypeName = computed(() => {
  const types = { 1: '二等座', 2: '一等座', 3: '商务座', 4: '硬座', 5: '硬卧', 6: '软卧' }
  return types[route.query.seatType] || '未知'
})

const totalPrice = computed(() => {
  const price = parseFloat(route.query.price) || 0
  return (price * passengers.value.length).toFixed(2)
})

const addPassenger = () => {
  passengers.value.push({ name: '', idCard: '', passengerType: 1 })
}

const removePassenger = (index) => {
  passengers.value.splice(index, 1)
}

const submitOrder = async () => {
  // 验证乘客信息
  for (let p of passengers.value) {
    if (!p.name || !p.idCard) {
      ElMessage.warning('请填写完整的乘客信息')
      return
    }
    // 验证身份证号
    if (!/^\d{17}[\dXx]$/.test(p.idCard)) {
      ElMessage.warning('请输入正确的身份证号')
      return
    }
  }

  submitting.value = true
  try {
    const res = await createOrder({
      userId: userStore.userInfo.userId,
      trainId: parseInt(route.query.trainId),
      trainCode: route.query.trainCode,
      trainDate: new Date().toISOString().split('T')[0],
      fromStation: route.query.fromStation,
      toStation: route.query.toStation,
      seatType: parseInt(route.query.seatType),
      price: route.query.price,
      passengers: passengers.value
    })
    orderNo.value = res.data.orderNo
    activeStep.value = 1
    ElMessage.success('订单提交成功，请支付')
  } catch (error) {
    console.error(error)
    ElMessage.error('提交订单失败')
  } finally {
    submitting.value = false
  }
}

const handlePay = async () => {
  try {
    await payOrder(orderNo.value, 1)
    activeStep.value = 2
  } catch (error) {
    console.error(error)
    ElMessage.error('支付失败')
  }
}

const skipPay = () => {
  ElMessage.success('您可以稍后在订单列表中支付')
  router.push('/orders')
}

const goToOrders = () => {
  router.push('/orders')
}
</script>

<style scoped>
.order-confirm-page {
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

.order-icon {
  font-size: 56px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

/* 卡片样式 */
.confirm-card {
  border-radius: 16px;
  overflow: hidden;
}

/* 步骤条 */
.steps-wrapper {
  padding: 30px 20px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  margin: -20px -20px 20px -20px;
  border-bottom: 1px solid #e6e6e6;
}

.step-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409EFF 0%, #00C6FB 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

:deep(.el-step__title) {
  font-size: 16px;
  font-weight: 600;
}

:deep(.el-step__description) {
  font-size: 13px;
  margin-top: 8px;
}

/* 车次信息卡片 */
.train-info-card {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 24px;
  border: 1px solid #b3d8ff;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1e3a5f;
  margin-bottom: 16px;
}

.train-descriptions {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.price-text {
  color: #f56c6c;
  font-weight: 600;
  font-size: 16px;
}

/* 乘客信息区域 */
.passenger-section {
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 2px solid #f0f0f0;
}

.passenger-count {
  font-size: 13px;
  color: #999;
  font-weight: normal;
  margin-left: auto;
}

.passenger-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.passenger-card {
  background: #fff;
  border: 1px solid #e6e6e6;
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s;
}

.passenger-card:hover {
  border-color: #409EFF;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.15);
}

.passenger-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.passenger-index {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
  font-weight: 600;
  color: #1e3a5f;
}

/* 添加乘客按钮 */
.add-passenger-btn {
  width: 100%;
  margin-top: 16px;
  padding: 14px 24px;
  font-size: 15px;
}

/* 总计区域 */
.total-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px;
  background: linear-gradient(135deg, #fef6f6 0%, #fff 100%);
  border-radius: 12px;
  border: 1px solid #ffdada;
  margin-top: 24px;
}

.total-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.total-label {
  font-size: 18px;
  color: #333;
}

.total-price {
  font-size: 32px;
  color: #f56c6c;
  font-weight: 700;
  font-family: 'DIN Alternate', 'Arial', sans-serif;
}

.submit-btn {
  padding: 16px 40px;
  font-size: 16px;
  height: auto;
}

/* 成功状态 */
.step-success {
  padding: 60px 20px;
}

.success-wrapper {
  text-align: center;
  padding: 40px 20px;
}

.success-icon {
  width: 100px;
  height: 100px;
  margin: 0 auto 24px;
  border-radius: 50%;
  background: linear-gradient(135deg, #67C23A 0%, #52c41a 100%);
  color: #fff;
  font-size: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: success-pop 0.5s ease-out;
}

@keyframes success-pop {
  0% { transform: scale(0); opacity: 0; }
  50% { transform: scale(1.1); }
  100% { transform: scale(1); opacity: 1; }
}

.success-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 12px 0;
}

.success-subtitle {
  font-size: 16px;
  color: #666;
  margin: 0 0 32px 0;
}

.success-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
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

  .train-descriptions {
    font-size: 13px;
  }

  .total-section {
    flex-direction: column;
    gap: 20px;
    text-align: center;
  }

  .success-actions {
    flex-direction: column;
    align-items: center;
  }
}
</style>
