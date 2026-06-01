package com.tomato.auth.microservice.provider;

import com.tomato.auth.service.SetCacheService;
import com.tomato.common.api.CommonResult;
import com.tomato.common.utils.DateUtil;
import com.tomato.common.utils.DingMsgUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @ClassName: AuthRestartInterfaceRoleService
 * @Author: wujs
 * @Description：tomato-auth下定时任务提供端
 * @Time: 2022/1/1 23:53
 */
@RestController
public class AuthMouldJobServiceImp {
    Logger logger = LoggerFactory.getLogger(AuthMouldJobServiceImp.class);

    @Autowired
    private SetCacheService setCacheService;
    @Autowired
    private DingMsgUtil dingMsgUtil;

    //重置接口—角色权限
    @RequestMapping(value = "/job/restart-interfaceRoleCache")
    public CommonResult<String> restartInterfaceRoleCache() {

        logger.info("-------------------------------重新缓存接口-角色，角色-菜单-----------------------------------");
        //删除所有的信息
        setCacheService.cacheRoleMenu();
        setCacheService.cacheInterfaceRole();
        dingMsgUtil.sendMsg("缓存接口-角色，角色-菜单定时任务执行成功！执行时间："
                + DateUtil.toStr("yyyy-MM-dd HH:mm:ss", new Date()));
        return CommonResult.success("缓存接口-角色，角色-菜单定时任务执行成功！执行时间："
                + DateUtil.toStr("yyyy-MM-dd HH:mm:ss", new Date()));
    }
}
