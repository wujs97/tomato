package com.tomato.tomatoadmin.mapper;

import com.tomato.common.query.PageRequest;
import com.tomato.tomatobean.entity.PmsProduct;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tomato.tomatobean.entity.PmsProductCategory;
import com.tomato.tomatobean.entity.vo.PmsProductVo;
import org.apache.ibatis.annotations.Param;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

/**
 * <p>
 * 商品信息 Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2022-01-04
 */
public interface PmsProductMapper extends BaseMapper<PmsProduct> {


    List<PmsProduct> listInfo(@Param("args") PageRequest pageRequest);

}
