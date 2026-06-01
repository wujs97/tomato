package com.tomato.file.controller;


import com.tomato.common.api.CommonResult;
import com.tomato.file.service.OssService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

/**
 * @author wujs
 * @description:Oss对象存储管理Controller
 * @date 2022/1/8 20:36
 */
@Controller
@Api(tags = "OssController", value = "Oss管理")
@RequestMapping("/aliyun-oss")
public class OssController {
    @Autowired
    private OssService ossService;

    @ApiOperation(value = "Oss上传签名生成")
    @RequestMapping(value = "/policy", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult policy() {
        return CommonResult.success(ossService.policy());
    }

    @ApiOperation(value = "Oss上传成功回调")
    @RequestMapping(value = "/callback", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult callback(HttpServletRequest request) {
        return CommonResult.success(ossService.callback(request));
    }

}
