// store/user.js
import { defineStore } from 'pinia'
import { loginApi } from '@/api/auth'

export const useUserStore = defineStore('user', {
    state: () => ({
        token: localStorage.getItem('token') || '',
        user: JSON.parse(localStorage.getItem('user') || 'null')
    }),
    actions: {
        async login(loginForm) {
            const res = await loginApi(loginForm)
            if (res.code === 200) {
                this.token = res.data.token
                this.user = res.data.user
                localStorage.setItem('token', this.token)
                localStorage.setItem('user', JSON.stringify(this.user))
                return true
            }
            return false
        },
        logout() {
            this.token = ''
            this.user = null
            localStorage.removeItem('token')
            localStorage.removeItem('user')
        }
    }
})