import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/dashboard' },
    { path: '/upload', name: 'upload', component: () => import('@/views/UploadView.vue') },
    { path: '/dashboard', name: 'dashboard', component: () => import('@/views/DashboardView.vue') },
    { path: '/artikel/:id', name: 'artikel-detail', component: () => import('@/views/ArtikelDetailView.vue') },
  ],
})

export default router
