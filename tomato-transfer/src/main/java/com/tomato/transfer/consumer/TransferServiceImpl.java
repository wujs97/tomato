package com.tomato.transfer.consumer;

import com.tomato.common.api.HttpSendResult;
import com.tomato.tomatobean.entity.dto.SysDataDto;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class TransferServiceImpl {
	@RequestMapping(value = "/simulation-rec")
	@ResponseBody
	HttpSendResult<Map<String, String>> simulationRec(@RequestBody SysDataDto sysData) {
		HttpSendResult<Map<String, String>> result = new HttpSendResult<Map<String, String>>();
		//TODO 调用第三方接口
		if (sysData.getNumber() % 5 == 0) {
			result.setCode(500);
			result.setSuccess(false);
			result.setMessage("调用第三方接口失败!");
			return result;
		}
		HashMap<String, String> map = new HashMap<>();
		if (sysData.getNumber() % 3 == 0) {
			result.setCode(200);
			result.setSuccess(false);
			result.setMessage("调用第三方接口成功");
			map.put("result", "数据不合法");
			result.setData(map);
			return result;
		}
		result.setCode(200);
		result.setSuccess(true);
		result.setMessage("调用第三方接口成功");
		map.put("result", "备案成功!");
		result.setData(map);
		return result;
	}
}
