import Vue from 'vue'
import Vuex from 'vuex'
import Cookies from 'js-cookie'

Vue.use(Vuex)

const TOKEN_KEY = 'gl_token'

export default new Vuex.Store({
  state: {
    token: Cookies.get(TOKEN_KEY) || '',
    userInfo: JSON.parse(localStorage.getItem('gl_user') || '{}'),
    sidebarCollapse: false
  },
  getters: {
    token: state => state.token,
    userInfo: state => state.userInfo,
    role: state => state.userInfo.role || '',
    sidebarCollapse: state => state.sidebarCollapse
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      if (token) {
        Cookies.set(TOKEN_KEY, token, { expires: 1 })
      } else {
        Cookies.remove(TOKEN_KEY)
      }
    },
    SET_USER_INFO(state, info) {
      state.userInfo = info
      localStorage.setItem('gl_user', JSON.stringify(info))
    },
    TOGGLE_SIDEBAR(state) {
      state.sidebarCollapse = !state.sidebarCollapse
    }
  },
  actions: {
    login({ commit }, { token, user }) {
      commit('SET_TOKEN', token)
      commit('SET_USER_INFO', user)
    },
    logout({ commit }) {
      commit('SET_TOKEN', '')
      commit('SET_USER_INFO', {})
      localStorage.removeItem('gl_user')
    }
  }
})
