
// api/auth.js
import request from './request'

export const loginApi = (data) => {
    return request.post('/auth/login', data)
}
