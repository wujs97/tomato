package com.tomato.tomatoadmin.microservice.consumer;

import com.tomato.common.api.HttpSendResult;
import com.tomato.tomatobean.entity.dto.SysDataDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@FeignClient(value = "tomato-transfer")
public interface TransferService {
	//模拟推送
	@RequestMapping(value = "/simulation-rec")
	@ResponseBody
	HttpSendResult<Map<String, String>> simulationRec(SysDataDto sysDataDto);
}
