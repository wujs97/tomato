/**
 *  商品模块接口列表
 */
import http from '../../../http'

const product = {

  listInfo(params) {
    return http.fetchWithLoading(`/tomato-admin/product/list`, params)
  },
  create(params) {
    return http.fetchWithLoading(`/tomato-admin/product/create`, params)
  },
  update(id, params) {
    return http.fetchWithLoading(`/tomato-admin/product/update/` + id, params)
  },
  updateInfo(id) {
    return http.getWithLoading(`/tomato-admin/product/updateInfo/` + id)
  },
  updateDeleteStatus(params) {
    return http.fetchWithLoading(`/tomato-admin/product/update-deleteStatus`, params)
  },
  updateNewStatus(params) {
    return http.fetchWithLoading(`/tomato-admin/product/update-newStatus`, params)
  },
  updateRecommendStatus(params) {
    return http.fetchWithLoading(`/tomato-admin/product/update-recommendStatus`, params)
  },
  updatePublishStatus(params) {
    return http.fetchWithLoading(`/tomato-admin/product/update-publishStatus`, params)
  },
}


/*export function fetchSimpleList(params) {
  return request({
    url:'/product/simpleList',
    method:'get',
    params:params
  })
}

export function updateDeleteStatus(params) {
  return request({
    url:'/product/update/deleteStatus',
    method:'post',
    params:params
  })
}

export function updateNewStatus(params) {
  return request({
    url:'/product/update/newStatus',
    method:'post',
    params:params
  })
}

export function updateRecommendStatus(params) {
  return request({
    url:'/product/update/recommendStatus',
    method:'post',
    params:params
  })
}

export function updatePublishStatus(params) {
  return request({
    url:'/product/update/publishStatus',
    method:'post',
    params:params
  })
}

export function createProduct(data) {
  return request({
    url:'/product/create',
    method:'post',
    data:data
  })
}

export function updateProduct(id,data) {
  return request({
    url:'/product/update/'+id,
    method:'post',
    data:data
  })
}

export function getProduct(id) {
  return request({
    url:'/product/updateInfo/'+id,
    method:'get',
  })*/
export default product
