package com.tomato.tomatobean.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.io.Serializable;
import java.util.List;

/**
 * <p>
 *
 * </p>
 *
 * @author wujs
 * @since 2021-11-28
 */
@TableName("sys_interface")
public class SysInterface implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.INPUT)
    private BigDecimal id;

    /**
     * 接口路径
     */
    @TableField("interface_url")
    private String interfaceUrl;

    /**
     * 1、通用接口
     * 2、需要权限验证
     */
    @TableField("type")
    private Integer type;

    /**
     * 接口名称
     */
    @TableField("name")
    private String name;

    /**
     * 接口描述
     */
    @TableField("description")
    private String description;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    /**
     * 创建人id
     */
    @TableField("create_user_id")
    private BigDecimal createUserId;
    /**
     * 对应的分类数组
     */
    @TableField("category_ids")
    private String categoryIds;

    /**
     * 创建人姓名
     */
    @TableField("create_user_name")
    private String createUserName;

    /**
     * 最后一次修改时间
     */
    @TableField("last_modify_time")
    private Date lastModifyTime;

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
     * 0.启用 1.停用
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否删除（0，否，1、是）
     */
    @TableField("is_deleted")
    @TableLogic
    private Integer isDelete;


    @TableField(exist = false)
    private List<List<BigDecimal>> categoryIdList = new ArrayList<>();

    public List<List<BigDecimal>> getCategoryIdList() {
        return categoryIdList;
    }

    public void setCategoryIdList(List<List<BigDecimal>> categoryIdList) {
        this.categoryIdList = categoryIdList;
    }

    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public String getInterfaceUrl() {
        return interfaceUrl;
    }

    public void setInterfaceUrl(String interfaceUrl) {
        this.interfaceUrl = interfaceUrl;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public Date getLastModifyTime() {
        return lastModifyTime;
    }

    public void setLastModifyTime(Date lastModifyTime) {
        this.lastModifyTime = lastModifyTime;
    }

    public BigDecimal getLastModifyUserId() {
        return lastModifyUserId;
    }

    public void setLastModifyUserId(BigDecimal lastModifyUserId) {
        this.lastModifyUserId = lastModifyUserId;
    }

    public String getLastModifyUserName() {
        return lastModifyUserName;
    }

    public void setLastModifyUserName(String lastModifyUserName) {
        this.lastModifyUserName = lastModifyUserName;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Integer isDelete) {
        this.isDelete = isDelete;
    }

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    public String getCategoryIds() {
        return categoryIds;
    }

    public void setCategoryIds(String categoryIds) {
        this.categoryIds = categoryIds;
    }

    @Override
    public String toString() {
        return "SysInterface{" +
                "id=" + id +
                ", interfaceUrl=" + interfaceUrl +
                ", type=" + type +
                ", name=" + name +
                ", description=" + description +
                ", createTime=" + createTime +
                ", createUserId=" + createUserId +
                ", createUserName=" + createUserName +
                ", lastModifyTime=" + lastModifyTime +
                ", lastModifyUserId=" + lastModifyUserId +
                ", lastModifyUserName=" + lastModifyUserName +
                ", status=" + status +
                ", isDelete=" + isDelete +
                "}";
    }
}
