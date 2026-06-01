/**
 * login 模块接口列表
 */
import http from '../http'

const login = {

  login(params) {
    return http.fetchWithLoading(`/tomato-auth/oauth/token`, params)
  },
  loginOut(params) {
    return http.fetchWithLoading(`/tomato-auth/oauth/out`, params)
  },


}

export function menuInfo() {
  return http.fetchWithLoading(`/tomato-admin/menu/menu-info`)
}

export async function refreshToken(params) {
 return  await http.fetchWithLoading(`/tomato-auth/oauth/token`, params)
}

export function loginOut(params) {
  return http.fetchWithLoading(`/tomato-auth/oauth/token`, params)
}

export default login
