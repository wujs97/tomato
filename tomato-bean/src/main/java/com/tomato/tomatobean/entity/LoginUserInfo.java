package com.tomato.tomatobean.entity;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @program: tomato
 * @description: 登录的用户
 * @author: wujs
 * @create: 2021-10-18 11:19
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class LoginUserInfo {
	private String user_name;
	private String real_name;
	private List<String> scope;
	private BigDecimal id;
	private String exp;
	private List<String> authorities;
	private String jti;
	private String client_id;

}
