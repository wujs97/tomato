package com.tomato.tomatoadmin.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tomato.common.api.CommonResult;
import com.tomato.common.constant.RedisConstant;
import com.tomato.common.constant.SysConstant;
import com.tomato.common.query.PageRequest;
import com.tomato.common.utils.ObjectCastUtil;
import com.tomato.common.utils.RedisUtil;
import com.tomato.common.utils.UserInfo;
import com.tomato.tomatoadmin.mapper.SequenceMapper;
import com.tomato.tomatoadmin.mapper.SysMenuMapper;
import com.tomato.tomatoadmin.mapper.SysRoleMenuMapper;
import com.tomato.tomatobean.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * $!{table.comment} 服务类
 * </p>
 *
 * @author wujs
 * @since 2021-10-15
 */
@Service
public class SysMenuService extends ServiceImpl<SysMenuMapper, SysMenu> {


    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private SysUserRoleService sysUserRoleService;

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;


    @Autowired
    private SequenceMapper sequenceMapper;

    @Autowired
    private SysRoleMenuService sysRoleMenuService;

    @Autowired
    private RedisUtil redisUtil;


    /**
     * @param
     * @return com.tomato.common.api.CommonResult
     * @description: 获取所有的菜单，权限分配时使用
     * @author wujs
     * @date 2021/12/18 10:00
     */
    public CommonResult listMenu() {
        // 获取所有菜单信息,目前只取到二级菜单
        List<SysMenu> sysMenus = sysMenuMapper.selectList(
                new QueryWrapper<SysMenu>()
                        .in("type", Arrays.asList(0, 1))
                        .orderByAsc("order_num"));

        // 转成树状结构
        return CommonResult.success(buildTreeMenu(sysMenus));
    }

    /***
     * @Description: 转树状结构
     * @Author: wujs
     * @Date: 2021-10-18 17:31
     */
    private List<SysMenu> buildTreeMenu(List<SysMenu> menus) {

        List<SysMenu> finalMenus = new ArrayList<>();

        // 先各自寻找到各自的孩子
        for (SysMenu menu : menus) {
            for (SysMenu e : menus) {
                if (menu.getId().equals(e.getParentId())) {
                    menu.getChildren().add(e);
                }
            }
            // 提取出父节点
            if (menu.getParentId() == 0L) {
                finalMenus.add(menu);
            }
        }
        return finalMenus;
    }

    /***
     * @Description: 获取登录用户的基本信息
     * @Author: wujs
     * @Date: 2021-11-22 15:32
     */
    public CommonResult info() {
        LoginUserInfo user = UserInfo.loginUser();
        //当前用户角色集合
        List<SysRole> roleList = getUserRoleList(user.getId());
        //当前用户菜单集合
        List<SysMenu> sysMenus = getUserMenuList(user.getId(), roleList);
        return CommonResult.success(MapUtil.builder()
                .put("menus", sysMenus)
                .put("icon", "http://macro-oss.oss-cn-shenzhen.aliyuncs.com/mall/images/20180607/timg.jpg")
                .put("roles", roleList.stream().map(SysRole::getRole).collect(Collectors.toList()))
                .put("username", user.getUser_name())
                .map());
    }

    //获取当前用户的菜单集合
    private List<SysMenu> getUserMenuList(BigDecimal id, List<SysRole> roleList) {
        //1、从缓存中获取角色的菜单集合
        Set<SysMenu> sysMenus = new HashSet<>();
        for (SysRole sysRole : roleList) {
            Object object = redisUtil.get(RedisConstant.ROLE_MENU_LIST + sysRole.getId());
            if (null == object) {
                continue;
            }
            List<SysMenu> menus = ObjectCastUtil.toEntityList(object, SysMenu.class);
            for (SysMenu menu : menus) {
                sysMenus.add(menu);
            }
        }
        if (CollectionUtil.isEmpty(sysMenus)) {
            List<SysRoleMenu> sysRoleMenus = sysRoleMenuMapper.selectList(new QueryWrapper<SysRoleMenu>()
                    .in("role_id", roleList.parallelStream().map(SysRole::getId).collect(Collectors.toList()))
                    .select("menu_id"));
            if (CollectionUtil.isEmpty(sysRoleMenus)) {
                return new ArrayList<SysMenu>();
            }
            return sysMenuMapper.selectList(new QueryWrapper<SysMenu>()
                    .in("id", sysRoleMenus.stream().map(SysRoleMenu::getMenuId).collect(Collectors.toSet())));
        }
        return sysMenus.stream().collect(Collectors.toList());
    }

    //获取当前用户的角色集合
    private List<SysRole> getUserRoleList(BigDecimal id) {
        Object object = redisUtil.get(RedisConstant.USER_ROLE_LIST + id);
        if (null == object) {
            // 获取权限信息
            List<SysUserRole> userRoleList = sysUserRoleService.getBaseMapper()
                    .selectList(new QueryWrapper<SysUserRole>()
                            .eq("user_id", id));

            List<SysRole> sysRoles = sysRoleService.getBaseMapper()
                    .selectBatchIds(
                            userRoleList.stream()
                                    .map(SysUserRole::getRoleId)
                                    .collect(Collectors.toList())
                    );
            redisUtil.set(RedisConstant.USER_ROLE_LIST + id, sysRoles);
        }
        object = redisUtil.get(RedisConstant.USER_ROLE_LIST + id);
        return ObjectCastUtil.toEntityList(object, SysRole.class);

    }

    /**
     * @param pageRequest
     * @return com.tomato.common.api.CommonResult
     * @Description:菜单集合
     * @author wujs
     * @date 2021/12/11 13:35
     */
    public CommonResult listInfo(PageRequest pageRequest) {
        List<SysMenu> sysMenus = new ArrayList<>();
        if (pageRequest.getData().get("queryType").equals("list")) {//菜单集合
            PageHelper.startPage(pageRequest.getPage(), pageRequest.getLimit());
            sysMenus = sysMenuMapper.listInfo(pageRequest);

        } else if (pageRequest.getData().get("queryType").equals("next")) {//下级菜单
            PageHelper.startPage(pageRequest.getPage(), pageRequest.getLimit());
            sysMenus = sysMenuMapper.selectList(new QueryWrapper<SysMenu>()
                    .eq("parent_id", Long.parseLong(pageRequest.getData().get("parentId") + "")));
        } else {//上级菜单
            PageHelper.startPage(pageRequest.getPage(), pageRequest.getLimit());
            SysMenu menu = sysMenuMapper.selectById(Long.parseLong(pageRequest.getData().get("parentId") + ""));
            sysMenus.add(sysMenuMapper.selectById(menu.getParentId()));
        }
        //判断是否存在上级或者下级菜单
        for (SysMenu sysMenu : sysMenus) {
            Integer count = sysMenuMapper.selectCount(new QueryWrapper<SysMenu>()
                    .eq("parent_id", sysMenu.getId()));
            if (count > 0) {
                sysMenu.setShowNext(SysConstant.STATUS_ZERO);
            } else {
                sysMenu.setShowNext(SysConstant.STATUS_ONE);
            }
            //判断是否存在上级菜单
            if (sysMenu.getParentId() != 0) {
                sysMenu.setShowPer(SysConstant.STATUS_ZERO);
            } else {
                sysMenu.setShowPer(SysConstant.STATUS_ONE);

            }
        }

        return CommonResult.success(new PageInfo<>(sysMenus));
    }

    /**
     * @param title
     * @param name
     * @param orderNum
     * @param id
     * @param parentId
     * @return com.tomato.common.api.CommonResult
     * @description: 新增或者修改菜单信息
     * @author wujs
     * @date 2021/12/12 15:15
     */
    public CommonResult menuSave(String title, String name, Integer orderNum, Long id, Long parentId) {
        LoginUserInfo user = UserInfo.loginUser();
        SysMenu menu = null;
        if (null != id) {
            menu = sysMenuMapper.selectById(id);
            menu.setLastModifyUserId(user.getId());
            menu.setLastModifyUserName(user.getReal_name());
            menu.setLastModifyTime(new Date());
        } else {
            menu = new SysMenu();
            menu.setId(sequenceMapper.getSeq("seq_sys_menu").longValue());
            menu.setCreateTime(new Date());
            menu.setCreateUserId(user.getId());
            menu.setCreateUserName(user.getReal_name());
            menu.setType(SysConstant.STATUS_ONE);
        }

        menu.setName(name);
        menu.setTitle(title);
        if (parentId == 0) {
            menu.setLevel("1");
        } else {
            menu.setLevel(Integer.valueOf(sysMenuMapper.selectById(parentId).getLevel()) + 1 + "");
        }
        menu.setIsDeleted(SysConstant.NO_DELETE);
        menu.setOrderNum(orderNum);
        menu.setParentId(parentId);
        try {
            saveOrUpdate(menu);
            return CommonResult.success("操作成功");
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("操作失败：" + e.getMessage());
        }
    }

    /**
     * @param roleId
     * @return com.tomato.common.api.CommonResult
     * @description: 根据角色id，获取当前角色已经有的菜单权限，权限分配时使用
     * @author wujs
     * @date 2021/12/18 10:39
     */
    public CommonResult roleMenu(Long roleId) {

        List<Long> ids = sysRoleMenuMapper.selectList(
                new QueryWrapper<SysRoleMenu>()
                        .eq("role_id", roleId)
                        .select("menu_id"))
                .stream()
                .map(SysRoleMenu::getMenuId)
                .collect(Collectors.toList());

        if (CollectionUtil.isEmpty(ids)) {
            return CommonResult.success(new ArrayList<SysMenu>());
        }

        return CommonResult.success(sysMenuMapper.selectList(
                new QueryWrapper<SysMenu>()
                        .in("id", ids)
        ));

    }

    /**
     * @param roleId
     * @param menuIds
     * @return com.tomato.common.api.CommonResult
     * @description: 分配菜单权限
     * @author wujs
     * @date 2021/12/18 11:02
     */
    @Transactional
    public CommonResult saveRoleMenu(Long roleId, Object menuIds) {

        try {
            //1、先删除role对应的菜单关系
            sysRoleMenuMapper.delete(new QueryWrapper<SysRoleMenu>().eq("role_id", roleId));
            //2、重新保存
            List<Integer> ids = ObjectCastUtil.toList(menuIds, Integer.class);
            List list = new ArrayList<SysRoleMenu>();
            for (Integer id : ids) {
                SysRoleMenu sysRoleMenu = new SysRoleMenu();
                sysRoleMenu.setMenuId(Long.valueOf(id));
                sysRoleMenu.setRoleId(roleId);
                list.add(sysRoleMenu);
            }
            sysRoleMenuService.saveBatch(list);
            //3、重新缓存角色，菜单信息
            cacheRoleMenu(roleId, ids);
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("操作失败：" + e.getMessage());
        }
        return CommonResult.success("操作成功");
    }

    private void cacheRoleMenu(Long roleId, List<Integer> ids) {
        List<SysMenu> list = sysMenuMapper.selectBatchIds(ids);
        redisUtil.del(RedisConstant.ROLE_MENU_LIST + roleId);
        redisUtil.set(RedisConstant.ROLE_MENU_LIST + roleId, list);
    }

}
