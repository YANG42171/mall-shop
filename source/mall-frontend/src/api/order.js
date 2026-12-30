import request from '@/utils/request'

export const createOrder = (data) => request.post('/order/create', data)
export const getOrderList = () => request.get('/order/list')
export const getOrderDetail = (id) => request.get(`/order/${id}`)
