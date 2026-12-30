import {
  getCartList,
  addCart,
  updateCartNum,
  updateCartChecked,
  checkAllCart,
  deleteCart
} from '@/api/cart'

export default {
  namespaced: true,
  state: {
    cartList: []
  },
  mutations: {
    SET_CART(state, list) {
      state.cartList = list || []
    }
  },
  actions: {
    async fetchCart({ commit }) {
      const res = await getCartList()
      commit('SET_CART', res.data)
      return res.data
    },
    async add({ dispatch }, payload) {
      await addCart(payload)
      await dispatch('fetchCart')
    },
    async changeNum({ dispatch }, { id, num }) {
      await updateCartNum(id, num)
      await dispatch('fetchCart')
    },
    async toggleChecked({ dispatch }, { id, checked }) {
      await updateCartChecked(id, checked)
      await dispatch('fetchCart')
    },
    async checkAll({ dispatch }, checked) {
      await checkAllCart(checked)
      await dispatch('fetchCart')
    },
    async remove({ dispatch }, id) {
      await deleteCart(id)
      await dispatch('fetchCart')
    }
  },
  getters: {
    // 购物车总件数（导航栏角标）
    cartCount: (state) => state.cartList.reduce((sum, item) => sum + item.num, 0),
    // 单选/多选合计：只统计勾选商品
    checkedList: (state) => state.cartList.filter((i) => i.checked === 1),
    totalPrice: (state, getters) =>
      getters.checkedList.reduce((sum, item) => sum + Number(item.price) * item.num, 0),
    checkedCount: (state, getters) =>
      getters.checkedList.reduce((sum, item) => sum + item.num, 0),
    isAllChecked: (state) => state.cartList.length > 0 && state.cartList.every((i) => i.checked === 1)
  }
  
}
