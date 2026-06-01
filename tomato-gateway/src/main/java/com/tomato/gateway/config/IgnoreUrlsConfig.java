package com.tomato.gateway.config;

import com.tomato.common.constant.RedisConstant;
import com.tomato.common.utils.ObjectCastUtil;
import com.tomato.common.utils.RedisUtil;
import com.tomato.gateway.service.InterfaceService;
import lombok.EqualsAndHashCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 网关白名单配置
 *
 * @author wujs
 * @return
 * @date 2021/11/24 19:26
 */
@EqualsAndHashCode(callSuper = false)
@Component
public class IgnoreUrlsConfig {

    private List<String> urls;
    @Autowired
    private InterfaceService interfaceService;
    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private IgnoreUrlsConfigRunner ignoreUrlsConfigRunner;

    public List<String> getUrls() {
        //查询缓存中所有通用的接口资源，这类资源不需要登录
        Object ignore_interface = redisUtil.get(RedisConstant.WHITE_INTERFACE);
        if (null == ignore_interface) {
            //重新缓存不需要登录的接口资源
            ignoreUrlsConfigRunner.setIgnoreUrls();
        }
        ignore_interface = redisUtil.get(RedisConstant.WHITE_INTERFACE);
        urls = ObjectCastUtil.toList(ignore_interface, String.class);
        return urls;
    }
}
