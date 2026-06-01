package com.tomato.auth.microservice.consumer;

import com.tomato.tomatobean.entity.vo.SysUserVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;

@FeignClient(value = "tomato-admin")
public interface SysUserRegisterService {

	@RequestMapping(value = "/user-register")
	void registerUser(SysUserVo sysUserVo);
}
