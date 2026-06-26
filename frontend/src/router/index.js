// router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
    { path: '/login', component: () => import('@/views/Login.vue') },
    {
        path: '/',
        component: () => import('@/views/Layout.vue'),
        redirect: '/dashboard',
        children: [
            { path: 'dashboard', component: () => import('@/views/Dashboard.vue') },
            { path: 'pond', component: () => import('@/views/Pond.vue') },
            { path: 'water', component: () => import('@/views/Water.vue') },
            { path: 'alert', component: () => import('@/views/Alert.vue') }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const userStore = useUserStore()
    if (to.path !== '/login' && !userStore.token) {
        next('/login')
    } else {
        next()
    }
})

export default router