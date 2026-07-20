// router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/Login.vue'),
        meta: { title: '登录' }
    },
    {
        path: '/',
        component: () => import('@/views/Layout.vue'),
        redirect: '/dashboard',
        children: [
            { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '总览仪表盘', requiresAuth: true } },
            { path: 'pond', name: 'Pond', component: () => import('@/views/Pond.vue'), meta: { title: '塘口管理', requiresAuth: true } },
            { path: 'water', name: 'Water', component: () => import('@/views/Water.vue'), meta: { title: '水质监测', requiresAuth: true } },
            { path: 'device', name: 'Device', component: () => import('@/views/Device.vue'), meta: { title: '设备管理', requiresAuth: true } },
            { path: 'alert', name: 'Alert', component: () => import('@/views/Alert.vue'), meta: { title: '预警中心', requiresAuth: true } },
            { path: 'production', name: 'Production', component: () => import('@/views/Production.vue'), meta: { title: '生产管理', requiresAuth: true } },
            { path: 'trace', name: 'Trace', component: () => import('@/views/Trace.vue'), meta: { title: '产品追溯', requiresAuth: true } },
            { path: 'financial', name: 'Financial', component: () => import('@/views/Financial.vue'), meta: { title: '财务分析', requiresAuth: true } },
            { path: 'user', name: 'User', component: () => import('@/views/User.vue'), meta: { title: '用户管理', requiresAuth: true } }
        ]
    },
    { path: '/:pathMatch(.*)*', name: 'NotFound', redirect: '/dashboard' }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const userStore = useUserStore()
    if (to.path === '/login' && userStore.token) {
        return next('/dashboard')
    }
    if (to.path !== '/login' && !userStore.token) {
        next('/login')
    } else {
        next()
    }
})

export default router
