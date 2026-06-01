package com.tomato.job.microservice.auth.consumer;

import com.tomato.common.api.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @ClassName: SysInterfaceService
 * @Author: wujs
 * @Time: 2022/1/10 21:25
 */
@FeignClient(value = "tomato-auth")
public interface AuthMouldJobService {
    @RequestMapping(value = "/job/restart-interfaceRoleCache")
    CommonResult restCacheInterfaceRole();
}
