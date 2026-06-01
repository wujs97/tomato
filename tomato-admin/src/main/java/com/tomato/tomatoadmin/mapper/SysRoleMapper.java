package com.tomato.tomatoadmin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatobean.entity.SysRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2021-10-12
 */
public interface SysRoleMapper extends BaseMapper<SysRole> {

    List<SysRole>  listInfo(@Param("args") PageRequest args);
}
