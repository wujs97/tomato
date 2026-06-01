package com.tomato.tomatobean.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;

import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 用户表
 * </p>
 *
 * @author wujs
 * @since 2021-10-12
 */
@TableName("sys_user")
@Data
public class SysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.INPUT)
    private BigDecimal id;

    @TableField("name")
    private String name;

    @TableField("passwd")
    private String passwd;


    @TableField("role_name")
    private String roleName;

    @TableField("email")
    private String email;

    @TableField("real_name")
    private String realName;

    @TableField("phone")
    private String phone;

    /**
     * 地址
     */
    @TableField("address")
    private String address;


    @TableField("status")
    private Integer status;

    /**
     * 创建人
     */
    @TableField("create_user_id")
    private BigDecimal createUserId;
    /**
     * 创建人
     */
    @TableField("create_user_name")
    private String createUsername;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    @TableField("modify_user_id")
    private BigDecimal modifyUserId;

    @TableField("modify_user_name")
    private String modifyUserName;

    /**
     * 修改时间
     */
    @TableField("modify_time")
    private Date modifyTime;

    @TableField("remark")
    private String remark;


    /**
     * 是否删除（0，否，1、是）
     */
    @TableField("is_deleted")
    @TableLogic
    private Integer isDeleted;


}
