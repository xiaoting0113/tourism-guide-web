import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'Home', component: () => import('../views/Home.vue') },
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/Register.vue') },
  { path: '/destination', name: 'Destination', component: () => import('../views/DestinationList.vue') },
  { path: '/destination/:id', name: 'DestinationDetail', component: () => import('../views/DestinationDetail.vue') },
  { path: '/guide', name: 'Guide', component: () => import('../views/GuideList.vue') },
  { path: '/guide/:id', name: 'GuideDetail', component: () => import('../views/GuideDetail.vue') },
  { path: '/guide/edit/:id?', name: 'GuideEdit', component: () => import('../views/GuideEdit.vue'), meta: { auth: true } },
  { path: '/plan', name: 'Plan', component: () => import('../views/PlanList.vue') },
  { path: '/plan/edit/:id?', name: 'PlanEdit', component: () => import('../views/PlanEdit.vue'), meta: { auth: true } },
  { path: '/plan/detail/:id', name: 'PlanDetail', component: () => import('../views/PlanDetail.vue') },
  { path: '/booking', name: 'Booking', component: () => import('../views/GuideServiceList.vue') },
  { path: '/booking/:userId', name: 'BookingDetail', component: () => import('../views/GuideServiceDetail.vue') },
  { path: '/profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { auth: true } },
  { path: '/pay-result', name: 'PayResult', component: () => import('../views/PayResult.vue') },
  { path: '/admin/dashboard', name: 'AdminDashboard', component: () => import('../views/admin/Dashboard.vue'), meta: { auth: true, admin: true } },
  { path: '/admin/users', name: 'AdminUsers', component: () => import('../views/admin/Users.vue'), meta: { auth: true, admin: true } },
  { path: '/admin/guides', name: 'AdminGuides', component: () => import('../views/admin/Guides.vue'), meta: { auth: true, admin: true } },
  { path: '/admin/bookings', name: 'AdminBookings', component: () => import('../views/admin/Bookings.vue'), meta: { auth: true, admin: true } },
  { path: '/admin/destinations', name: 'AdminDestinations', component: () => import('../views/admin/Destinations.vue'), meta: { auth: true, admin: true } },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const roleType = localStorage.getItem('roleType')
  if (to.meta.auth && !token) {
    return next('/login')
  }
  if (to.meta.admin && roleType !== 'ADMIN') {
    return next('/')
  }
  next()
})

export default router
