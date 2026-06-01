package com.tomato.tomatoadmin.microservice.consumer;

import com.tomato.common.api.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;

@FeignClient(value = "tomato-goods")
public interface GoodsService {
	@RequestMapping(value = "/goods-add-one")
	CommonResult addGoods();
}
