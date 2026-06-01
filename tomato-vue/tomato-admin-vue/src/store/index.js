import Vue from 'vue'
import Vuex from 'vuex'
import app from './modules/app'
import user from './modules/user'
import permission from './modules/permission'
import getters from './getters'

Vue.use(Vuex)

const store = new Vuex.Store({
  mutations: {

    SET_TOKEN: (state, token) => {
      state.token = token
      localStorage.setItem("token", token)
    },
    REFRESH_TOKEN: (state, token) => {
      state.token = token
      localStorage.setItem("refresh_token", token)
    },


  },
  modules: {
    app,
    user,
    permission
  },
  getters
})

export default store
