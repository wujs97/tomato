import request from '@/utils/request'
export function policy() {
  return request({
    url:'/tomato-file/aliyun-oss/policy',
    method:'get',
  })
}
