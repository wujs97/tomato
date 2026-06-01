/**
 *  商品分类接口列表
 */
import http from '../../../http'

const productCategory = {

  listInfo(parentId, params) {
    return http.fetchWithLoading(`/tomato-admin/productCategory/list/` + parentId, params)
  },
  updateNavStatus(params) {
    return http.fetchWithLoading(`/tomato-admin/productCategory/update-navStatus`, params)
  },
  updateShowStatus(params) {
    return http.fetchWithLoading(`/tomato-admin/productCategory/update-showStatus`, params)
  },
  delete(id) {
    return http.fetchWithLoading(`/tomato-admin/productCategory/delete/` + id)
  },
  selectOne(id) {
    return http.getWithLoading(`/tomato-admin/productCategory/` + id)
  },
  create(params) {
    return http.fetchWithLoading(`/tomato-admin/productCategory/create`, params)
  },
  update(id, params) {
    return http.fetchWithLoading(`/tomato-admin/productCategory/update/` + id, params)
  },
  listWithChildren() {
    return http.fetchWithLoading(`/tomato-admin/productCategory/list-withChildren`)
  },


}

export default productCategory
