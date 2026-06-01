package com.tomato.tomatoadmin.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tomato.common.api.CommonResult;
import com.tomato.common.constant.RedisConstant;
import com.tomato.common.constant.SysConstant;
import com.tomato.common.query.PageRequest;
import com.tomato.common.utils.ObjectCastUtil;
import com.tomato.common.utils.RedisUtil;
import com.tomato.common.utils.UserInfo;
import com.tomato.tomatoadmin.mapper.SequenceMapper;
import com.tomato.tomatoadmin.mapper.SysInterfaceCategoryMapper;
import com.tomato.tomatobean.entity.*;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * $!{table.comment} 服务类
 * </p>
 *
 * @author wujs
 * @since 2021-12-05
 */
@Service
public class SysInterfaceCategoryService extends ServiceImpl<SysInterfaceCategoryMapper, SysInterfaceCategory> {

    Logger logger = LoggerFactory.getLogger(SysInterfaceCategoryService.class);


    @Autowired
    private SysInterfaceCategoryMapper sysInterfaceCategoryMapper;
    @Autowired
    private SequenceMapper sequenceMapper;
    @Autowired
    private SysInterfaceCategoryRelationService sysInterfaceCategoryRelationService;

    @Autowired
    private SysInterfaceService sysInterfaceService;

    @Autowired
    private SysRoleCategoryService sysRoleCategoryService;

    @Autowired
    private SysRoleService sysRoleService;


    @Autowired
    private RedisUtil redisUtil;

    public CommonResult listInfo(PageRequest pageRequest) {

        // 获取所有分类信息
        List<SysInterfaceCategory> sysInterfaceCategoryList = sysInterfaceCategoryMapper.listInfo(pageRequest);
        return CommonResult.success(buildTreeMenu(sysInterfaceCategoryList, null == pageRequest.getData() ? "" : pageRequest.getData().get("type").toString()));
    }

    public CommonResult categoryList(PageRequest pageRequest) {

        // 获取所有分类信息
        List<SysInterfaceCategory> sysInterfaceCategoryList = sysInterfaceCategoryMapper.listInfo(pageRequest);
        return CommonResult.success(buildTreeMenu(sysInterfaceCategoryList, "show_max"));
    }

    /***
     * @Description: 条件查询转树
     * @Author: wujs
     * @Date: 2021-12-8 13:42
     */
    private List<SysInterfaceCategory> buildTreeMenu(List<SysInterfaceCategory> categories, String type) {

        List<SysInterfaceCategory> finalCategory = new ArrayList<>();

        // 先各自寻找到各自的孩子
        for (SysInterfaceCategory category : categories) {

            category.setLabel(category.getName());
            category.setValue(category.getId());
            for (SysInterfaceCategory e : categories) {
                if (category.getId().equals(e.getParentId())) {
                    e.setValue(e.getId());
                    e.setLabel(e.getName());
                    category.getChildren().add(e);
                }
            }
            if (type.equals("show_max_no")) {
                // 提取出父节点
                if (category.getLevel() == 1) {
                    finalCategory.add(category);
                }
            } else {//展示最顶层
                if (category.getLevel() == 0) {
                    finalCategory.add(category);
                }
            }
        }
        return finalCategory;
    }

    /***
     * @Description: 新增或修改分类
     * @Author: wujs
     * @Date: 2021-12-9 11:29
     */
    public CommonResult saveCateGory(String name, String parentId, String id) {
        LoginUserInfo user = UserInfo.loginUser();
        SysInterfaceCategory category = new SysInterfaceCategory();
        category.setName(name);
        category.setParentId(new BigDecimal(parentId));
        category.setLevel(sysInterfaceCategoryMapper.selectById(new BigDecimal(parentId)).getLevel() + 1);
        category.setStatus(SysConstant.STATUS_ZERO);
        category.setIsDeleted(SysConstant.NO_DELETE);
        category.setLastModifyTime(new Date());
        category.setLastModifyUserId(user.getId());
        category.setLastModifyUserName(user.getReal_name());

        try {
            if (StringUtils.isNotBlank(id)) {
                category.setId(new BigDecimal(id));
                sysInterfaceCategoryMapper.updateById(category);
            } else {
                category.setId(sequenceMapper.getSeq("seq_sys_interface_category"));
                category.setCreateTime(new Date());
                category.setCreateUserId(user.getId());
                category.setCreateUserName(user.getReal_name());
                category.setCreateTime(new Date());
                category.setCreateUserId(user.getId());
                category.setCreateUserName(user.getReal_name());
                sysInterfaceCategoryMapper.insert(category);
            }
            return CommonResult.success("操作成功");
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("操作失败:" + e.getMessage());
        }
    }

    /***
     * @Description: 删除分类
     * @Author: wujs
     * @Date: 2021-12-9 11:31
     */
    public CommonResult deleteCategory(BigDecimal id) {
        try {
            //1、删除该分类下关联的接口 接口—分类中间表数据
            sysInterfaceCategoryRelationService.getBaseMapper().delete(
                    new QueryWrapper<SysInterfaceCategoryRelation>().eq("category_id", id)
            );
            //2、删除分类信息
            sysInterfaceCategoryMapper.deleteById(id);
            return CommonResult.success("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("删除失败:" + e.getMessage());
        }
    }

    /**
     * @param role_id
     * @return com.tomato.common.api.CommonResult
     * @description: 每个角色对应的资源分类
     * @author wujs
     * @date 2021/12/18 21:11
     */
    public CommonResult roleResource(Long role_id) {

        List<BigDecimal> ids = sysRoleCategoryService.getBaseMapper().selectList(
                new QueryWrapper<SysRoleCategory>()
                        .eq("role_id", role_id)
                        .select("category_id"))
                .stream()
                .map(SysRoleCategory::getCategoryId)
                .collect(Collectors.toList());

        if (CollectionUtil.isEmpty(ids)) {
            return CommonResult.success(new ArrayList<SysInterfaceCategory>());
        }

        return CommonResult.success(sysInterfaceCategoryMapper.selectList(
                new QueryWrapper<SysInterfaceCategory>()
                        .in("id", ids))
        );
    }


    /**
     * @param roleId
     * @param menuIds
     * @return com.tomato.common.api.CommonResult
     * @description: 保存角色-资源关系表 分配角色资源
     * @author wujs
     * @date 2021/12/18 22:22
     */
    @Transactional
    public CommonResult saveRoleResource(Long roleId, Object menuIds) {
        LoginUserInfo user = UserInfo.loginUser();
        try {
            List<BigDecimal> categoryOldIds = sysRoleCategoryService.getBaseMapper()
                    .selectList(new QueryWrapper<SysRoleCategory>()
                            .eq("role_id", roleId))
                    .stream()
                    .map(SysRoleCategory::getCategoryId)
                    .collect(Collectors.toList());

            //1、先删除role对应的资源关系
            sysRoleCategoryService.getBaseMapper().delete(new QueryWrapper<SysRoleCategory>().eq("role_id", roleId));
            //2、重新保存
            List<Integer> ids = ObjectCastUtil.toList(menuIds, Integer.class);
            List list = new ArrayList<SysRoleCategory>();
            for (Integer id : ids) {
                SysRoleCategory sysRoleCategory = new SysRoleCategory();
                sysRoleCategory.setCategoryId(new BigDecimal(id));
                sysRoleCategory.setRoleId(roleId);
                sysRoleCategory.setCreateTime(new Date());
                sysRoleCategory.setCreateUserId(user.getId());
                sysRoleCategory.setCreateUserName(user.getReal_name());
                list.add(sysRoleCategory);
            }
            sysRoleCategoryService.saveBatch(list);
            //3、重新缓存
            restartInterfaceRoleCache(categoryOldIds,menuIds);
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("操作失败：" + e.getMessage());
        }
        return CommonResult.success("操作成功");
    }

    /**
     * @param
     * @return
     * @description: 重新缓存接口-角色信息
     * @author wujs
     * @date 2022/1/1 20:21
     */
    private void restartInterfaceRoleCache(List<BigDecimal> categoryOldIds, Object categoryIds) {
        logger.info("--------------------------------------重新缓存接口角色信息开始---------------------------");

        //2、取更新前后的分类并集，这些分类都需要重新缓存
        List<Integer> toList = ObjectCastUtil.toList(categoryIds, Integer.class);
        List<BigDecimal> categoryNewIds = toList.stream().map(it -> new BigDecimal(it)).collect(Collectors.toList());
        //3、如果没有改变，直接返回
        List<BigDecimal> differentCategoryIdList = differentCategoryIdList(categoryNewIds, categoryOldIds);
        if (CollectionUtil.isEmpty(differentCategoryIdList)) {
            logger.info("角色资源未发生改变");
            return;
        }
        for (BigDecimal categoryId : differentCategoryIdList) {
            //4、获取此接口分类对应的 接口-接口分类关系表 sys_interface_category_relation
            List<SysInterfaceCategoryRelation> sysInterfaceCategoryRelationList = sysInterfaceCategoryRelationService.getBaseMapper()
                    .selectList(new QueryWrapper<SysInterfaceCategoryRelation>()
                            .eq("category_id", categoryId).select("interface_id")
                    );

            if (CollectionUtil.isEmpty(sysInterfaceCategoryRelationList)) continue;

            //2.3获取此接口分类所有的接口id
            ArrayList<BigDecimal> interfaceIds = new ArrayList<>();
            sysInterfaceCategoryRelationList.forEach(item -> interfaceIds.add(item.getInterfaceId()));

            //2.4这个接口分类下的所有接口 sys_interface
            List<SysInterface> interfaces = sysInterfaceService.getBaseMapper()
                    .selectList(new QueryWrapper<SysInterface>().in("id", interfaceIds));

            //2.5获取此接口分类对应的角色-接口分类 sys_role_category
            List<SysRoleCategory> sysRoleCategories = sysRoleCategoryService.getBaseMapper().selectList(
                    new QueryWrapper<SysRoleCategory>().eq("category_id", categoryId)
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
            List<SysRole> roles = sysRoleService.getBaseMapper().selectList(
                    new QueryWrapper<SysRole>().in("id", roleIds)
                            .eq("status", SysConstant.STATUS_USE));
            cacheInterface(interfaces, roles);
        }

        logger.info("--------------------------------------重新缓存接口角色信息结束---------------------------");

    }

    //缓存接口_角色信息
    public void cacheInterface(List<SysInterface> interfaces, List<SysRole> roles) {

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
            }else {
                redisUtil.del(RedisConstant.URL_ROLE_RELATION + sysInterface.getInterfaceUrl());
                redisUtil.set(RedisConstant.URL_ROLE_RELATION + sysInterface.getInterfaceUrl(), list);
            }

        }
    }

    /**
     * @param categoryNewIds
     * @param categoryOldIds
     * @return java.util.List<java.math.BigDecimal>
     * @description: 获取发生改变的分类id
     * @author wujs
     * @date 2022/1/1 20:04
     */
    private List<BigDecimal> differentCategoryIdList(List<BigDecimal> categoryNewIds, List<BigDecimal> categoryOldIds) {
        ArrayList<BigDecimal> differentList = new ArrayList<>();
        for (BigDecimal newId : categoryNewIds) {
            if (!categoryOldIds.contains(newId)) {
                differentList.add(newId);
            }
        }
        for (BigDecimal oldId : categoryOldIds) {
            if (!categoryNewIds.contains(oldId)) {
                differentList.add(oldId);
            }
        }
        return differentList;
    }


}
