import { createRouter, createWebHistory } from 'vue-router'
import Home from './views/Home.vue'
import Auth from './views/Auth.vue'

const routes = [
  { path: '/', component: Home },
  { path: '/login', component: Auth },
  { path: '/goods/:id', component: () => import('./views/GoodsDetail.vue') },
  { path: '/seller/:id', component: () => import('./views/SellerProfile.vue') },
  { path: '/publish/:id?', component: () => import('./views/Publish.vue'), meta: { auth: true, seller: true } },
  { path: '/user', component: () => import('./views/UserCenter.vue'), meta: { auth: true } },
  { path: '/admin', component: () => import('./views/Admin.vue'), meta: { auth: true, admin: true } }
]

const router = createRouter({ history: createWebHistory(), routes, scrollBehavior: () => ({ top: 0 }) })
router.beforeEach(to => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  if (to.meta.auth && !token) return { path: '/login', query: { redirect: to.fullPath } }
  if (to.meta.admin && user?.role !== 'ADMIN') return '/'
  if (to.meta.seller && !['SELLER', 'ADMIN'].includes(user?.role)) {
    return { path: '/user', query: { needSeller: '1' } }
  }
})
export default router