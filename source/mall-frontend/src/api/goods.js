import request from '@/utils/request'

export const getGoodsList = (params) => request.get('/goods/list', { params })
export const getGoodsDetail = (id) => request.get(`/goods/${id}`)
export const getCategoryList = () => request.get('/goods/category')
