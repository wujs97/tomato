/**
 * 文件服务-阿里云Oss
 */
import http from '../../http'

const aliyunoss = {


  policy() {
    return http.getWithLoading(`/tomato-file/aliyun-oss/policy`)
  }


}

export default aliyunoss
