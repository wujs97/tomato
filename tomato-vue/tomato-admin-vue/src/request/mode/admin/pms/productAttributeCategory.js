/**
 *  商品属性分类模块接口列表
 */
import http from '../../../http'

const productCategory = {

  listInfo(params) {
    return http.fetchWithLoading(`/tomato-admin/productAttribute-category/list-info`, params)
  },
  add(params) {
    return http.fetchWithLoading(`/tomato-admin/productAttribute-category/create`, params)
  },
  update(id, params) {
    return http.fetchWithLoading(`/tomato-admin/productAttribute-category/update/` + id, params)
  },
  delete(id, params) {
    return http.fetchWithLoading(`/tomato-admin/productAttribute-category/delete/` + id, params)
  },
  listWithAttr() {
    return http.getWithLoading(`/tomato-admin/productAttribute-category/list-withAttr`)
  },
}

export default productCategory
