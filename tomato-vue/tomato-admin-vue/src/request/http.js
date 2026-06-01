import axios from "axios";
import Element from "element-ui"
import {Message, Loading} from 'element-ui'
import router from '../router/index'
import qs from 'qs'
import {refreshToken} from './mode/login'


axios.defaults.baseURL = process.env.BASE_API

// 请求拦截器
axios.interceptors.request.use(config => {
    // 每次发送请求之前判断vuex中是否存在token
    // 如果存在，则统一在http请求的header都加上token，这样后台根据token判断你的登录情况
    const authorization = localStorage.getItem("token")
    config.headers.Authorization = authorization
    return config
  },
  error => {
    return Promise.error(error)
  })

let first = new Date().getTime();//第一次请求发起的时间
// 响应拦截器
axios.interceptors.response.use(
  response => {
    let res = response.data

    //判断登录时间是否过期,默认为三个小时,提前三十分钟重新获取token,每次执行可续期三个小时,refresh_token也会刷新
    let loginTime = localStorage.getItem("loginTime")
    let currentTime = new Date().getTime();

    if (res.code !== 401 && loginTime != null && (currentTime - loginTime) >= 2.5 * 60 * 60 * 1000 && (currentTime - first) > 10 * 60 * 1000) {//10分钟内只能发情一次请求
    //if (res.code !== 401 && loginTime != null && (currentTime - loginTime) >= 30 * 1000 && (currentTime - first) > 10 * 60 * 1000) {//10分钟内只能发情一次请求
      first = currentTime;
      //距离登录时间超过150分钟,重新获取token
      let loginForm = {
        grant_type: 'refresh_token',
        client_id: 'client-app',
        client_secret: '123456',
        jti: localStorage.getItem("jti")
      }
      refreshToken(qs.stringify(loginForm))
    }

    let url = response.config.url;

    if (res.code === 200 && url.endsWith("/oauth/token")) {

      const jwt = "Bearer " + res.data.token
      localStorage.setItem("token", jwt)
      localStorage.setItem("jti", res.data.jti)
      localStorage.setItem("loginTime", new Date().getTime())
      return res

    } else if (res.code === 200) {

      return res

    } else if (res.code === 401) {

      localStorage.setItem("token", '')
      router.push("/login")
      window.localStorage.clear()
      Element.Message.error("暂未登录或登录过期，请重新登录！", {duration: 3000})

    } else if (res.code === 403) {

      Element.Message.error(res.message)
      return Promise.reject(response.data.msg)

    } else if (res.code === 500 && res.message === "登录已过期，请重新登录") {

      localStorage.setItem("token", '')
      router.push("/login")
      localStorage.setItem("loginTime", null)
      Element.Message.error("暂未登录或登录过期，请重新登录！", {duration: 3000})

    } else {

      Element.Message.error(!res.message ? '系统异常' : res)
      return Promise.reject(res.data.msg)

    }

  },
  error => {

    console.log("error:" + error)

    if (error.response.data) {
      error.massage = error.response.data.msg
    }

    if (error.response.status === 401) {
      Element.Message.error("暂未登录或登录过期，请重新登录！", {duration: 3000})
      router.push("/login")
    }

    if (error.response.status === 503) {
      Element.Message.error("服务不存在！", {duration: 3000})
    }

    if (error.response.status === 500 && error.response.messages === "登录已过期，请重新登录") {

      Element.Message.error("暂未登录或登录过期，请重新登录！", {duration: 3000})
      localStorage.setItem("token", '')
      router.push("/login")

    }

    return Promise.reject(error)
  }
)

export default {
  baseUrl: axios.defaults.baseURL,
  fetch(url, params, throws_exception) {
    return new Promise((resolve, reject) => {
      axios.post(url, params).then(res => {
        if (res !== `failed`) {
          resolve(res.data)
        }
      }).catch(err => {
        console.info(`post 请求失败catch ：`)
        console.info(err)
        if (throws_exception) {
          reject(err)
        }
      })
    })
  },

  // 默认有带加载的post请求
  fetchWithLoading(url, params, throws_exception, config) {

    const loading = Loading.service({
      text: '加载中...'
    })
    return new Promise((resolve, reject) => {
      axios.post(url, params, config).then(res => {
        if (res !== `failed`) {
          resolve(res.data)
        }
        loading.close()
      }).catch(err => {
        loading.close()
        console.info(`post 请求失败catch ：`)
        console.info(err)
        if (throws_exception) {
          reject(err)
        }
      })
    })
  },
  getWithLoading(url, throws_exception, config) {
    const loading = Loading.service({
      text: '加载中...'
    })
    return new Promise((resolve, reject) => {
      axios.get(url, config).then(res => {
        if (res !== `failed`) {
          resolve(res.data)
        }
        loading.close()
      }).catch(err => {
        loading.close()
        console.info(`get 请求失败catch ：`)
        console.info(err)
        if (throws_exception) {
          reject(err)
        }
      })
    })
  }
}

