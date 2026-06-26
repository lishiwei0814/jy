
// api/pond.js
import request from './request'

export const getPondList = () => request.get('/pond/list')
export const getPondDetail = (id) => request.get(`/pond/${id}`)
export const addPond = (data) => request.post('/pond/add', data)
export const updatePond = (data) => request.put('/pond/update', data)
export const deletePond = (id) => request.delete(`/pond/${id}`)
