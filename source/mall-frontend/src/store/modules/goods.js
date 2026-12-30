import axios from 'axios'

export default {
  namespaced: true,

  state: () => ({
    // 首页商品
    homeList: [],

    // 商品列表页
    list: [],
    categories: [],
    total: 0
  }),

  mutations: {
    SET_HOME_LIST(state, list) {
      state.homeList = list || []
    },

    SET_LIST(state, list) {
      state.list = list || []
    },

    SET_CATEGORIES(state, categories) {
      state.categories = categories || []
    },

    SET_TOTAL(state, total) {
      state.total = total || 0
    }
  },

  actions: {
    // 首页加载前 8 个
    async fetchHome({ commit }) {
      try {
        const res = await axios.get('/api/goods/list', {
          params: {
            pageNum: 1,
            pageSize: 8
          }
        })

        // 兼容：
        // 1) { records, total }
        // 2) { list, total }
        // 3) { data: { records, total } }
        // 4) { data: { list, total } }
        const pageData = res.data?.data || res.data || {}

        const list = pageData.records || pageData.list || []

        commit('SET_HOME_LIST', list)
        return pageData
      } catch (e) {
        console.error('首页商品接口失败：', e)
        commit('SET_HOME_LIST', [])
        // 这里不再 throw，避免 mounted 继续报红
        return {}
      }
    },

    // 商品列表页
    async fetchGoods({ commit }, params) {
      try {
        const res = await axios.get('/api/goods/list', {
          params
        })

        const pageData = res.data?.data || res.data || {}

        const list = pageData.records || pageData.list || []

        commit('SET_LIST', list)
        commit('SET_TOTAL', pageData.total || 0)

        return pageData
      } catch (e) {
        console.error('商品列表接口失败：', e)
        commit('SET_LIST', [])
        commit('SET_TOTAL', 0)
        return {}
      }
    },

    // 分类
    async fetchCategories({ commit }) {
      try {
        const res = await axios.get('/api/goods/category')

        // 如果后端是 Result：{ code, data: [...] }
        // 如果直接返回数组：[...]
        const data = res.data?.data || res.data || []

        commit('SET_CATEGORIES', data)
        return data
      } catch (e) {
        console.error('分类接口失败：', e)
        commit('SET_CATEGORIES', [])
        return []
      }
    }
  }
}