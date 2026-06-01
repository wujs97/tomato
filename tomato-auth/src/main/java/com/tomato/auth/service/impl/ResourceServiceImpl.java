package com.tomato.auth.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tomato.auth.mapper.*;
import com.tomato.auth.service.SetCacheService;
import com.tomato.common.constant.RedisConstant;
import com.tomato.common.constant.SysConstant;
import com.tomato.common.utils.ObjectCastUtil;
import com.tomato.common.utils.RedisUtil;
import com.tomato.tomatobean.entity.*;
import org.apache.commons.lang.StringUtils;
import org.checkerframework.checker.units.qual.A;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


/***
 * @Description: 资源与角色匹配关系管理业务类
 * @Author: wujs
 * @Date: 2021-9-29 16:34
 */
@Service
public class ResourceServiceImpl {

    Logger logger = LoggerFactory.getLogger(ResourceServiceImpl.class);

    @Autowired
    private SetCacheService setCacheService;

    //@PostConstruct注解的方法将会在依赖注入完成后被自动调用,只执行一次
    @PostConstruct
    void initData() {
        //缓存接口_角色信息
        setCacheService.cacheInterfaceRole();
        //缓存角色_菜单信息
        setCacheService.cacheRoleMenu();
    }
}
