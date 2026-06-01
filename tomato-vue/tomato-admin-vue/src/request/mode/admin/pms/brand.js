/**
 *  商品品牌模块接口列表
 */
import http from '../../../http'

const brand = {

  listInfo(params) {
    return http.fetchWithLoading(`/tomato-admin/brand/list`, params)
  },
  update(id, params) {
    return http.fetchWithLoading(`/tomato-admin/brand/update/` + id, params)
  },
  create(params) {
    return http.fetchWithLoading(`/tomato-admin/brand/create`, params)
  },
  getBrand(id) {
    return http.getWithLoading(`/tomato-admin/brand/` + id)
  }, 
  delete(id) {
    return http.getWithLoading(`/tomato-admin/brand/delete/` + id)
  },
  showStatus(params) {
    return http.fetchWithLoading(`/tomato-admin/brand/update-showStatus`, params)
  },
  factoryStatus(params) {
    return http.fetchWithLoading(`/tomato-admin/brand/update-factoryStatus`, params)
  },


}

export default brand
