
// api/water.js
import request from "./request.js";

export const getLatestWater = (pondId) => request.get(`/water/latest/${pondId}`)
export const getWaterHistory = (pondId, hours = 24) =>
    request.get(`/water/history/${pondId}`, { params: { hours } })
export const getDashboardData = () => request.get('/water/dashboard')