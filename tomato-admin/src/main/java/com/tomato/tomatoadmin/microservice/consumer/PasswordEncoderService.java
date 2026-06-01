package com.tomato.tomatoadmin.microservice.consumer;

import com.tomato.common.api.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;

@FeignClient(value = "tomato-auth")
public interface PasswordEncoderService {
	@RequestMapping(value = "/encoder")
	String encoder(String password);
}
