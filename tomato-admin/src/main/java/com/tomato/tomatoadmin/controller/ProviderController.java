package com.tomato.tomatoadmin.controller;

import com.tomato.common.service.BaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
@Api(value = "测试接口", tags = "测试接口" )
@RestController
@RefreshScope
public class ProviderController implements BaseService {


	@Value("${qqq}")
	private String java;
	@RequestMapping(value = "/getConfig",method = RequestMethod.POST)
	@ApiOperation(value = "获取测试配置文件",httpMethod = "POST")
	public String getConfig() {
		logger.error("这是错误!!!!!!!!");
		return java;
	}
}
