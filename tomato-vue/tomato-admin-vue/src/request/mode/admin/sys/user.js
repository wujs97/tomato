/**
 *  用户管理模块接口列表
 */
import http from '../../../http'

const user = {

  listInfo(params) {
    return http.fetchWithLoading(`/tomato-admin/user/user-list`, params)
  },
  getRoleByUserId(params) {
    return http.fetchWithLoading(`/tomato-admin/user/user-role`,params)
  },
  saveUserRole(params) {
    return http.fetchWithLoading(`/tomato-admin/user/save-user-role`,params)
  },
  deleteUser(params) {
    return http.fetchWithLoading(`/tomato-admin/user/delete`,params)
  },
  save(params) {
    return http.fetchWithLoading(`/tomato-admin/user/save`,params)
  },
}

export default user
