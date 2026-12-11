/**
 * 路由配置 — 通用后台管理系统模板
 * 包含路由守卫：未登录跳转登录页，已登录访问登录页跳转首页
 */
import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

NProgress.configure({ showSpinner: false })

const appTitle = import.meta.env.VITE_APP_TITLE || '毕业设计系统'

const routes: RouteRecordRaw[] = [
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
    component: () => import('@/layout/MainLayout.vue'),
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
      },
      {
        path: 'operation-log',
        name: 'OperationLog',
        component: () => import('@/views/system/OperationLogView.vue'),
        meta: { title: '操作日志', icon: 'Document' }
      },
      {
        path: 'file',
        name: 'FileManager',
        component: () => import('@/views/system/FileManagerView.vue'),
        meta: { title: '文件管理', icon: 'Folder' }
      },
      {
        path: 'dict',
        name: 'Dict',
        component: () => import('@/views/system/DictView.vue'),
        meta: { title: '字典管理', icon: 'Collection' }
      },
      {
        path: 'config',
        name: 'Config',
        component: () => import('@/views/system/ConfigView.vue'),
        meta: { title: '参数配置', icon: 'Setting' }
      },
      {
        path: 'user',
        name: 'UserManagement',
        component: () => import('@/views/system/UserManagementView.vue'),
        meta: { title: '用户管理', icon: 'UserFilled' }
      },
      {
        path: 'ai-query',
        name: 'AiQuery',
        component: () => import('@/views/ai/AiQueryView.vue'),
        meta: { title: 'AI 智能查询', icon: 'ChatDotRound' }
      },
      {
        path: 'ai-file',
        name: 'AiFile',
        component: () => import('@/views/ai/AiFileView.vue'),
        meta: { title: 'AI 文件分析', icon: 'Picture' }
      }
    ]
  },
  {
    path: '/data-screen',
    name: 'DataScreen',
    component: () => import('@/views/data-screen/DataScreenView.vue'),
    meta: { title: '数据大屏' }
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
  NProgress.start()

  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - ${appTitle}` : appTitle

  const userStore = useUserStore()

  // 已登录用户访问登录页 → 重定向到首页
  if (to.path === '/login' && userStore.isLoggedIn) {
    NProgress.done()
    return next('/dashboard')
  }

  // 未登录用户访问需要认证的页面 → 跳转登录页
  if (!to.meta.noAuth && !userStore.isLoggedIn) {
    NProgress.done()
    return next('/login')
  }

  // 普通用户访问管理员页面 → 重定向到首页
  const adminPaths = ['/operation-log', '/dict', '/config', '/user', '/ai-query']
  if (adminPaths.includes(to.path) && userStore.isLoggedIn && !userStore.isAdmin) {
    NProgress.done()
    return next('/dashboard')
  }

  next()
})

// 路由后置守卫
router.afterEach(() => {
  NProgress.done()
})

export default router
