package com.tomato.tomatoadmin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tomato.common.api.CommonResult;
import com.tomato.common.constant.SysConstant;
import com.tomato.common.query.PageRequest;
import com.tomato.common.utils.UserInfo;
import com.tomato.tomatoadmin.mapper.SequenceMapper;
import com.tomato.tomatoadmin.mapper.SysRoleMapper;
import com.tomato.tomatobean.entity.*;
import com.tomato.tomatobean.entity.vo.SysRoleVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * $!{table.comment} 服务类
 * </p>
 *
 * @author wujs
 * @since 2021-10-12
 */
@Service
public class SysRoleService extends ServiceImpl<SysRoleMapper, SysRole> {


    @Autowired
    private SysRoleMapper sysRoleMapper;
    @Autowired
    private SysUserRoleService sysUserRoleService;
    @Autowired
    private SequenceMapper sequenceMapper;
    @Autowired
    private SysRoleCategoryService sysRoleCategoryService;

    /**
     * @param pageRequest
     * @return com.tomato.common.api.CommonResult
     * @description: 条件查询
     * @author wujs
     * @date 2021/12/12 16:33
     */
    public CommonResult listInfo(PageRequest pageRequest) {

        PageHelper.startPage(pageRequest.getPage(), pageRequest.getLimit());
        List<SysRole> sysRoles = sysRoleMapper.listInfo(pageRequest);
        for (SysRole sysRole : sysRoles) {
            if ("admin".equals(sysRole.getRole())) {//admin不可修改
                sysRole.setAuditAble(false);
            } else {
                sysRole.setAuditAble(true);
            }
            sysRole.setUserCount(sysUserRoleService.getBaseMapper().selectCount(new QueryWrapper<SysUserRole>().eq("role_id", sysRole.getId())));
        }
        return CommonResult.success(new PageInfo<>(sysRoles));
    }

    /**
     * @param sysRoleVo
     * @return com.tomato.common.api.CommonResult
     * @description: 新增或者修改角色信息
     * @author wujs
     * @date 2021/12/12 17:34
     */
    public CommonResult roleSave(SysRoleVo sysRoleVo) {
        LoginUserInfo user = UserInfo.loginUser();
        SysRole sysRole = null;
        if (null != sysRoleVo.getId()) {
            sysRole = sysRoleMapper.selectById(sysRoleVo.getId());
            sysRole.setLastModifyTime(new Date());
            sysRole.setLastModifyUserId(user.getId());
            sysRole.setLastModifyUserName(user.getReal_name());
        } else {
            sysRole = new SysRole();
            sysRole.setId(sequenceMapper.getSeq("seq_sys_role"));
            sysRole.setCreateTime(new Date());
            sysRole.setCreateUserId(user.getId());
            sysRole.setCreateUserName(user.getReal_name());
        }
        sysRole.setRemark(sysRoleVo.getRemark());
        sysRole.setStatus(sysRoleVo.getStatus());
        sysRole.setIsDeleted(SysConstant.NO_DELETE);
        sysRole.setRole(sysRoleVo.getRole());
        sysRole.setRoleName(sysRoleVo.getRoleName());
        try {
            saveOrUpdate(sysRole);
            return CommonResult.success("操作成功");
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("操作失败：" + e.getMessage());
        }
    }

    /**
     * @param id
     * @return com.tomato.common.api.CommonResult
     * @description:
     * @author wujs
     * @date 2021/12/12 17:39
     */
    @Transactional
    public CommonResult delete(BigDecimal id) {
        //1、删除用户_角色关系表的数据（sys_user_role）
        try {
            sysUserRoleService.getBaseMapper().delete(
                    new QueryWrapper<SysUserRole>()
                            .eq("role_id", id));
            //2、删除用户_接口分类中间表数据（sys_role_category）
            sysRoleCategoryService.getBaseMapper().delete(
                    new QueryWrapper<SysRoleCategory>()
                            .eq("role_id", id)
            );
            //3、删除角色信息
            sysRoleMapper.deleteById(id);
            return CommonResult.success("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("删除失败：" + e.getMessage());
        }

    }
}
