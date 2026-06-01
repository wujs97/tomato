import Vue from 'vue'

import 'normalize.css/normalize.css'// A modern alternative to CSS resets
import api from './request/api'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import locale from 'element-ui/lib/locale/lang/zh-CN' // lang i18n
import VCharts from 'v-charts'

import '@/styles/index.scss' // global css

import axios from "axios";
import App from './App'
import router from './router'
import store from './store'

import '@/icons' // icon
import '@/permission' // permission control
import VSearch from '@/components/VSearch/index.vue'
import util from '@/common/util'
Vue.use(ElementUI, { locale })
Vue.use(VCharts)
Vue.component('VSearch', VSearch)
Vue.prototype.$api = api
Vue.config.productionTip = false
Vue.prototype.$utils = util
import formCreate from '@form-create/element-ui'

Vue.use(formCreate)

new Vue({
  el: '#app',
  router,
  store,
  template: '<App/>',
  components: { App }
})
