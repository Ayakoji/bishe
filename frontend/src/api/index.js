import request from '@/utils/request'

// 用户登录（统一入口，支持管理员和普通用户）
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

// 用户注册
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

// 获取用户信息
export function getUserInfo(id) {
  return request({
    url: `/user/info/${id}`,
    method: 'get'
  })
}

// 车次列表
export function getTrainList(params) {
  return request({
    url: '/train/list',
    method: 'get',
    params
  })
}

// 车次详情
export function getTrainDetail(id) {
  return request({
    url: `/train/${id}`,
    method: 'get'
  })
}

// 余票查询
export function getTicketStock(params) {
  return request({
    url: '/ticket/query',
    method: 'get',
    params
  })
}

// 获取座位类型
export function getSeatTypes() {
  return request({
    url: '/ticket/seat-types',
    method: 'get'
  })
}

// 创建订单
export function createOrder(data) {
  return request({
    url: '/order',
    method: 'post',
    params: { userId: data.userId },
    data: {
      trainId: data.trainId,
      trainCode: data.trainCode,
      trainDate: data.trainDate,
      fromStation: data.fromStation,
      toStation: data.toStation,
      seatType: data.seatType,
      price: data.price,
      passengers: data.passengers
    }
  })
}

// 获取订单列表
export function getOrderList(params) {
  return request({
    url: '/order/list',
    method: 'get',
    params
  })
}

// 获取订单详情
export function getOrderDetail(orderNo) {
  return request({
    url: `/order/${orderNo}`,
    method: 'get'
  })
}

// 支付订单
export function payOrder(orderNo, paymentMethod) {
  return request({
    url: `/order/${orderNo}/pay`,
    method: 'post',
    params: { paymentMethod }
  })
}

// 取消订单
export function cancelOrder(orderNo, reason) {
  return request({
    url: `/order/${orderNo}/cancel`,
    method: 'post',
    params: { reason }
  })
}

// 退票申请
export function refundOrder(orderNo, refundType, reason) {
  return request({
    url: `/order/${orderNo}/refund`,
    method: 'post',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    data: `refundType=${refundType}&reason=${encodeURIComponent(reason)}`
  })
}

// 改签申请
export function changeOrder(orderNo, data) {
  const params = new URLSearchParams()
  params.append('newTrainId', data.newTrainId)
  params.append('newTrainDate', data.newTrainDate)
  params.append('newFromStation', data.newFromStation)
  params.append('newToStation', data.newToStation)
  params.append('newSeatType', data.newSeatType)

  return request({
    url: `/order/${orderNo}/change`,
    method: 'post',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    data: params
  })
}

// 后台 - 车次列表
export function getAdminTrainList(params) {
  return request({
    url: '/train/list',
    method: 'get',
    params
  })
}

// 后台 - 车次详情
export function getAdminTrainDetail(id) {
  return request({
    url: `/train/${id}`,
    method: 'get'
  })
}

// 后台 - 添加车次
export function addTrain(data) {
  return request({
    url: '/train',
    method: 'post',
    data
  })
}

// 后台 - 更新车次
export function updateTrain(data) {
  return request({
    url: '/train',
    method: 'put',
    data
  })
}

// 后台 - 删除车次
export function deleteTrain(id) {
  return request({
    url: `/train/${id}`,
    method: 'delete'
  })
}

// 后台 - 所有订单列表
export function getAllOrders(params) {
  return request({
    url: '/order/admin/all',
    method: 'get',
    params
  })
}

// 运营统计
export function getStatistics(params) {
  return request({
    url: '/admin/statistics',
    method: 'get',
    params
  })
}

// 站点管理
export function getStationList(params) {
  return request({
    url: '/admin/station/list',
    method: 'get',
    params
  })
}

export function getStationDetail(id) {
  return request({
    url: `/admin/station/${id}`,
    method: 'get'
  })
}

export function addStation(data) {
  return request({
    url: '/admin/station',
    method: 'post',
    data
  })
}

export function updateStation(data) {
  return request({
    url: '/admin/station',
    method: 'put',
    data
  })
}

export function deleteStation(id) {
  return request({
    url: `/admin/station/${id}`,
    method: 'delete'
  })
}

// 公告管理
export function getNoticeList(params) {
  return request({
    url: '/notice/admin/list',
    method: 'get',
    params
  })
}

export function getNoticeDetail(id) {
  return request({
    url: `/notice/${id}`,
    method: 'get'
  })
}

export function addNotice(data) {
  return request({
    url: '/notice',
    method: 'post',
    data
  })
}

export function updateNotice(data) {
  return request({
    url: '/notice',
    method: 'put',
    data
  })
}

export function deleteNotice(id) {
  return request({
    url: `/notice/${id}`,
    method: 'delete'
  })
}

// 乘客管理
export function getPassengerList(params) {
  return request({
    url: '/passenger/list',
    method: 'get',
    params
  })
}

export function addPassenger(data) {
  return request({
    url: '/passenger',
    method: 'post',
    data
  })
}

export function updatePassenger(data) {
  return request({
    url: '/passenger',
    method: 'put',
    data
  })
}

export function deletePassenger(id) {
  return request({
    url: `/passenger/${id}`,
    method: 'delete'
  })
}

// 车次批量生成
export function batchGenerateTrains(data) {
  return request({
    url: '/train/batch-generate',
    method: 'post',
    data
  })
}
