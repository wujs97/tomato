package com.tomato.tomatoadmin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tomato.tomatobean.entity.CmsPrefrenceArea;
import com.tomato.tomatoadmin.mapper.CmsPrefrenceAreaMapper;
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
public class CmsPrefrenceAreaService extends ServiceImpl<CmsPrefrenceAreaMapper, CmsPrefrenceArea> {

    @Autowired
    private CmsPrefrenceAreaMapper prefrenceAreaMapper;

    public List<CmsPrefrenceArea> listAll() {
        return prefrenceAreaMapper.selectList(new QueryWrapper<CmsPrefrenceArea>());
    }
}
