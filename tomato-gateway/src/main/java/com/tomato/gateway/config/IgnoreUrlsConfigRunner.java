package com.tomato.gateway.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tomato.common.constant.RedisConstant;
import com.tomato.common.constant.SysConstant;
import com.tomato.common.utils.RedisUtil;
import com.tomato.gateway.service.InterfaceService;
import com.tomato.tomatobean.entity.SysInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @ClassName: IgnoreUrlsConfigRunner
 * @Author: wujs
 * @Time: 2021/12/19 10:51
 */
@Component
public class IgnoreUrlsConfigRunner implements ApplicationRunner {
    @Autowired
    private InterfaceService interfaceService;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        setIgnoreUrls();
    }

    public void setIgnoreUrls() {
        List<String> urls = Arrays.asList("/actuator/**",
                "/tomato-auth/oauth/token",
                "/tomato-file/aliyun-message/send",
                "/swagger-ui.html",
                "/swagger-resources/**",
                "/webjars/**",
                "/csrf",
                "/tomato-admin/v2/api-docs",
                "/tomato-goods/v2/api-docs"
                );
        urls = new ArrayList<>(urls);
        //查询所有通用的接口资源，这类资源不需要登录
        List<SysInterface> list = interfaceService.getBaseMapper().selectList(new QueryWrapper<SysInterface>().eq("type", SysConstant.INTERFACE_TYPE_ALL));
        List<String> collect = list.stream().map(SysInterface::getInterfaceUrl).collect(Collectors.toList());
        urls.addAll(collect);
        redisUtil.set(RedisConstant.WHITE_INTERFACE, urls);
    }
}
