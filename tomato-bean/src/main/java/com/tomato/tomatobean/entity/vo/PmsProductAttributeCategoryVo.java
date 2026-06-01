package com.tomato.tomatobean.entity.vo;

import com.tomato.tomatobean.entity.PmsProductAttribute;
import com.tomato.tomatobean.entity.PmsProductAttributeCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 包含有分类下属性的vo
 */
public class PmsProductAttributeCategoryVo extends PmsProductAttributeCategory {
    @Getter
    @Setter
    @ApiModelProperty(value = "商品属性列表")
    private List<PmsProductAttribute> productAttributeList=new ArrayList<>();
}
