/**
 *  用户管理模块菜单管理
 */
import http from '../../../http'

const menu = {


  listInfo(params) {
    return http.fetchWithLoading(`/tomato-admin/menu/list-info`, params)
  },
  treeList(params) {
    return http.fetchWithLoading(`/tomato-admin/menu/list`, params)
  },
  getRoleMenu(params){
    return http.fetchWithLoading(`/tomato-admin/menu/role-menu`, params)
  },
  save(params) {
    return http.fetchWithLoading(`/tomato-admin/menu/save`, params)
  },
 
  selectOne(params) {
    return http.fetchWithLoading(`/tomato-admin/menu/one`, params)
  },


}

export default menu
