package com.tomato.tomatobean.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;

import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 *
 * </p>
 *
 * @author wujs
 * @since 2022-01-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_data")
public class SysData implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.INPUT)
	private Integer id;

	@TableField("number")
	private Integer number;

	@TableField("create_time")
	private Date createTime;

	@TableField("create_user_id")
	private Integer createUserId;

	@TableField("create_user_name")
	private String createUserName;

	@TableField("content")
	private String content;

	@TableField("rec_time")
	private Date recTime;

	@TableField("rec_status")
	private Integer recStatus;

	@TableField("rec_result")
	private String recResult;


}
