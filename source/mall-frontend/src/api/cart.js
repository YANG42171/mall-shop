import request from '@/utils/request'

export const getCartList = () => request.get('/cart/list')
export const addCart = (data) => request.post('/cart/add', data)
export const updateCartNum = (id, num) =>
  request.put('/cart/update/num', null, { params: { id, num } })
export const updateCartChecked = (id, checked) =>
  request.put('/cart/update/check', null, { params: { id, checked } })
export const checkAllCart = (checked) =>
  request.put('/cart/checkAll', null, { params: { checked } })
export const deleteCart = (id) => request.delete(`/cart/${id}`)
