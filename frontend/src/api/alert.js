import request from './request'

export const getAlertRecords = (params) => request.get('/alert/records', { params })
export const getPendingCount = () => request.get('/alert/pending/count')
export const handleAlert = (id, data) => request.put(`/alert/${id}/handle`, data)
export const resolveAlert = (id) => request.put(`/alert/${id}/resolve`)
