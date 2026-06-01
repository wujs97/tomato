package com.tomato.tomatoadmin.mapper;

import com.tomato.common.query.PageRequest;
import com.tomato.tomatobean.entity.PmsBrand;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tomato.tomatobean.entity.SysInterface;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 品牌表 Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2022-01-04
 */
public interface PmsBrandMapper extends BaseMapper<PmsBrand> {

	List<PmsBrand> listInfo(@Param("args")PageRequest pageRequest);
}
