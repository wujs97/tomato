/**
 *  商品品牌模块接口列表
 */
import http from '../../../http'

const skuStock = {

  getSkuStockById(pid,params) {
    return http.getWithLoading(`/tomato-admin/sku/`+id,params)
  },
  update(pid,params){
    return http.fetchWithLoading(`/tomato-admin/sku/update/`+id,params)

  }




}

export default skuStock
