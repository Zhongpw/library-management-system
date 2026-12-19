import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import MainLayout from '@/layout/MainLayout.vue'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'books',
        name: 'Books',
        component: () => import('@/views/BookListView.vue'),
        meta: { title: '图书管理' }
      },
      {
        path: 'readers',
        name: 'Readers',
        component: () => import('@/views/ReaderListView.vue'),
        meta: { title: '读者管理', roles: ['ADMIN'] }
      },
      {
        path: 'borrow',
        name: 'Borrow',
        component: () => import('@/views/BorrowManageView.vue'),
        meta: { title: '借阅管理', roles: ['ADMIN'] }
      },
      {
        path: 'records',
        name: 'Records',
        component: () => import('@/views/BorrowRecordView.vue'),
        meta: { title: '借阅记录' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/ProfileView.vue'),
        meta: { title: '个人信息' }
      }
    ]
  },
  { path: '/home', redirect: '/dashboard' },
  { path: '/borrows', redirect: '/borrow' },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  document.title = to.meta.title ? `${to.meta.title} - 图书管理系统` : '图书管理系统'

  const authStore = useAuthStore()

  if (to.meta.public) {
    if (to.path === '/login' && authStore.isLoggedIn) {
      return { path: '/dashboard' }
    }
    return true
  }

  // 未登录自动跳转登录页，并记录原访问地址
  if (!authStore.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  // 本地只有 Token 没有用户信息时，补查一次当前用户
  if (!authStore.user) {
    try {
      await authStore.fetchUserInfo()
    } catch {
      authStore.logout()
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }

  // 角色权限校验
  if (to.meta.roles && !to.meta.roles.includes(authStore.user.role)) {
    ElMessage.warning('无权限访问该页面')
    return { path: '/dashboard' }
  }

  return true
})

export default router
