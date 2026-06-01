package com.tomato.tomatoadmin.mapper;

import com.tomato.common.query.PageRequest;
import com.tomato.tomatobean.entity.PmsProductAttribute;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tomato.tomatobean.entity.vo.ProductAttrVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 商品属性参数表 Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2022-01-04
 */
public interface PmsProductAttributeMapper extends BaseMapper<PmsProductAttribute> {

    List<PmsProductAttribute> listInfo(@Param("args") PageRequest pageRequest, @Param("type") String type ,@Param("cid") String cid);

    List<ProductAttrVo> getProductAttrInfo(@Param("id") Long productCategoryId);

}
