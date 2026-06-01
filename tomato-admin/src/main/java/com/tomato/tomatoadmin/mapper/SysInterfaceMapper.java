package com.tomato.tomatoadmin.mapper;

import com.tomato.common.query.PageRequest;
import com.tomato.tomatobean.entity.SysInterface;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2021-11-28
 */
public interface SysInterfaceMapper extends BaseMapper<SysInterface> {
	List<SysInterface> listInfo(@Param("args")PageRequest data);

}
