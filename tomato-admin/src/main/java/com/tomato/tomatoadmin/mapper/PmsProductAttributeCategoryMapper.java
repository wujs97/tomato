package com.tomato.tomatoadmin.mapper;

import com.tomato.common.query.PageRequest;
import com.tomato.tomatobean.entity.PmsBrand;
import com.tomato.tomatobean.entity.PmsProductAttributeCategory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tomato.tomatobean.entity.vo.PmsProductAttributeCategoryVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 产品属性分类表 Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2022-01-04
 */
public interface PmsProductAttributeCategoryMapper extends BaseMapper<PmsProductAttributeCategory> {
    List<PmsProductAttributeCategory> listInfo(@Param("args") PageRequest pageRequest);

    List<PmsProductAttributeCategoryVo> getListWithAttr();
}
