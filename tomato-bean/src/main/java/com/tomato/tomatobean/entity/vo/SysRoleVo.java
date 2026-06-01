package com.tomato.tomatobean.entity.vo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author wujs
 * @since 2021-12-12
 */
@Data
public class SysRoleVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private BigDecimal id;

    private String role;

    private String roleName;

    private String code;

    /**
     * 备注
     */
    private String remark;

    private Date createTime;

    private Date lastModifyTime;

    private Boolean auditAble;

    /**
     * 是否启用 0 启用 1 禁用
     */
    private Integer status;

    private BigDecimal createUserId;

    /**
     * 创建人姓名
     */
    private String createUserName;

    /**
     * 最后一次修改人id
     */
    private BigDecimal lastModifyUserId;

    /**
     * 最后一次修改人姓名
     */
    private String lastModifyUserName;

    /**
     * 是否删除（0，否，1、是）
     */
    private Integer isDeleted;

    private Integer userCount;

}
