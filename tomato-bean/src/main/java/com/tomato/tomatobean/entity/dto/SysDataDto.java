package com.tomato.tomatobean.entity.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.models.auth.In;
import lombok.*;

import java.util.Date;

/**
 * @program: tomato
 * @description:
 * @author: wujs
 * @create: 2022-01-25 10:45
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SysDataDto {

	private Integer id;

	private Date createTime;

	private Integer number;

	private Integer createUserId;

	private String createUserName;

	private String content;

	private Date recTime;

	private Integer recStatus;

	private String recResult;
}
