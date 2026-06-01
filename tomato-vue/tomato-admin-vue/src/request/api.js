/**
 * api接口的统一出口
 */
import login from './mode/login'
import admin_user from './mode/admin/sys/user'
import admin_resource from './mode/admin/sys/resource'
import admin_menu from './mode/admin/sys/menu'
import admin_role from './mode/admin/sys/role'
import pms_product from './mode/admin/pms/product'
import pms_brand from './mode/admin/pms/brand'
import pms_skuStock from './mode/admin/pms/skuStock'
import pms_productCategory from './mode/admin/pms/productCategory'
import file_aliyun_oss from './mode/file/aliyunoss'
import aliyun_meassge from './mode/file/aliyunMessage'
import pms_productAttribute from './mode/admin/pms/productAttribute'
import pms_productAttribute_category from './mode/admin/pms/productAttributeCategory'
import cms_prefrenceArea from './mode/admin/cms/prefrenceArea'
import cms_subject from './mode/admin/cms/subject'
import ums_memberLevel from './mode/admin/ums/memberLevel'

export default {
  login,
  admin_user,//用户管理
  admin_resource,//接口资源管理
  admin_menu,//菜单管理
  admin_role,//角色管理
  pms_product,//产品管理
  pms_brand,//品牌管理
  pms_productCategory,//产品分类管理
  file_aliyun_oss,//文件服务
  aliyun_meassge,//短信服务
  pms_productAttribute,//商品属性
  pms_productAttribute_category,//商品属性分类
  cms_prefrenceArea,//优选专区
  cms_subject,//专题
  ums_memberLevel,//会员等级
  pms_skuStock,//产品规格
}

