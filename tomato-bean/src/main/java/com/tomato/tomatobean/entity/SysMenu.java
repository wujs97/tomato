package com.tomato.tomatobean.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;

import java.util.ArrayList;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 *
 * </p>
 *
 * @author wujs
 * @since 2021-11-12
 */
@TableName("sys_menu")
@Data
public class SysMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 父菜单ID，一级菜单为0
     */
    @TableField("parent_id")
    private Long parentId;

    @TableField("title")
    private String title;

    @TableField("name")
    private String name;

    /**
     * 菜单URL
     */
    @TableField("path")
    private String path;

    /**
     * 菜单等级
     */
    @TableField("level")
    private String level;

    /**
     * 授权(多个用逗号分隔，如：user:list,user:create)
     */
    @TableField("perms")
    private String perms;

    @TableField("component")
    private String component;

    /**
     * 类型     0：目录   1：菜单   2：按钮
     */
    @TableField("type")
    private Integer type;

    /**
     * 菜单图标
     */
    @TableField("icon")
    private String icon;

    /**
     * 排序
     */
    @TableField("order_num")
    private Integer orderNum;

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
    private Integer isDeleted;

    /**
     * 是否存在上级（1，否，0、是）
     */
    @TableField(exist = false)
    private Integer showNext;
    /**
     * 是否存在上级（1，否，0、是）
     */
    @TableField(exist = false)
    private Integer showPer;

    @TableField(exist = false)
    private List<SysMenu> children = new ArrayList<>();


    //重写hashcode和equals  判断自定义对象是否相等
    //id 相等则视为同一个对象
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof SysMenu)) {
            return false;
        }
        SysMenu menu = (SysMenu) obj;
        return this.id.equals(menu.getId());
    }
}
