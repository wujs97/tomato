package com.tomato.tomatoadmin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatobean.entity.SysInterfaceCategory;
import com.tomato.tomatobean.entity.SysMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2021-10-15
 */
public interface SysMenuMapper extends BaseMapper<SysMenu> {
    List<SysMenu> listInfo(@Param("args") PageRequest args);
}
