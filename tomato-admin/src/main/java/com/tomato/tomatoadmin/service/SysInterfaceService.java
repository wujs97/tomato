package com.tomato.tomatoadmin.service;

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
import com.tomato.tomatoadmin.mapper.SysInterfaceMapper;
import com.tomato.tomatobean.entity.*;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


/**
 * <p>
 * $!{table.comment} 服务类
 * </p>
 *
 * @author wujs
 * @since 2021-11-28
 */
@Service
public class SysInterfaceService extends ServiceImpl<SysInterfaceMapper, SysInterface> {

    @Autowired
    private SysInterfaceMapper sysInterfaceMapper;

    @Autowired
    private SequenceMapper sequenceMapper;
    @Autowired
    private SysRoleCategoryService sysRoleCategoryService;

    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private SysInterfaceCategoryService sysInterfaceCategoryService;
    @Autowired
    private SysInterfaceCategoryRelationService sysInterfaceCategoryRelationService;

    public CommonResult listInfo(PageRequest pageRequest) {

        PageHelper.startPage(pageRequest.getPage(), pageRequest.getLimit());
        List<SysInterface> list = sysInterfaceMapper.listInfo(pageRequest);
        for (SysInterface sysInterface : list) {
            if (StringUtils.isBlank(sysInterface.getCategoryIds())) {
                continue;
            }
            sysInterface.setCategoryIdList(dealCategoryIdsToList(sysInterface.getCategoryIds()));

        }
        return CommonResult.success(new PageInfo<>(list));

    }

    /**
     * Description 把字符串处理成集合，前端el-cascader需要这种数据格式
     *
     * @param categoryIds
     * @return java.util.List<java.util.List < java.math.BigDecimal>>
     * @author wujs
     * @date 2021/12/11 10:02
     */
    private List<List<BigDecimal>> dealCategoryIdsToList(String categoryIds) {

        String str = categoryIds.replaceAll(" ", "");
        if ("[]".equals(str)) {
            return new ArrayList<>();
        }
        str = str.replaceAll("]]", "");
        str = str.substring(1, str.length());
        String[] split = str.split("],");
        ArrayList<List<BigDecimal>> list = new ArrayList<>();
        for (String s : split) {
            String ids = s.substring(1, s.length());
            String[] split1 = ids.split(",");
            ArrayList<BigDecimal> bigDecimals = new ArrayList<>();
            for (String s1 : split1) {
                bigDecimals.add(new BigDecimal(s1));
            }
            list.add(bigDecimals);
        }
        System.out.println(list.toString());

        return list;
    }

    /***
     * @Description: 新增或者修改接口信息
     * @Author: wujs
     * @Date: 2021-12-10 13:37
     */
    @Transactional
    public CommonResult interfaceSave(String id, Object categoryId, String name, String url, String description, String type, String status) {
        LoginUserInfo user = UserInfo.loginUser();

        SysInterface sysInterface = null;

        if (StringUtils.isNotBlank(id)) {
            sysInterface = sysInterfaceMapper.selectById(new BigDecimal(id));
            //删除改接口对应的 接口-分类关系数据 sys_interface_category_relation
            deleteInterfaceCategoryRelation(sysInterface.getId());
        } else {
            sysInterface = new SysInterface();
            sysInterface.setId(sequenceMapper.getSeq("seq_sys_interface"));
            sysInterface.setCreateTime(new Date());
            sysInterface.setCreateUserId(user.getId());
            sysInterface.setCreateUserName(user.getReal_name());
        }

        sysInterface.setLastModifyTime(new Date());
        sysInterface.setLastModifyUserId(user.getId());
        sysInterface.setLastModifyUserName(user.getReal_name());

        sysInterface.setInterfaceUrl(url);
        sysInterface.setDescription(description);
        sysInterface.setName(name);
        sysInterface.setCategoryIds(categoryId + "");
        sysInterface.setStatus(Integer.valueOf(status));
        sysInterface.setIsDelete(SysConstant.NO_DELETE);
        sysInterface.setType(Integer.valueOf(type));

        saveOrUpdate(sysInterface);

        if (SysConstant.INTERFACE_TYPE_ALL.equals(Integer.valueOf(type))) {
            //通用接口加入访问白名单
            dealWhiteInterface(sysInterface);
        }
        if (SysConstant.INTERFACE_TYPE_LOGIN.equals(Integer.valueOf(type))) {
            // 需要登录，缓存接口—角色关系信息
            dealeNeedLoginOrAuth(sysInterface, categoryId, SysConstant.INTERFACE_TYPE_LOGIN);

        }
        if (SysConstant.INTERFACE_TYPE_AUTH.equals(Integer.valueOf(type))) {
            //当接口需要权限认证时，存入接口-分类关系表
            saveInterfaceCategoryRelation(sysInterface.getId(), categoryId, user);
            dealeNeedLoginOrAuth(sysInterface, categoryId, SysConstant.INTERFACE_TYPE_AUTH);
        }
        return CommonResult.success("操作成功");
    }

    //处理需要登录的接口_角色缓存信息
    private void dealeNeedLoginOrAuth(SysInterface sysInterface, Object ids, Integer type) {
        List<BigDecimal> categoryIds = castCateGoryIds(ids);
        //查询出这些分类对应的角色
        List<SysRole> sysRoles = new ArrayList<SysRole>();
        if (SysConstant.INTERFACE_TYPE_AUTH.equals(type)) {
            List<Long> roleIds = sysRoleCategoryService.getBaseMapper().selectList(new QueryWrapper<SysRoleCategory>()
                    .in("category_id", categoryIds)
                    .select("role_id"))
                    .stream()
                    .map(SysRoleCategory::getRoleId)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(roleIds)) {
                //如果分类没有赋权角色，则指定系统管理员
                sysRoles = sysRoleService.getBaseMapper().selectList(new QueryWrapper<SysRole>().eq("role", "admin"));
            } else {
                sysRoles = sysRoleService.getBaseMapper().selectBatchIds(roleIds);
            }
        }
        if (SysConstant.INTERFACE_TYPE_LOGIN.equals(type)) {
            //需要登录就是全部启用的角色都可以访问
            sysRoles = sysRoleService.getBaseMapper().selectList(new QueryWrapper<SysRole>()
                    .eq("status", SysConstant.STATUS_USE));
        }

        //查出这些角色id对应的角色信息
        sysInterfaceCategoryService.cacheInterface(Arrays.asList(sysInterface), sysRoles);
    }

    //通用接口加入访问白名单
    private void dealWhiteInterface(SysInterface sysInterface) {
        //1、删除此接口的接口_角色缓存信息
        redisUtil.del(RedisConstant.URL_ROLE_RELATION + sysInterface.getInterfaceUrl());
        //2、缓存白名单信息
        Object object = redisUtil.get(RedisConstant.WHITE_INTERFACE);
        if (null == object) {
            redisUtil.set(RedisConstant.WHITE_INTERFACE, Arrays.asList(sysInterface.getInterfaceUrl()));
        } else {
            List<String> list = ObjectCastUtil.toList(object, String.class);
            if (list.contains(sysInterface.getInterfaceUrl())) {
                return;
            }
            list.add(sysInterface.getInterfaceUrl());
            redisUtil.set(RedisConstant.WHITE_INTERFACE, list);
        }
    }

    //删除对应的接口-分类关系数据
    @Transactional
    void deleteInterfaceCategoryRelation(BigDecimal interfaceId) {
        sysInterfaceCategoryRelationService.getBaseMapper().delete(new QueryWrapper<SysInterfaceCategoryRelation>().eq("interface_id", interfaceId));
    }

    @Transactional
    void saveInterfaceCategoryRelation(BigDecimal interfaceId, Object ids, LoginUserInfo user) {

        List<BigDecimal> idList = castCateGoryIds(ids);

        ArrayList<SysInterfaceCategoryRelation> list = new ArrayList<>();
        for (BigDecimal id : idList) {

            SysInterfaceCategoryRelation relation = new SysInterfaceCategoryRelation();
            relation.setId(sequenceMapper.getSeq("seq_sys_interface_category_relation"));
            relation.setInterfaceId(interfaceId);
            relation.setCategoryId(id);
            relation.setCreateTime(new Date());
            relation.setCreateUserId(user.getId());
            relation.setCreateUserName(user.getReal_name());
            list.add(relation);
            sysInterfaceCategoryRelationService.save(relation);
        }
    }

    //处理前端传过来的分类数组
    private List<BigDecimal> castCateGoryIds(Object ids) {
        if (null == ids) {
            return new ArrayList<>();
        }
        List<Object> objects = ObjectCastUtil.toList(ids, Object.class);
        List<List<Integer>> collect = objects.stream().map(it -> ObjectCastUtil.toList(it, Integer.class)).collect(Collectors.toList());
        return collect.stream().map(it -> new BigDecimal(it.get(it.size() - 1))).collect(Collectors.toList());
    }

    @Transactional
    public CommonResult deleted(BigDecimal id) {
        //1、删除所有的接口-分类关系数据
        sysInterfaceCategoryRelationService.getBaseMapper().delete(
                new QueryWrapper<SysInterfaceCategoryRelation>()
                        .eq("interface_id", id));
        //2、删除接口数据
        sysInterfaceMapper.deleteById(id);
        return CommonResult.success("删除成功");
    }
}
