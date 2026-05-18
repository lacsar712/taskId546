import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import './styles/global.scss'
import api from './api'

Vue.config.productionTip = false

Vue.use(ElementUI, {
  size: 'medium'
})

// 挂载API到Vue原型
Vue.prototype.$api = api

// 全局错误处理
Vue.config.errorHandler = (err, vm, info) => {
  console.error('Vue Error:', err, info)
  Vue.prototype.$message.error('系统错误，请稍后重试')
}

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')
