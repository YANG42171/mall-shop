import { getOrderList, getOrderDetail } from '@/api/order'

export default {
  namespaced: true,
  state: {
    orderList: [],
    orderDetail: null
  },
  mutations: {
    SET_LIST(state, list) {
      state.orderList = list
    },
    SET_DETAIL(state, order) {
      state.orderDetail = order
    }
  },
  actions: {
    async fetchList({ commit }) {
      const res = await getOrderList()
      commit('SET_LIST', res.data)
      return res.data
    },
    async fetchDetail({ commit }, id) {
      const res = await getOrderDetail(id)
      commit('SET_DETAIL', res.data)
      return res.data
    }
  }
}
