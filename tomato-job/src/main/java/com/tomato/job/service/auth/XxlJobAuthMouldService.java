package com.tomato.job.service.auth;

import com.tomato.common.api.CommonResult;
import com.tomato.job.microservice.auth.consumer.AuthMouldJobService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * XxlJob开发示例（Bean模式）
 * <p>
 * 开发步骤：
 * 1、在Spring Bean实例中，开发Job方法，方式格式要求为 "public ReturnT<String> execute(String param)"
 * 2、为Job方法添加注解 "@XxlJob(value="自定义jobhandler名称", init = "JobHandler初始化方法", destroy = "JobHandler销毁方法")"，注解value值对应的是调度中心新建任务的JobHandler属性的值。
 * 3、执行日志：需要通过 "XxlJobLogger.log" 打印执行日志；
 */
@Slf4j
@Component
public class XxlJobAuthMouldService {

    @Autowired
    private AuthMouldJobService authMouldJobService;

    /**
     * @param
     * @return com.xxl.job.core.biz.model.ReturnT<java.lang.String>
     * @description: 缓存接口-角色，角色-菜单 定时任务
     * @author wujs
     * @date 2022/1/11 22:01
     */
    @XxlJob("restCacheInterfaceRole")
    public ReturnT<String> restCacheInterfaceRole() throws Exception {

        CommonResult result = authMouldJobService.restCacheInterfaceRole();

        if (result.getCode() == 200) {
            return ReturnT.SUCCESS;
        }
        return ReturnT.FAIL;
    }


}