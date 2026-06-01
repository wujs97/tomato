package com.tomato.tomatoadmin.microservice.provider;

import com.tomato.tomatoadmin.service.SysDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName: SysDataConsumerListenerJob
 * @Author: wujs
 * @Time: 2022/1/25 22:44
 * @Description:取消暂停消费sysdata
 */
@RestController
public class SysDataConsumerListenerJobServiceImpl {
    @Autowired
    private SysDataService sysDataService;

    @RequestMapping(value = "/job/data-consumer-restart")
    public void sysDataConsumerListenerStart() {
        sysDataService.sysDataConsumerListenerStart();
    }
}
