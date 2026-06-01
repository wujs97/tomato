package com.tomato.common.constant;

/**
 * @ClassName: SysConstant
 * @Author: wujs
 * @Time: 2021/12/11 11:19
 */
public class SysConstant {
    public static final Integer NO_DELETE = 0;
    public static final Integer ALREADY_DELETE = 1;

    public static final Integer STATUS_USE = 0;//启用
    public static final Integer STATUS_STOP = 1;//禁用

    //通用的状态  一般0为true 1 为false
    public static final Integer STATUS_ZERO = 0;
    public static final Integer STATUS_ONE = 1;
    public static final Integer STATUS_TWO = 2;
    public static final Integer STATUS_THREE = 3;
    public static final Integer STATUS_FOUR = 4;
    //0为false  1为真
    public static final Integer STATUS_FALSE = 0;
    public static final Integer STATUS_TRUE = 1;
    public static final Integer INTERFACE_TYPE_ALL = 1;//通用接口
    public static final Integer INTERFACE_TYPE_LOGIN = 2;//需要登录
    public static final Integer INTERFACE_TYPE_AUTH = 3;//权限验证

    public static final String DEFAULT_PASSWORD = "888888";//默认密码


    public static final Integer STATUS_YES = 0;//是
    public static final Integer STATUS_NO = 1;//否

    public static final Integer DEFAULT_ROLE_ID = 100011;//默认角色id


}
