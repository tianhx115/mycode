import { createRouter, createWebHistory } from 'vue-router'
import { getSession } from '../utils/auth'
import { roles } from '../services/systemService'

const routes = [
  { path: '/', redirect: '/login' },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/LoginView.vue')
  },
  {
    path: '/student',
    name: 'StudentDashboard',
    component: () => import('../views/StudentDashboard.vue'),
    meta: { role: roles.STUDENT }
  },
  {
    path: '/teacher',
    name: 'TeacherDashboard',
    component: () => import('../views/TeacherDashboard.vue'),
    meta: { role: roles.TEACHER }
  },
  {
    path: '/admin',
    name: 'AdminDashboard',
    component: () => import('../views/AdminDashboard.vue'),
    meta: { role: roles.ADMIN }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  if (to.path === '/login') {
    next()
    return
  }
  const session = getSession()
  if (!session) {
    next('/login')
    return
  }
  if (to.meta.role && to.meta.role !== session.user.role) {
    next('/login')
    return
  }
  next()
})

export default router