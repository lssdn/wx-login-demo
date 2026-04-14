import { createRouter, createWebHistory } from 'vue-router'
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'qrCode',
      component: () => import('@/views/wx/WxLoginQrCode.vue')
    },
    {
      path: '/wx/start',
      name: 'WxStart',
      component: () => import('@/views/wx/WxStart.vue')
    },
    {
      path: '/error',
      name: 'ErrorPage',
      component: () => import('@/views/Error404.vue')
    },
    {
      path: '/:catchAll(.*)',
      redirect: '/error'
    }
  ]
})
export default router
