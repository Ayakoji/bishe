import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/home',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'trains',
        name: 'Trains',
        component: () => import('@/views/trains/TrainList.vue'),
        meta: { title: '车次查询' }
      },
      {
        path: 'tickets',
        name: 'Tickets',
        component: () => import('@/views/tickets/TicketQuery.vue'),
        meta: { title: '余票查询' }
      },
      {
        path: 'notice',
        name: 'Notice',
        component: () => import('@/views/notice/NoticeList.vue'),
        meta: { title: '公告列表' }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('@/views/orders/OrderList.vue'),
        meta: { title: '我的订单' }
      },
      {
        path: 'orders/confirm',
        name: 'OrderConfirm',
        component: () => import('@/views/orders/OrderConfirm.vue'),
        meta: { title: '订单确认' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心' }
      },
      // 后台管理路由
      {
        path: 'admin/dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据大屏', requiresRole: 3 }
      },
      {
        path: 'admin/trains',
        name: 'AdminTrains',
        component: () => import('@/views/admin/TrainManage.vue'),
        meta: { title: '车次管理', requiresRole: 3 }
      },
      {
        path: 'admin/orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/OrderManage.vue'),
        meta: { title: '订单管理', requiresRole: 3 }
      },
      {
        path: 'admin/station',
        name: 'AdminStation',
        component: () => import('@/views/admin/StationManage.vue'),
        meta: { title: '站点管理', requiresRole: 3 }
      },
      {
        path: 'admin/notice',
        name: 'AdminNotice',
        component: () => import('@/views/admin/NoticeManage.vue'),
        meta: { title: '公告管理', requiresRole: 3 }
      },
      {
        path: 'admin/passenger',
        name: 'AdminPassenger',
        component: () => import('@/views/admin/PassengerManage.vue'),
        meta: { title: '乘客管理', requiresRole: 3 }
      },
      {
        path: 'admin/statistics',
        name: 'AdminStatistics',
        component: () => import('@/views/admin/Statistics.vue'),
        meta: { title: '运营统计', requiresRole: 3 }
      },
      {
        path: 'admin/blacklist',
        name: 'AdminBlacklist',
        component: () => import('@/views/admin/BlacklistManage.vue'),
        meta: { title: '黑名单管理', requiresRole: 3 }
      },
      {
        path: 'admin/log',
        name: 'AdminOperationLog',
        component: () => import('@/views/admin/OperationLog.vue'),
        meta: { title: '操作日志', requiresRole: 3 }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.path === '/login' && userStore.isLoggedIn) {
    next('/')
  } else {
    next()
  }
})

export default router
