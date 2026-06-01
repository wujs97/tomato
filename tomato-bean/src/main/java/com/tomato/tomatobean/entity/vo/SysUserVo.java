package com.tomato.tomatobean.entity.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 用户表
 * </p>
 *
 * @author wujs
 * @since 2021-10-12
 */
@Data
public class SysUserVo  {

    private BigDecimal id;

    private String name;

    private String passwd;

    private String realName;

    private String phone;

    private String email;

    private String address;

    private Integer status;

    private String remark;

    private String type;

    private Integer initPasswd;//0、初始化密码 1、不初始化



}
