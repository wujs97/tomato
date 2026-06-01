/**
 *  优选专区模块接口列表
 */
import http from '../../../http'

const subject = {

  listAll() {
    return http.getWithLoading(`/tomato-admin/subject/listAll`)
  },

}

export default subject
