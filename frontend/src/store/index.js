import Vue from 'vue'
import Vuex from 'vuex'
import { mergeLocalHistoryToServer, clearLocalHistory } from '@/utils/browseHistory'

Vue.use(Vuex)

// 从localStorage获取token
const getToken = () => {
  return localStorage.getItem('food_token') || ''
}

// 从localStorage获取用户信息
const getUser = () => {
  const userStr = localStorage.getItem('food_user')
  return userStr ? JSON.parse(userStr) : null
}

export default new Vuex.Store({
  state: {
    token: getToken(),
    user: getUser(),
    categories: [],
    loading: false
  },
  
  getters: {
    isLoggedIn: state => !!state.token,
    isAdmin: state => state.user?.role === 'ADMIN',
    username: state => state.user?.username || '',
    nickname: state => state.user?.nickname || state.user?.username || ''
  },
  
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      if (token) {
        localStorage.setItem('food_token', token)
      } else {
        localStorage.removeItem('food_token')
      }
    },
    
    SET_USER(state, user) {
      state.user = user
      if (user) {
        localStorage.setItem('food_user', JSON.stringify(user))
      } else {
        localStorage.removeItem('food_user')
      }
    },
    
    SET_CATEGORIES(state, categories) {
      state.categories = categories
    },
    
    SET_LOADING(state, loading) {
      state.loading = loading
    }
  },
  
  actions: {
    // 登录
    login({ commit }, { token, user }) {
      commit('SET_TOKEN', token)
      commit('SET_USER', user)
      mergeLocalHistoryToServer()
    },
    
    // 登出
    logout({ commit }) {
      commit('SET_TOKEN', '')
      commit('SET_USER', null)
      clearLocalHistory()
    },
    
    // 更新用户信息
    updateUser({ commit }, user) {
      commit('SET_USER', user)
    },
    
    // 设置分类列表
    setCategories({ commit }, categories) {
      commit('SET_CATEGORIES', categories)
    },
    
    // 设置加载状态
    setLoading({ commit }, loading) {
      commit('SET_LOADING', loading)
    }
  }
})
