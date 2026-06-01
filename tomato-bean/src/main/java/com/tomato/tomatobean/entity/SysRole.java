package com.tomato.tomatobean.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 *
 * </p>
 *
 * @author wujs
 * @since 2021-12-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_role")
public class SysRole implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.INPUT)
    private BigDecimal id;

    @TableField("role")
    private String role;

    @TableField("role_name")
    private String roleName;

    @TableField("code")
    private String code;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    @TableField("create_time")
    private Date createTime;

    @TableField("last_modify_time")
    private Date lastModifyTime;

    /**
     * 是否启用 0 启用 1 禁用
     */
    @TableField("status")
    private Integer status;

    @TableField("create_user_id")
    private BigDecimal createUserId;

    /**
     * 创建人姓名
     */
    @TableField("create_user_name")
    private String createUserName;

    /**
     * 最后一次修改人id
     */
    @TableField("last_modify_user_id")
    private BigDecimal lastModifyUserId;

    /**
     * 最后一次修改人姓名
     */
    @TableField("last_modify_user_name")
    private String lastModifyUserName;

    /**
     * 是否删除（0，否，1、是）
     */
    @TableField("is_deleted")
    @TableLogic
    private Integer isDeleted;

    @TableField(exist = false)
    private Integer userCount;

    @TableField(exist = false)
    private Boolean auditAble;

}
