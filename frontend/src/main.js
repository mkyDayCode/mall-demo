// The Vue build version to load with the `import` command
// (runtime-only or standalone) has been set in webpack.base.conf with an alias.
import Vue from 'vue'
import App from './App'
import router from './router'
import ElementUI from 'element-ui';
import 'element-ui/lib/theme-chalk/index.css';
Vue.use(ElementUI)

// axios 全局配置
// 引入axios
import axios from 'axios'
// 设置代理的域名
axios.defaults.baseURL = 'http://localhost:8088/';
// 设置post请求体
axios.defaults.headers.post['Content-Type'] = 'application/json'
// 设置put
axios.defaults.headers.put['Content-Type'] = 'application/json'
// 设置全局 axios 写法
Vue.prototype.$axios = axios
// 设置图片的访问路径的前缀
Vue.prototype.$imageUrl = 'http://localhost:8088/images/'

// 请求拦截器：已登录时自动携带 token
axios.interceptors.request.use(config => {
  const token = sessionStorage.getItem('loginBackUserToken')
  if (token) {
    config.headers['authorization'] = token
  }
  return config
})

// 响应拦截器：未登录或登录过期时回到登录页
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      sessionStorage.clear()
      if (window.location.pathname !== '/back/login') {
        window.location.href = '/back/login'
      }
    }
    return Promise.reject(error)
  }
)

Vue.config.productionTip = false

/* eslint-disable no-new */
new Vue({
  el: '#app',
  router,
  components: { App },
  template: '<App/>'
})
