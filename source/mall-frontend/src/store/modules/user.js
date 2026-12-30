import { login as loginApi, getUserInfo } from '@/api/user'

export default {
  namespaced: true,
  state: {
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null')
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      localStorage.setItem('token', token)
    },
    SET_USER(state, userInfo) {
      state.userInfo = userInfo
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    },
    CLEAR(state) {
      state.token = ''
      state.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  },
  actions: {
    async login({ commit }, payload) {
      const res = await loginApi(payload)
      commit('SET_TOKEN', res.data.token)
      commit('SET_USER', res.data.userInfo)
      return res.data
    },
    async fetchInfo({ commit }) {
      const res = await getUserInfo()
      commit('SET_USER', res.data)
      return res.data
    },
    logout({ commit }) {
      commit('CLEAR')
    }
  },
  getters: {
    isLogin: (state) => !!state.token,
    isAdmin: (state) => state.userInfo?.role === 'admin',
    nickname: (state) => state.userInfo?.nickname || state.userInfo?.username || '游客'
  }
}
