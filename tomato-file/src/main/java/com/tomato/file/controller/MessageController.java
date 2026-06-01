package com.tomato.file.controller;

import com.tomato.common.api.CommonResult;
import com.tomato.file.service.MessageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

/**
 * @ClassName: MessageController
 * @Author: wujs
 * @Time: 2022/1/18 20:55
 */
@Controller
@Api(tags = "MessageController", value = "阿里云短信服务")
@RequestMapping("/aliyun-message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @ApiOperation(value = "Oss上传签名生成")
    @RequestMapping(value = "/send", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult policy(@RequestBody Map<String, String> map) {
        if (StringUtils.isBlank(map.get("phone"))) {
            return CommonResult.failed("手机号不能为空");
        }
        return messageService.sendMessage(map.get("phone"));
    }
}
