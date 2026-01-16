import { createRouter, createWebHistory } from 'vue-router'

import { routes } from './routes'

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior(_to, _from, savedPosition) {
    // 如果有保存的位置（前进/后退），使用它
    if (savedPosition) {
      return savedPosition
    }
    // 否则滚动到顶部（新页面）
    return { top: 0 }
  },
  routes
})

// 路由守卫：检查用户是否已登录
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('erp_token')
  const isAuthRoute = to.path.startsWith('/auth')
  
  // 如果未登录且不是访问认证页面，重定向到登录页
  if (!token && !isAuthRoute) {
    next('/auth/login')
  }
  // 其他情况正常访问
  else {
    next()
  }
})

export default router