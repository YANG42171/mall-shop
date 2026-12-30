import request from '@/utils/request'

export const adminGoodsList = (params) => request.get('/admin/goods/list', { params })
export const adminGoodsSave = (data) => request.post('/admin/goods/save', data)
export const adminGoodsStatus = (id, status) =>
  request.put('/admin/goods/status', null, { params: { id, status } })
export const adminGoodsDelete = (id) => request.delete(`/admin/goods/${id}`)
export const adminOrderList = (params) => request.get('/admin/order/list', { params })
export const adminOrderStatus = (id, status) =>
  request.put('/admin/order/status', null, { params: { id, status } })
export const adminUserList = () => request.get('/admin/user/list')
