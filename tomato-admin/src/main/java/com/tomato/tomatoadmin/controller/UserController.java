package com.tomato.tomatoadmin.controller;

import cn.hutool.json.JSONUtil;
import com.tomato.common.api.CommonResult;
import com.tomato.tomatoadmin.service.SysUserService;
import com.tomato.tomatobean.entity.LoginUserInfo;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatobean.entity.vo.SysUserVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Map;

@Api(value = "用户接口", tags = "用户接口1")
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private SysUserService userService;

    @ApiOperation(value = "获取当前用户", httpMethod = "POST")
    @RequestMapping(value = "/current-user", method = RequestMethod.POST)
    public CommonResult query() {

        //从Header中获取用户信息
        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = servletRequestAttributes.getRequest();
        return CommonResult.success(JSONUtil.toBean(request.getHeader("user"), LoginUserInfo.class));
    }

    @ApiOperation(value = "获取所有用户", httpMethod = "POST")
    @PostMapping("/user-list")
    public CommonResult listUser(@RequestBody PageRequest pageRequest) {
        return userService.listInfo(pageRequest);
    }

    @ApiOperation(value = "获取用户的角色id集合", httpMethod = "POST")
    @PostMapping("/user-role")
    public CommonResult getUserRoleByUserId(@RequestBody Map<String, BigDecimal> map) {
        if (null == map.get("id")) {
            return CommonResult.failed("请选择要操作的角色");
        }
        return userService.getUserRoleByUserId(map.get("id"));
    }

    @ApiOperation(value = "保存或者修改用户信息", httpMethod = "POST")
    @PostMapping("/save")
    public CommonResult saveUser(@RequestBody SysUserVo sysUserVo) {
        if ("updateStatus".equals(sysUserVo.getType())) {
            //启用或者禁用用户
            return userService.saveUser(sysUserVo);
        }
        if (StringUtils.isBlank(sysUserVo.getName())) {
            return CommonResult.failed("请输入账号");
        }
        if (StringUtils.isBlank(sysUserVo.getPhone())) {
            return CommonResult.failed("请输入手机号");
        }
        if (StringUtils.isBlank(sysUserVo.getRealName())) {
            return CommonResult.failed("请输入真实姓名");
        }

        if (null == sysUserVo.getStatus()) {
            return CommonResult.failed("请选择是否启用");
        }

        return userService.saveUser(sysUserVo);
    }

    @ApiOperation(value = "删除用户", httpMethod = "POST")
    @PostMapping("/delete")
    public CommonResult delete(@RequestBody SysUserVo sysUserVo) {
        if (null == sysUserVo.getId()) {
            return CommonResult.failed("请选择你要删除的用户");
        }
        return userService.deleteUser(sysUserVo.getId());
    }

    @ApiOperation(value = "分配角色", httpMethod = "POST")
    @PostMapping("/save-user-role")
    public CommonResult saveUserRole(@RequestBody Map<String, Object> map) {
        if (null == map.get("id")) {
            return CommonResult.failed("请选择你要分配的用户");
        }
        if (null == map.get("roleIds") || StringUtils.isBlank(map.get("roleIds").toString())) {
            return CommonResult.failed("请选择你要分配的角色");
        }
        return userService.saveUserRole(new BigDecimal(map.get("id").toString()), map.get("roleIds"));
    }

    @ApiOperation(value = "hello测试接口", httpMethod = "GET")
    @GetMapping("/hello")
    public String hello() {
        return "这是hello接口,test用户可以访问";
    }

    @GetMapping("/user")
    @ApiOperation(value = "user测试接口", httpMethod = "GET")
    public String user() {
        return "这是user接口,user用户可以访问";
    }

}
