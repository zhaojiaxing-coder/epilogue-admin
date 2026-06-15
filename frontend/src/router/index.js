/**
 * 路由配置 — 通用后台管理系统模板
 * 包含路由守卫：未登录跳转登录页，已登录访问登录页跳转首页
 */
import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import MainLayout from '@/layout/MainLayout.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/',
    component: MainLayout,
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '系统首页', icon: 'Odometer' }
      },
      {
        path: 'table',
        name: 'Table',
        component: () => import('@/views/table/TableView.vue'),
        meta: { title: '数据列表', icon: 'List' }
      },
      {
        path: 'form',
        name: 'FormAdd',
        component: () => import('@/views/form/FormView.vue'),
        meta: { title: '新增记录', icon: 'Edit' }
      },
      {
        path: 'form/:id',
        name: 'FormEdit',
        component: () => import('@/views/form/FormView.vue'),
        meta: { title: '编辑记录', hidden: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/ProfileView.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/NotFoundView.vue'),
    meta: { title: '404', noAuth: true }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 通用后台管理系统` : '通用后台管理系统'

  const userStore = useUserStore()

  // 已登录用户访问登录页 → 重定向到首页
  if (to.path === '/login' && userStore.isLoggedIn) {
    return next('/dashboard')
  }

  // 未登录用户访问需要认证的页面 → 跳转登录页
  if (!to.meta.noAuth && !userStore.isLoggedIn) {
    return next('/login')
  }

  next()
})

// 路由后置守卫：确保每次导航后重置滚动位置
router.afterEach(() => {
  window.scrollTo({ top: 0, behavior: 'smooth' })
})

export default router