package com.tomato.tomatobean.entity;

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author wujs
 * @since 2021-12-10
 */
@TableName("sys_interface_category_relation")
public class SysInterfaceCategoryRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.INPUT)
    private BigDecimal id;

    /**
     * 接口资源id
     */
    @TableField("interface_id")
    private BigDecimal interfaceId;

    /**
     * 接口分类id
     */
    @TableField("category_id")
    private BigDecimal categoryId;

    @TableField("create_time")
    private Date createTime;

    @TableField("create_user_id")
    private BigDecimal createUserId;

    @TableField("create_user_name")
    private String createUserName;

    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }
    public BigDecimal getInterfaceId() {
        return interfaceId;
    }

    public void setInterfaceId(BigDecimal interfaceId) {
        this.interfaceId = interfaceId;
    }
    public BigDecimal getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(BigDecimal categoryId) {
        this.categoryId = categoryId;
    }
    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    public BigDecimal getCreateUserId() {
        return createUserId;
    }

    public void setCreateUserId(BigDecimal createUserId) {
        this.createUserId = createUserId;
    }
    public String getCreateUserName() {
        return createUserName;
    }

    public void setCreateUserName(String createUserName) {
        this.createUserName = createUserName;
    }

    @Override
    public String toString() {
        return "SysInterfaceCategoryRelation{" +
            "id=" + id +
            ", interfaceId=" + interfaceId +
            ", categoryId=" + categoryId +
            ", createTime=" + createTime +
            ", createUserId=" + createUserId +
            ", createUserName=" + createUserName +
        "}";
    }
}
