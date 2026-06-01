/**
 *  接口资源管理模块接口列表
 */
import http from '../../../http'

const resource = {

  listInfo(params) {
    return http.fetchWithLoading(`/tomato-admin/interface/list-info`, params)
  },
  interfaceSaveOrUpdate(params) {
    return http.fetchWithLoading(`/tomato-admin/interface/save`, params)
  },
  deleteInterface(params) {
    return http.fetchWithLoading(`/tomato-admin/interface/deleted`, params)
  },
  categoryListInfo(params) {
    return http.fetchWithLoading(`/tomato-admin/interface-category/list-info`, params)
  },
  categoryList(params) {
    return http.fetchWithLoading(`/tomato-admin/interface-category/category-list`, params)
  },  
  roleResource(params) {
    return http.fetchWithLoading(`/tomato-admin/interface-category/role-resource`, params)
  },
  categoryOne(params) {
    return http.fetchWithLoading(`/tomato-admin/interface-category/one`, params)
  },
  deleteCategory(params) {
    return http.fetchWithLoading(`/tomato-admin/interface-category/delete`, params)
  },

  saveOrUpdate(params) {
    return http.fetchWithLoading(`/tomato-admin/interface-category/save`, params)
  },
  


}

export default resource
