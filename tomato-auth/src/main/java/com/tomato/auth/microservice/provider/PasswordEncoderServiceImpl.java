package com.tomato.auth.microservice.provider;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @program: tomato
 * @description: 密码加密
 * @author: wujs
 * @create: 2022-02-08 09:31
 */
@RestController
public class PasswordEncoderServiceImpl {
	@Autowired
	private PasswordEncoder passwordEncoder;

	@RequestMapping(value = "/encoder")
	String encoder(@RequestBody String password) {
		return passwordEncoder.encode(password);
	}
}
