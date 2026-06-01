/**
 *  用户管理模块菜单管理
 */
import http from '../../../http'

const role = {


  listInfo(params) {
    return http.fetchWithLoading(`/tomato-admin/role/list-info`, params)
  },
  listAll(){
    return http.fetchWithLoading(`/tomato-admin/role/all-list`)
  },

  save(params) {
    return http.fetchWithLoading(`/tomato-admin/role/save`, params)
  },
  delete(params) {
    return http.fetchWithLoading(`/tomato-admin/role/delete`, params)

  },
  saveRoleResource(params) {
    return http.fetchWithLoading(`/tomato-admin/role/save-role-resource`, params)
  },
  saveRoleMenu(params) {
    return http.fetchWithLoading(`/tomato-admin/role/save-role-menu`, params)
  },
}

export default role
