// router/mobile.js
import { createRouter, createWebHistory } from 'vue-router'

const mobileRoutes = [
    { path: '/', redirect: '/mobile/dashboard' },
    {
        path: '/mobile',
        component: () => import('@/views/mobile/LayoutMobile.vue'),
        children: [
            { path: 'dashboard', component: () => import('@/views/mobile/DashboardMobile.vue') }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes: mobileRoutes
})

export default router
