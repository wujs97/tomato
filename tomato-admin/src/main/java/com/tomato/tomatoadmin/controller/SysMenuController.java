package com.tomato.tomatoadmin.controller;


import com.tomato.common.api.CommonResult;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatoadmin.service.SysMenuService;
import com.tomato.tomatobean.entity.vo.SysMenuVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author wujs
 * @since 2021-10-15
 */
@Api(value = "菜单接口", tags = "菜单接口")
@RestController
@RequestMapping("/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;


   /* @ApiOperation(value = "获取当前用户的菜单集合", httpMethod = "POST")
    @RequestMapping(value = "/menu-list", method = RequestMethod.POST)
    public CommonResult getMenu() {
        return sysMenuService.getMenu();
    }*/

    @ApiOperation(value = "获取当前用户的菜单等基本信息", httpMethod = "POST")
    @RequestMapping(value = "/menu-info", method = RequestMethod.POST)
    public CommonResult info() {
        return sysMenuService.info();
    }

    @ApiOperation(value = "获取所有菜单集合", httpMethod = "POST")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public CommonResult list() {
        return sysMenuService.listMenu();
    }

    @ApiOperation(value = "菜单列表", httpMethod = "POST")
    @RequestMapping(value = "/list-info", method = RequestMethod.POST)
    public CommonResult listInfo(@RequestBody PageRequest pageRequest) {
        if (null == pageRequest.getData()) {
            return CommonResult.failed("请传入parentId");
        }
        return sysMenuService.listInfo(pageRequest);
    }

    @ApiOperation(value = "角色拥有的菜单权限", httpMethod = "POST")
    @RequestMapping(value = "/role-menu", method = RequestMethod.POST)
    public CommonResult roleMenu(@RequestBody Map<String, Long> map) {
        if (null == map.get("role_id")) {
            return CommonResult.failed("请传入role_id");
        }
        return sysMenuService.roleMenu(map.get("role_id"));
    }

    @ApiOperation(value = "查看单个菜单", httpMethod = "POST")
    @RequestMapping(value = "/one", method = RequestMethod.POST)
    public CommonResult listInfo(@RequestBody Map<String, Long> map) {

        return CommonResult.success(sysMenuService.getBaseMapper().selectById(map.get("id")));
    }



    @ApiOperation(value = "新增或者修改菜单", httpMethod = "POST")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public CommonResult saveMenu(@RequestBody SysMenuVo sysMenu) {
        if (null == sysMenu.getParentId()) {
            return CommonResult.failed("请选择上级菜单");
        }
        if (null == sysMenu.getOrderNum()) {
            return CommonResult.failed("排序号不能为空");
        }
        if (StringUtils.isBlank(sysMenu.getName())) {
            return CommonResult.failed("菜单名称不能为空");
        }
        if (StringUtils.isBlank(sysMenu.getTitle())) {
            return CommonResult.failed("前端对应名称不能为空");
        }
        return sysMenuService.menuSave(
                sysMenu.getTitle(),
                sysMenu.getName(),
                sysMenu.getOrderNum(),
                sysMenu.getId(),
                sysMenu.getParentId());
    }

}
