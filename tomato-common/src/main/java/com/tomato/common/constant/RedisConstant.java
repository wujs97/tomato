package com.tomato.common.constant;

/***
 * @Description: redis  key  前缀
 * @Author: wujs
 * @Date: 2021-10-15 16:45
 */
public class RedisConstant {


	//白名单接口，网关直接放行
	public static final String WHITE_INTERFACE = "WHITE_INTERFACE";

	//接口-角色权限
	public static final String URL_ROLE_RELATION = "URL_ROLE:INTERFACE_";

	//角色拥有的菜单ROLE_MENU_LIST:ROLE_MENUS_+roleId
	public static final String ROLE_MENU_LIST = "ROLE_MENU_LIST:ROLE_MENUS_";


	//登录用户的角色USER_ROLE_LIST:USER_ROLES_+userId
	public static final String USER_ROLE_LIST = "USER_ROLE_LIST:USER_ROLES_";

	//登录用户的token
	public static final String USER_LOGIN_TOKEN = "USER_LOGIN_TOKEN:JTI_";
	public static final String USER_LOGIN_REFRESH_TOKEN = "USER_LOGIN_TOKEN:JTI_REFRESH_TOKEN_";
	public static final String USER_LOGIN_PHONE_CODE = "USER_LOGIN_PHONE_CODE:PHONE_";

	//登录用户的菜单集合AUTH:USER_ROLES_+userId
	public static final String USER_MENU_LIST = "AUTH:USER_MENU_";

	//获取钉钉开发者后台token
	public static final String DING_APPKEY_APPSECRET = "DING_APPKEY:APPSECRET_";
	public static final Long DING_TOKEN_EXPIRE = 7200L;

	//缓存过期时间
	public static final Long PHONE_CODE_EXPIRE = 300L;//手机验证码过期时间
	public static final Long EXPIRE_TIME_MONTH = 2592000L;
	public static final Long EXPIRE_TIME_WEEK = 604800L;
	//refresh_token过期时间 3小时无操作就需要重新登录
	public static final Long REFRESH_TOKEN_EXPIRE_TIME = 259200L;


}
