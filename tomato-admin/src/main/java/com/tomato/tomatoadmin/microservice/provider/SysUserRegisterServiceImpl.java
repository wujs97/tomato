package com.tomato.tomatoadmin.microservice.provider;

import com.tomato.tomatoadmin.service.SysUserService;
import com.tomato.tomatobean.entity.vo.SysUserVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @program: tomato
 * @description: 注册用户
 * @author: wujs
 * @create: 2022-02-07 15:35
 */
@RestController
public class SysUserRegisterServiceImpl {
	@Autowired
	private SysUserService userService;

	@RequestMapping(value = "/user-register")
	void registerUser(@RequestBody SysUserVo sysUserVo) {
		userService.register(sysUserVo);
	}
}
