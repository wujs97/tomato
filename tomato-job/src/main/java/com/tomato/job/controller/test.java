package com.tomato.job.controller;

import com.tomato.common.api.CommonResult;
import com.tomato.job.microservice.admin.consumer.SysDataConsumerListenerJobService;
import com.tomato.job.microservice.auth.consumer.AuthMouldJobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName: test
 * @Author: wujs
 * @Time: 2022/1/10 21:32
 */
@RestController
@RequestMapping("/job")
public class test {
    @Autowired
    AuthMouldJobService authMouldJobService;
    @Autowired
    private SysDataConsumerListenerJobService sysDataConsumerListenerJobService;

    @RequestMapping(value = "/test", method = RequestMethod.GET)
    public CommonResult test() {
        //return authMouldJobService.restCacheInterfaceRole();
        sysDataConsumerListenerJobService.sysDataConsumerListenerStart();
        return CommonResult.success("");
    }
}
