package com.tomato.tomatoadmin.mapper;

import com.tomato.tomatobean.entity.PmsProductAttributeValue;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 存储产品参数信息的表 Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2022-01-04
 */
public interface PmsProductAttributeValueMapper extends BaseMapper<PmsProductAttributeValue> {
    /**
     * 批量创建
     */
    int insertList(@Param("list") List<PmsProductAttributeValue> productAttributeValueList);
}
