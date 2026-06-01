package com.tomato.goods.controller;


import com.tomato.common.api.CommonResult;
import com.tomato.goods.service.GoodsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author wujs
 * @since 2021-10-19
 */
@RestController
@Api(value = "商品接口", tags = "商品接口")
public class GoodsController {

	@Autowired
	private GoodsService goodsService;

	@RequestMapping(value = "/goods-add", method = RequestMethod.GET)
	@ApiOperation(value = "添加一条数据", httpMethod = "GET")
	public CommonResult add() {

		return goodsService.add();
	}
}
