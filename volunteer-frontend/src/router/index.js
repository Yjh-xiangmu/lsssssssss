import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', public: true }
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('@/views/ForgotPassword.vue'),
    meta: { title: '忘记密码', public: true }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页', public: true }
  },
  {
    path: '/activity/:id',
    name: 'ActivityDetail',
    component: () => import('@/views/ActivityDetail.vue'),
    meta: { title: '活动详情', public: true }
  },
  {
    path: '/articles',
    name: 'ArticleList',
    component: () => import('@/views/ArticleList.vue'),
    meta: { title: '资讯列表', public: true }
  },
  {
    path: '/article/:id',
    name: 'ArticleDetail',
    component: () => import('@/views/ArticleDetail.vue'),
    meta: { title: '资讯详情', public: true }
  },
  {
    path: '/products',
    name: 'PointsMall',
    component: () => import('@/views/PointsMall.vue'),
    meta: { title: '积分商城' }
  },
  {
    path: '/my-activities',
    name: 'MyActivities',
    component: () => import('@/views/MyActivities.vue'),
    meta: { title: '我的活动', roles: [1] }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '个人中心' }
  },
  {
    path: '/badges',
    name: 'Badges',
    component: () => import('@/views/Badges.vue'),
    meta: { title: '勋章与成长', roles: [1] }
  },
  {
    path: '/certificates',
    name: 'Certificates',
    component: () => import('@/views/Certificates.vue'),
    meta: { title: '我的证书', roles: [1] }
  },
  {
    path: '/service-records',
    name: 'ServiceRecords',
    component: () => import('@/views/ServiceRecords.vue'),
    meta: { title: '服务记录', roles: [1] }
  },
  {
    path: '/exchange-records',
    name: 'ExchangeRecords',
    component: () => import('@/views/ExchangeRecords.vue'),
    meta: { title: '兑换记录', roles: [1] }
  },
  {
    path: '/notifications',
    name: 'Notifications',
    component: () => import('@/views/Notifications.vue'),
    meta: { title: '消息通知' }
  },
  {
    path: '/ai-chat',
    name: 'AiChat',
    component: () => import('@/views/AiChat.vue'),
    meta: { title: 'AI助手' }
  },
  // Organizer routes
  {
    path: '/organizer/dashboard',
    name: 'OrganizerDashboard',
    component: () => import('@/views/organizer/Dashboard.vue'),
    meta: { title: '组织者工作台', roles: [2, 3] }
  },
  {
    path: '/organizer/activities',
    name: 'OrganizerActivities',
    component: () => import('@/views/organizer/Activities.vue'),
    meta: { title: '活动管理', roles: [2, 3] }
  },
  {
    path: '/organizer/activity/create',
    name: 'OrganizerActivityCreate',
    component: () => import('@/views/organizer/ActivityForm.vue'),
    meta: { title: '创建活动', roles: [2, 3] }
  },
  {
    path: '/organizer/activity/edit/:id',
    name: 'OrganizerActivityEdit',
    component: () => import('@/views/organizer/ActivityForm.vue'),
    meta: { title: '编辑活动', roles: [2, 3] }
  },
  {
    path: '/organizer/enrollments/:activityId',
    name: 'OrganizerEnrollments',
    component: () => import('@/views/organizer/Enrollments.vue'),
    meta: { title: '报名管理', roles: [2, 3] }
  },
  {
    path: '/organizer/makeup-audit',
    name: 'OrganizerMakeupAudit',
    component: () => import('@/views/organizer/MakeupAudit.vue'),
    meta: { title: '补录审核', roles: [2, 3] }
  },
  // Admin routes
  {
    path: '/admin/dashboard',
    name: 'AdminDashboard',
    component: () => import('@/views/admin/Dashboard.vue'),
    meta: { title: '管理仪表盘', roles: [3] }
  },
  {
    path: '/admin/users',
    name: 'AdminUsers',
    component: () => import('@/views/admin/Users.vue'),
    meta: { title: '用户管理', roles: [3] }
  },
  {
    path: '/admin/activities',
    name: 'AdminActivities',
    component: () => import('@/views/admin/Activities.vue'),
    meta: { title: '活动管理', roles: [3] }
  },
  {
    path: '/admin/products',
    name: 'AdminProducts',
    component: () => import('@/views/admin/Products.vue'),
    meta: { title: '商品管理', roles: [3] }
  },
  {
    path: '/admin/articles',
    name: 'AdminArticles',
    component: () => import('@/views/admin/Articles.vue'),
    meta: { title: '资讯管理', roles: [3] }
  },
  {
    path: '/admin/activity-types',
    name: 'AdminActivityTypes',
    component: () => import('@/views/admin/ActivityTypes.vue'),
    meta: { title: '活动类型管理', roles: [3] }
  },
  {
    path: '/admin/exchange-orders',
    name: 'AdminExchangeOrders',
    component: () => import('@/views/admin/ExchangeOrders.vue'),
    meta: { title: '兑换订单', roles: [3] }
  },
  {
    path: '/admin/statistics',
    name: 'AdminStatistics',
    component: () => import('@/views/admin/Statistics.vue'),
    meta: { title: '数据统计', roles: [3] }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Global navigation guard: check auth and role
router.beforeEach((to, from, next) => {
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + '社区志愿者管理系统'

  // Public routes are accessible without login
  if (to.meta.public) {
    // Redirect to home if already logged in and trying to access login/register
    if (to.name === 'Login' || to.name === 'Register') {
      const store = useUserStore()
      if (store.isLoggedIn) {
        // Organizer defaults to dashboard, others to home
        if (store.userType === 2) return next('/organizer/dashboard')
        return next('/')
      }
    }
    return next()
  }

  const store = useUserStore()

  // Not logged in: redirect to login
  if (!store.isLoggedIn) {
    return next({ name: 'Login', query: { redirect: to.fullPath } })
  }

  // Role check: if route has roles restriction
  if (to.meta.roles && !to.meta.roles.includes(store.userType)) {
    // Organizer redirected to their dashboard instead of home
    if (store.userType === 2) return next('/organizer/dashboard')
    return next('/')
  }

  next()
})

export default router
