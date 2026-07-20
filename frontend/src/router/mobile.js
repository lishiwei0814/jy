// router/mobile.js
import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const mobileRoutes = [
    { path: '/login', name: 'Login', component: () => import('@/views/Login.vue'), meta: { title: '登录' } },
    { path: '/', redirect: '/mobile/dashboard' },
    {
        path: '/mobile',
        component: () => import('@/views/mobile/LayoutMobile.vue'),
        redirect: '/mobile/dashboard',
        children: [
            { path: 'dashboard', name: 'MobileDashboard', component: () => import('@/views/mobile/DashboardMobile.vue'), meta: { title: '智慧渔场', requiresAuth: true } },
            // 移动端暂无独立组件，先用 PC 版占位
            { path: 'pond', name: 'MobilePond', component: () => import('@/views/Pond.vue'), meta: { title: '塘口管理', requiresAuth: true } },
            { path: 'water', name: 'MobileWater', component: () => import('@/views/Water.vue'), meta: { title: '水质监测', requiresAuth: true } },
            { path: 'alert', name: 'MobileAlert', component: () => import('@/views/Alert.vue'), meta: { title: '预警中心', requiresAuth: true } },
            { path: 'device', name: 'MobileDevice', component: () => import('@/views/Device.vue'), meta: { title: '设备控制', requiresAuth: true } },
            { path: 'profile', name: 'MobileProfile', component: () => import('@/views/User.vue'), meta: { title: '个人中心', requiresAuth: true } }
        ]
    },
    { path: '/:pathMatch(.*)*', name: 'MobileNotFound', redirect: '/mobile/dashboard' }
]

const router = createRouter({
    history: createWebHistory(),
    routes: mobileRoutes
})

router.beforeEach((to, from, next) => {
    const userStore = useUserStore()
    if (to.path === '/login' && userStore.token) {
        return next('/mobile/dashboard')
    }
    if (to.path !== '/login' && !userStore.token) {
        next('/login')
    } else {
        next()
    }
})

export default router
