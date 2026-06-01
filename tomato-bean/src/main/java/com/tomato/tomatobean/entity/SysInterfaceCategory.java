package com.tomato.tomatobean.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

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
 * @since 2021-12-05
 */
@TableName("sys_interface_category")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SysInterfaceCategory implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.INPUT)
	private BigDecimal id;

	/**
	 * 父菜单ID，一级菜单为0
	 */
	@TableField("parent_id")
	private BigDecimal parentId;

	/**
	 * 菜单name, 对应router的name
	 */
	@TableField("name")
	private String name;

	@TableField("level")
	private Integer level;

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
	@TableLogic
	private Integer isDeleted;

	@TableField(exist = false)
	private List<SysInterfaceCategory> children = new ArrayList<>();

	@TableField(exist = false)
	private BigDecimal value;

	@TableField(exist = false)
	private String label;

}
