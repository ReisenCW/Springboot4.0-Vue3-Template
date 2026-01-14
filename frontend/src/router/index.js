import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'welcome',
    component: () => import('@/views/WelcomeView.vue'),
    children: [
      {
        path: '',
        name: 'welcome-login',
        component: () => import('@/components/welcome/LoginPage.vue')
      },
      {
        path: 'register',
        name: 'welcome-register',
        component: () => import('@/components/welcome/RegisterPage.vue')
      },
      {
        path: 'forget',
        name: 'welcome-forget',
        component: () => import('@/components/welcome/ForgetPage.vue')
      }
    ]
  }, 
  {
    path: '/index',
    name: 'index',
    component: () => import('@/views/IndexView.vue'),
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  linkActiveClass: 'router-link-active',
  scrollBehavior(to, from, savedPosition) {
    return savedPosition || {top: 0}
  },
})

export default router
