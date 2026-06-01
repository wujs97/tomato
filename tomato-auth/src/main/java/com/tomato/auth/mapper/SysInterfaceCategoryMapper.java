package com.tomato.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatobean.entity.SysInterfaceCategory;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2021-12-05
 */
public interface SysInterfaceCategoryMapper extends BaseMapper<SysInterfaceCategory> {

	List<SysInterfaceCategory> listInfo(@Param("args") PageRequest args);

}
