import { createStore } from 'vuex'
import user from './modules/user'
import goods from './modules/goods'
import cart from './modules/cart'
import order from './modules/order'

export default createStore({
  modules: { user, goods, cart, order }
})
