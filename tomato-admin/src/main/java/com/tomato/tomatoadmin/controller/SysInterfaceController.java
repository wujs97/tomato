package com.tomato.tomatoadmin.controller;


import cn.hutool.core.collection.CollectionUtil;
import com.tomato.common.api.CommonResult;
import com.tomato.common.query.PageRequest;
import com.tomato.common.utils.ObjectCastUtil;
import com.tomato.tomatoadmin.service.SysInterfaceService;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 接口资源管理
 *
 * @author wujs
 * @date 2021/11/28 13:15
 */
@RestController
@RequestMapping("/interface")
public class SysInterfaceController {

    @Autowired
    private SysInterfaceService sysInterfaceService;

    @ApiOperation(value = "接口资源列表", httpMethod = "POST")
    @RequestMapping(value = "/list-info", method = RequestMethod.POST)
    public CommonResult listInfo(@RequestBody PageRequest pageRequest) {
        return sysInterfaceService.listInfo(pageRequest);
    }

    @ApiOperation(value = "新增资源接口", httpMethod = "POST")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public CommonResult interfaceSave(@RequestBody Map<String, Object> data) {
        if (null == data) {
            return CommonResult.failed("内容不能为空");
        }
        if (StringUtils.isBlank(data.get("name") + "")) {
            return CommonResult.failed("接口名称不能为空");
        }

        if (StringUtils.isBlank(data.get("interfaceUrl") + "")) {
            return CommonResult.failed("请输入接口路径");
        }
        if (StringUtils.isBlank(data.get("type") + "")) {
            return CommonResult.failed("请选择接口类型");
        }
        if (3 == Integer.parseInt(data.get("type").toString())) {
            if (StringUtils.isBlank(data.get("categoryIdList") + "")) {
                return CommonResult.failed("权限验证接口必须选择接口所属分类");
            }
        } else {
            if (StringUtils.isNotBlank(data.get("categoryIdList") + "")) {
                List<Integer> categoryIdList = ObjectCastUtil.toList(data.get("categoryIdList"), Integer.class);
                if (CollectionUtil.isNotEmpty(categoryIdList)) {
                    return CommonResult.failed("非权限验证接口请勿选择接口所属分类");
                }
            }
        }
        if (StringUtils.isBlank(data.get("status") + "")) {
            return CommonResult.failed("请选择是否启用");
        }
        return sysInterfaceService.interfaceSave(data.get("id") + "", data.get("categoryIdList"), data.get("name").toString(), data.get("interfaceUrl").toString(), data.get("description").toString(), data.get("type").toString(), data.get("status").toString());
    }

    @ApiOperation(value = "删除接口信息", httpMethod = "POST")
    @RequestMapping(value = "/deleted", method = RequestMethod.POST)
    public CommonResult deleted(@RequestBody Map<String, BigDecimal> data) throws Exception {
        if (null == data.get("id")) {
            return CommonResult.failed("请选择要删除的接口");
        }
        return sysInterfaceService.deleted(data.get("id"));
    }
}
