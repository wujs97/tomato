/**
 *  优选专区模块接口列表
 */
import http from '../../../http'

const memberLevel = {

  list(status) {
    return http.getWithLoading(`/tomato-admin/memberLevel/list/`+status)
  },

}

export default memberLevel
