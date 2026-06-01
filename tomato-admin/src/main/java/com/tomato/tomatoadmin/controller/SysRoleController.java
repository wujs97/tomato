package com.tomato.tomatoadmin.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tomato.common.api.CommonResult;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatoadmin.service.SysInterfaceCategoryService;
import com.tomato.tomatoadmin.service.SysMenuService;
import com.tomato.tomatoadmin.service.SysRoleCategoryService;
import com.tomato.tomatoadmin.service.SysRoleService;
import com.tomato.tomatobean.entity.SysRole;
import com.tomato.tomatobean.entity.SysRoleCategory;
import com.tomato.tomatobean.entity.vo.SysMenuVo;
import com.tomato.tomatobean.entity.vo.SysRoleVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author wujs
 * @description: 角色管理
 * @date 2021/12/12 16:15
 */
@Api(value = "菜单接口", tags = "菜单接口")
@RestController
@RequestMapping("/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private SysInterfaceCategoryService sysInterfaceCategoryService;

    @Autowired
    private SysRoleCategoryService sysRoleCategoryService;

    @Autowired
    private SysMenuService sysMenuService;

    @ApiOperation(value = "角色集合", httpMethod = "POST")
    @RequestMapping(value = "/list-info", method = RequestMethod.POST)
    public CommonResult listInfo(@RequestBody PageRequest pageRequest) {
        return sysRoleService.listInfo(pageRequest);
    }

    @ApiOperation(value = "所有角色", httpMethod = "POST")
    @RequestMapping(value = "/all-list", method = RequestMethod.POST)
    public CommonResult listAll() {
        return CommonResult.success(sysRoleService.getBaseMapper().selectList(new QueryWrapper<SysRole>().select("role_name", "id")));
    }

    @ApiOperation(value = "新增或者修改角色", httpMethod = "POST")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public CommonResult roleSave(@RequestBody SysRoleVo sysRoleVo) {
        if (sysRoleVo.getAuditAble()) {
            return sysRoleService.roleSave(sysRoleVo);
        }
        if (StringUtils.isBlank(sysRoleVo.getRemark())) {
            return CommonResult.failed("角色描述不能为空");
        }
        if (StringUtils.isBlank(sysRoleVo.getRole())) {
            return CommonResult.failed("角色不能为空");
        }
        if (StringUtils.isBlank(sysRoleVo.getRoleName())) {
            return CommonResult.failed("角色名称不能为空");
        }
        return sysRoleService.roleSave(sysRoleVo);
    }

    @ApiOperation(value = "删除角色", httpMethod = "POST")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public CommonResult delete(@RequestBody SysRoleVo sysRoleVo) {
        if (null == sysRoleVo.getId()) {
            return CommonResult.failed("请选择你要删除的角色");
        }
        return sysRoleService.delete(sysRoleVo.getId());
    }

    @ApiOperation(value = "保存角色资源权限", httpMethod = "POST")
    @RequestMapping(value = "/save-role-resource", method = RequestMethod.POST)
    public CommonResult saveRoleResource(@RequestBody Map<String, Object> map) {

        if (null == map.get("roleId")) {
            return CommonResult.failed("请选择角色");
        }
        if (null == map.get("menuIds")) {
            return CommonResult.failed("请选择资源");
        }
        return sysInterfaceCategoryService.saveRoleResource(Long.valueOf(map.get("roleId") + ""), map.get("menuIds"));
    }

    @ApiOperation(value = "保存角色菜单权限", httpMethod = "POST")
    @RequestMapping(value = "/save-role-menu", method = RequestMethod.POST)
    public CommonResult saveRoleMenu(@RequestBody Map<String, Object> map) {

        if (null == map.get("roleId")) {
            return CommonResult.failed("请选择角色");
        }
        if (null == map.get("menuIds")) {
            return CommonResult.failed("请选择菜单");

        }
        return sysMenuService.saveRoleMenu(Long.valueOf(map.get("roleId") + ""), map.get("menuIds"));
    }

}
