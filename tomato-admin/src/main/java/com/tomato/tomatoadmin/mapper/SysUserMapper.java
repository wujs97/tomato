package com.tomato.tomatoadmin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatobean.entity.SysInterface;
import com.tomato.tomatobean.entity.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2021-10-12
 */
public interface SysUserMapper extends BaseMapper<SysUser> {
    List<SysUser> listInfo(@Param("args") PageRequest data);
}
