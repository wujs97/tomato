package com.tomato.goods.controller;

import com.tomato.common.api.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @program: tomato
 * @description:
 * @author: wujs
 * @create: 2021-10-19 13:43
 */
@Api(value = "Good测试接口", tags = "Good测试接口" )
@RestController
public class TestController {
	@Value("${str}")
	private String str;

	@RequestMapping(value = "/test", method = RequestMethod.GET)
	@ApiOperation(value = "Good测试",httpMethod = "GET")
	public CommonResult test() {
		return CommonResult.success(str);
	}
}
