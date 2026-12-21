import { createRouter, createWebHistory } from 'vue-router'
import { authState } from './stores/auth'

const routes = [
  { path: '/login', name: 'login', component: () => import('./views/Login.vue'), meta: { public: true } },
  { path: '/register', name: 'register', component: () => import('./views/Register.vue'), meta: { public: true } },
  { path: '/forgot-password', name: 'forgot', component: () => import('./views/ForgotPassword.vue'), meta: { public: true } },
  { path: '/admin/login', name: 'admin-login', component: () => import('./views/AdminLogin.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('./layouts/UserLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'dashboard', component: () => import('./views/user/Dashboard.vue') },
      { path: 'items', name: 'items', component: () => import('./views/user/Items.vue') },
      { path: 'items/new', name: 'item-create', component: () => import('./views/user/ItemForm.vue') },
      { path: 'items/:id', name: 'item-detail', component: () => import('./views/user/ItemDetail.vue') },
      { path: 'items/:id/edit', name: 'item-edit', component: () => import('./views/user/ItemForm.vue') },
      { path: 'matches', name: 'matches', component: () => import('./views/user/Matches.vue') },
      { path: 'heatmap', name: 'heatmap', component: () => import('./views/user/Heatmap.vue') },
      { path: 'map', name: 'map', component: () => import('./views/user/CampusMap.vue') },
      { path: 'about', name: 'about', component: () => import('./views/user/About.vue') }
    ]
  },
  {
    path: '/admin',
    component: () => import('./layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '', name: 'admin-dashboard', component: () => import('./views/admin/AdminDashboard.vue') },
      { path: 'items', name: 'admin-items', component: () => import('./views/admin/AdminItems.vue') },
      { path: 'users', name: 'admin-users', component: () => import('./views/admin/AdminUsers.vue') },
      { path: 'categories', name: 'admin-categories', component: () => import('./views/admin/AdminCategories.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('./views/NotFound.vue'), meta: { public: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to) => {
  const loggedIn = !!authState.token
  const user = authState.user
  if (to.meta.requiresAuth && !loggedIn) {
    return { path: to.path.startsWith('/admin') ? '/admin/login' : '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && user?.role !== 'ADMIN') {
    return '/admin/login'
  }
  if (loggedIn && (to.path === '/login' || to.path === '/register' || to.path === '/forgot-password')) {
    return '/'
  }
  if (loggedIn && to.path === '/admin/login' && user?.role === 'ADMIN') {
    return '/admin'
  }
  return true
})

export default router
