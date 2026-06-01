/**
 *  商品属性模块接口列表
 */
import http from '../../../http'

const productCategory = {

  listInfo(params) {
    return http.fetchWithLoading(`/tomato-admin/productAttribute/list`, params)
  },
  add(params) {
    return http.fetchWithLoading(`/tomato-admin/productAttribute/create`, params)
  },
  update(id, params) {
    return http.fetchWithLoading(`/tomato-admin/productAttribute/update/` + id, params)
  },
  delete(id, params) {
    return http.fetchWithLoading(`/tomato-admin/productAttribute/delete/` + id, params)
  },
  deleteBatch(params) {
    return http.fetchWithLoading(`/tomato-admin/productAttribute/deletes`, params)
  },
  selectOne(id) {
    return http.fetchWithLoading(`/tomato-admin/productAttribute/` + id)
  },
  attrInfo(id) {
    return http.fetchWithLoading(`/tomato-admin/productAttribute/attr-info/` + id)
  }
}

export default productCategory
