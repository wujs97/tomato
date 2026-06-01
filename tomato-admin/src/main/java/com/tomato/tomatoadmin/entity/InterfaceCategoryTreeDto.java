package com.tomato.tomatoadmin.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * @program: tomato
 * @description: 接口资源分类树状返回，对应 el-cascader 组件
 * @author: wujs
 * @create: 2021-12-08 13:38
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class InterfaceCategoryTreeDto {
	private String value;
	private String label;
	private List<InterfaceCategoryTreeDto> children = new ArrayList<>();

}
