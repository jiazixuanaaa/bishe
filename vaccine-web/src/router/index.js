import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

// 路由配置
const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  // 医护端路由
  {
    path: '/medical',
    name: 'Medical',
    component: () => import('@/layout/MedicalLayout.vue'),
    redirect: '/medical/dashboard',
    meta: { title: '医护工作台', requiresAuth: true, role: 'medical' },
    children: [
      {
        path: 'dashboard',
        name: 'MedicalDashboard',
        component: () => import('@/views/medical/dashboard/index.vue'),
        meta: { title: '工作台', icon: 'Odometer' }
      },
      {
        path: 'appointment',
        name: 'MedicalAppointment',
        component: () => import('@/views/medical/appointment/index.vue'),
        meta: { title: '预约管理', icon: 'Calendar' }
      },
      {
        path: 'vaccination',
        name: 'MedicalVaccination',
        component: () => import('@/views/medical/vaccination/index.vue'),
        meta: { title: '接种登记', icon: 'DocumentAdd' }
      },
      {
        path: 'record',
        name: 'MedicalRecord',
        component: () => import('@/views/medical/record/index.vue'),
        meta: { title: '接种记录', icon: 'Notebook' }
      },
      {
        path: 'reminder',
        name: 'MedicalReminder',
        component: () => import('@/views/medical/reminder/index.vue'),
        meta: { title: '接种提醒', icon: 'Bell' }
      }
    ]
  },
  // 管理员端路由
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/layout/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { title: '管理后台', requiresAuth: true, role: 'admin' },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/dashboard/index.vue'),
        meta: { title: '数据统计', icon: 'DataLine' }
      },
      {
        path: 'user',
        name: 'UserManagement',
        component: () => import('@/views/admin/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'staff',
        name: 'StaffManagement',
        component: () => import('@/views/admin/staff/index.vue'),
        meta: { title: '医护管理', icon: 'Avatar' }
      },
      {
        path: 'child',
        name: 'ChildManagement',
        component: () => import('@/views/admin/child/index.vue'),
        meta: { title: '儿童档案', icon: 'Files' }
      },
      {
        path: 'vaccine',
        name: 'VaccineManagement',
        component: () => import('@/views/admin/vaccine/index.vue'),
        meta: { title: '疫苗管理', icon: 'FirstAidKit' }
      },
      {
        path: 'plan-rule',
        name: 'PlanRuleManagement',
        component: () => import('@/views/admin/plan-rule/index.vue'),
        meta: { title: '计划规则', icon: 'Setting' }
      },
      {
        path: 'clinic',
        name: 'ClinicManagement',
        component: () => import('@/views/admin/clinic/index.vue'),
        meta: { title: '门诊管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/admin/statistics/index.vue'),
        meta: { title: '统计报表', icon: 'TrendCharts' }
      },
      {
        path: 'knowledge',
        name: 'KnowledgeManagement',
        component: () => import('@/views/admin/knowledge/index.vue'),
        meta: { title: '知识管理', icon: 'Reading' }
      },
      {
        path: 'community',
        name: 'CommunityManagement',
        component: () => import('@/views/admin/community/index.vue'),
        meta: { title: '社区管理', icon: 'ChatDotSquare' }
      },
      {
        path: 'message',
        name: 'MessageManagement',
        component: () => import('@/views/admin/message/index.vue'),
        meta: { title: '消息管理', icon: 'Message' }
      }
    ]
  },
  // 404页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 婴幼儿疫苗接种系统` : '婴幼儿疫苗接种系统'

  const userStore = useUserStore()

  // 如果需要登录且未登录，跳转到登录页
  if (to.meta.requiresAuth && !userStore.token) {
    next('/login')
    return
  }

  // 如果已登录访问登录页，根据角色跳转到对应首页
  if (to.path === '/login' && userStore.token) {
    if (userStore.userInfo.role === 'admin') {
      next('/admin/dashboard')
    } else if (userStore.userInfo.role === 'medical') {
      next('/medical/dashboard')
    } else {
      next()
    }
    return
  }

  // 权限验证：检查当前用户角色是否匹配路由要求的角色
  if (to.meta.role && userStore.userInfo.role !== to.meta.role) {
    ElMessage.error('您没有权限访问此页面')
    next(from.path)
    return
  }

  next()
})

export default router

