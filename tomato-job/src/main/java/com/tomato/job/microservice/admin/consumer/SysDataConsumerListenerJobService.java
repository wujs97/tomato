package com.tomato.job.microservice.admin.consumer;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @ClassName: SysDataConsumerListenerJobService
 * @Author: wujs
 * @Time: 2022/1/25 22:49
 */
@FeignClient(value = "tomato-admin")
public interface SysDataConsumerListenerJobService {
    //取消data消息消费的暂停，继续消费消息
    @RequestMapping(value = "/job/data-consumer-restart")
    void sysDataConsumerListenerStart();
}
