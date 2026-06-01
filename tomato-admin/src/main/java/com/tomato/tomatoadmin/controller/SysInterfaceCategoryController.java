package com.tomato.tomatoadmin.controller;


import com.tomato.common.api.CommonResult;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatoadmin.service.SysInterfaceCategoryService;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author wujs
 * @since 2021-12-05
 */
@RestController
@RequestMapping("/interface-category")
public class SysInterfaceCategoryController {

	@Autowired
	private SysInterfaceCategoryService sysInterfaceCategoryService;

	@ApiOperation(value = "获取所有分类集合", httpMethod = "POST")
	@RequestMapping(value = "/list-info", method = RequestMethod.POST)
	public CommonResult list(@RequestBody PageRequest pageRequest) {
		return sysInterfaceCategoryService.listInfo(pageRequest);
	}

	@ApiOperation(value = "获取可选择分类集合", httpMethod = "POST")
	@RequestMapping(value = "/category-list", method = RequestMethod.POST)
	public CommonResult categoryList(@RequestBody PageRequest pageRequest) {
		return sysInterfaceCategoryService.categoryList(pageRequest);
	}

	@ApiOperation(value = "根据id获取接口分类", httpMethod = "POST")
	@RequestMapping(value = "/one", method = RequestMethod.POST)
	public CommonResult categorOne(@RequestBody Map data) {
		if (null == data) {
			return CommonResult.failed("请选择要编辑的分类");
		}
		return CommonResult.success(sysInterfaceCategoryService.getBaseMapper().selectById(new BigDecimal(data.get("id").toString())));
	}

	@ApiOperation(value = "删除接口分类", httpMethod = "POST")
	@RequestMapping(value = "/delete", method = RequestMethod.POST)
	public CommonResult delete(@RequestBody Map data) {
		if (null == data) {
			return CommonResult.failed("请选择要删除的分类");
		}
		return CommonResult.success(sysInterfaceCategoryService.deleteCategory(new BigDecimal(data.get("id").toString())));
	}

	@ApiOperation(value = "新增接口分类", httpMethod = "POST")
	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public CommonResult save(@RequestBody Map<String, String> data) {
		if (null == data) {
			return CommonResult.failed("内容不能为空");
		}
		if (StringUtils.isBlank(data.get("name"))) {
			return CommonResult.failed("分类名称不能为空");
		}
		if (StringUtils.isBlank(data.get("parentId"))) {
			return CommonResult.failed("请选择所属分类");
		}
		return sysInterfaceCategoryService.saveCateGory(data.get("name"), data.get("parentId"), data.get("id"));
	}

	@ApiOperation(value = "角色拥有的菜单权限", httpMethod = "POST")
	@RequestMapping(value = "/role-resource", method = RequestMethod.POST)
	public CommonResult roleMenu(@RequestBody Map<String, Long> map) {
		if (null == map.get("role_id")) {
			return CommonResult.failed("请传入role_id");
		}
		return sysInterfaceCategoryService.roleResource(map.get("role_id"));
	}


}
