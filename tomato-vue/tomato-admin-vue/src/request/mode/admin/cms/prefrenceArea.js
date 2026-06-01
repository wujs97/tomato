/**
 *  优选专区模块接口列表
 */
import http from '../../../http'

const prefrenceArea = {

  listAll() {
    return http.getWithLoading(`/tomato-admin/prefrenceArea/listAll`)
  },

}

export default prefrenceArea
