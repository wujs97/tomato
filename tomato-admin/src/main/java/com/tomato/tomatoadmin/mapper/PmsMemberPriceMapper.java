package com.tomato.tomatoadmin.mapper;

import com.tomato.tomatobean.entity.PmsMemberPrice;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 商品会员价格表 Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2022-01-04
 */
public interface PmsMemberPriceMapper extends BaseMapper<PmsMemberPrice> {
    int insertList(@Param("list") List<PmsMemberPrice> memberPriceList);

}
