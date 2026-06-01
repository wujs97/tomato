/**
 * 文件服务-阿里云Oss
 */
import http from '../../http'

const aliyunMessage = {
  send(phone) {
    return http.fetch(`/tomato-file/aliyun-message/send`,phone)
  }


}

export default aliyunMessage
