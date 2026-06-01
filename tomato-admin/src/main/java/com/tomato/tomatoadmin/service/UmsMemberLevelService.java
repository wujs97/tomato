package com.tomato.tomatoadmin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tomato.tomatobean.entity.UmsMemberLevel;
import com.tomato.tomatoadmin.mapper.UmsMemberLevelMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * $!{table.comment} 服务类
 * </p>
 *
 * @author wujs
 * @since 2022-02-04
 */
@Service
public class UmsMemberLevelService extends ServiceImpl<UmsMemberLevelMapper, UmsMemberLevel> {

    @Autowired
    private UmsMemberLevelMapper memberLevelMapper;

    public List<UmsMemberLevel> list(Integer defaultStatus) {

        return memberLevelMapper.selectList(new QueryWrapper<UmsMemberLevel>()
                .eq("default_status", defaultStatus));
    }
}
