package com.tomato.auth.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tomato.auth.mapper.*;
import com.tomato.common.constant.MessageConstant;
import com.tomato.common.constant.RedisConstant;
import com.tomato.common.constant.SysConstant;
import com.tomato.common.utils.ObjectCastUtil;
import com.tomato.common.utils.RedisUtil;
import com.tomato.tomatobean.entity.*;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @ClassName: SetCacheUtils
 * @Author: wujs
 * @Time: 2022/1/1 17:34
 * 缓存公共服务类
 */
@Service
public class SetCacheService {
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysRoleMapper sysRoleMapper;
    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private SysInterfaceMapper sysInterfaceMapper;

    @Autowired
    private SysInterfaceCategoryRelationMapper sysInterfaceCategoryRelationMapper;

    @Autowired
    private SysInterfaceCategoryMapper sysInterfaceCategoryMapper;

    @Autowired
    private SysRoleCategoryMapper sysRoleCategoryMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Autowired
    private SysMenuMapper sysMenuMapper;



    /**
     * @param userId
     * @return void
     * @description: 缓存用户—角色
     * @author wujs
     * @date 2022/1/1 17:24
     */
    public List<SysRole> cacheUserRole(BigDecimal userId) {
        //查询当前用户的角色信息
        List<SysUserRole> userIdList = sysUserRoleMapper.selectList(
                new QueryWrapper<SysUserRole>()
                        .eq("user_id", userId));
        List<BigDecimal> roleIds = userIdList.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(roleIds)) {
            throw new DisabledException(MessageConstant.PERMISSION_DENIED);
        }
        List<SysRole> sysRoles = sysRoleMapper.selectList(new QueryWrapper<SysRole>().in("id", roleIds));
        redisUtil.set(RedisConstant.USER_ROLE_LIST + userId, sysRoles);
        return sysRoles;
    }

    public void cacheInterfaceRole() {

        //需要登录的接口
        //1.1、获取所有需要登录的接口 type=2
        List<SysInterface> sysInterfaces = sysInterfaceMapper.selectList(
                new QueryWrapper<SysInterface>()
                        .eq("type", SysConstant.INTERFACE_TYPE_LOGIN)
                        .eq("status", SysConstant.STATUS_USE)
        );
        if (CollectionUtil.isNotEmpty(sysInterfaces)) {
            //1.2、获取所有的角色
            List<SysRole> sysRoles = sysRoleMapper.selectList(new QueryWrapper<SysRole>().eq("status", SysConstant.STATUS_USE));
            if (CollectionUtil.isNotEmpty(sysRoles)) {
                //缓存所有需要登录的 接口-角色
                cacheInterface(sysInterfaces, sysRoles);
            }
        }

        //2、判断每个需要权限验证的接口可访问角色
        //2.1、获取所有接口分类
        List<SysInterfaceCategory> sysInterfaceCategoryList = sysInterfaceCategoryMapper.selectList(
                new QueryWrapper<SysInterfaceCategory>()
        );

        //2.2、获取接口分类里的所有接口
        for (SysInterfaceCategory sysInterfaceCategory : sysInterfaceCategoryList) {

            //获取此接口分类对应的 接口-接口分类关系表 sys_interface_category_relation
            List<SysInterfaceCategoryRelation> sysInterfaceCategoryRelationList = sysInterfaceCategoryRelationMapper.selectList(
                    new QueryWrapper<SysInterfaceCategoryRelation>().eq("category_id", sysInterfaceCategory.getId()).select("interface_id")
            );

            if (CollectionUtil.isEmpty(sysInterfaceCategoryRelationList)) continue;

            //2.3获取此接口分类所有的接口id
            ArrayList<BigDecimal> interfaceIds = new ArrayList<>();
            sysInterfaceCategoryRelationList.forEach(item -> interfaceIds.add(item.getInterfaceId()));

            //2.4这个接口分类下的所有接口 sys_interface
            List<SysInterface> interfaces = sysInterfaceMapper.selectList(new QueryWrapper<SysInterface>().in("id", interfaceIds));

            //2.5获取此接口分类对应的角色-接口分类 sys_role_category
            List<SysRoleCategory> sysRoleCategories = sysRoleCategoryMapper.selectList(
                    new QueryWrapper<SysRoleCategory>().eq("category_id", sysInterfaceCategory.getId())
            );

            if (CollectionUtil.isEmpty(sysRoleCategories)) {
                continue;
            }

            ArrayList<BigDecimal> roleIds = new ArrayList<>();
            sysRoleCategories.forEach(item -> roleIds.add(new BigDecimal(item.getRoleId())));

            if (CollectionUtil.isEmpty(roleIds)) {
                continue;
            }
            //获取此接口分类所有的角色
            List<SysRole> roles = sysRoleMapper.selectList(
                    new QueryWrapper<SysRole>().in("id", roleIds)
                            .eq("status", SysConstant.STATUS_USE));
            cacheInterface(interfaces, roles);
        }
    }


    /***
     * @Description: 缓存接口-角色
     * @Author: wujs
     * @Date: 2021-11-11 17:19
     */
    private void cacheInterface(List<SysInterface> interfaces, List<SysRole> roles) {

        List<String> list = roles.stream()
                .filter(it -> StringUtils.isNotBlank(it.getRole()))
                .map(SysRole::getRole)
                .collect(Collectors.toList())
                .stream()
                .map(it -> it.replaceAll(" ", ""))
                .collect(Collectors.toList());

        for (SysInterface sysInterface : interfaces) {

            //从缓存中获取该接口的角色权限,如果有就判断是否包含要新增的角色权限,如果为空则直接新增
            Object item = redisUtil.get(RedisConstant.URL_ROLE_RELATION + sysInterface.getInterfaceUrl());
            if (null == item) {
                redisUtil.set(RedisConstant.URL_ROLE_RELATION + sysInterface.getInterfaceUrl(), list);
                continue;
            }
            //获取缓存中该接口的权限
            List<String> authorities = ObjectCastUtil.toList(item, String.class);
            //如果缓存中的权限包含预新增的全部,则返回,否则,先删除缓存再重新添加
            if (authorities.containsAll(list)) {
                continue;
            }
            for (String role : list) {//加入在缓存中存在，但是预新增集合中不存在的list
                if (authorities.contains(role)) continue;
                authorities.add(role);
            }
            //去除空字符串
            authorities = authorities.stream().map(it -> it.replaceAll(" ", "")).collect(Collectors.toList());
            redisUtil.del(RedisConstant.URL_ROLE_RELATION + sysInterface.getInterfaceUrl());
            redisUtil.set(RedisConstant.URL_ROLE_RELATION + sysInterface.getInterfaceUrl(), authorities);
        }
    }

    /**
     * @param
     * @return void
     * @description: 启动时缓存角色_菜单信息
     * @author wujs
     * @date 2022/1/1 14:05
     */
    public void cacheRoleMenu() {
        //1、获取所有角色id集合
        List<BigDecimal> roleIds = sysRoleMapper.selectList(new QueryWrapper<SysRole>().select("id"))
                .stream().map(SysRole::getId).collect(Collectors.toList());
        //2、获取每个角色分配的菜单信息
        for (BigDecimal roleId : roleIds) {
            Set<Long> menuIds = sysRoleMenuMapper.selectList(new QueryWrapper<SysRoleMenu>().eq("role_id", roleId))
                    .stream()
                    .map(SysRoleMenu::getMenuId)
                    .collect(Collectors.toSet());
            if (CollectionUtil.isEmpty(menuIds)) {
                continue;
            }
            cacheRoleMenu(roleId.toString(), sysMenuMapper.selectBatchIds(menuIds));
        }
    }

    /**
     * @param roleId
     * @param list
     * @return void
     * @description: 把角色_菜单集合缓存到Redis中
     * @author wujs
     * @date 2022/1/1 16:51
     */
    private void cacheRoleMenu(String roleId, List<SysMenu> list) {
        //1、获取缓存中该角色的菜单信息
        Object object = redisUtil.get(RedisConstant.ROLE_MENU_LIST + roleId);
        if (null == object) {
            //没有此角色的菜单信息就直接存入缓存
            redisUtil.set(RedisConstant.ROLE_MENU_LIST + roleId, list);
        }
        //如果存在这个菜单信息，直接删除，再存入。不需要判断包含关系
        redisUtil.del(RedisConstant.ROLE_MENU_LIST + roleId);
        redisUtil.set(RedisConstant.ROLE_MENU_LIST + roleId, list);
    }
}
