package com.tomato.tomatoadmin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tomato.tomatobean.entity.CmsSubject;
import com.tomato.tomatoadmin.mapper.CmsSubjectMapper;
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
public class CmsSubjectService extends ServiceImpl<CmsSubjectMapper, CmsSubject> {

    @Autowired
    private CmsSubjectMapper subjectMapper;

    public List<CmsSubject> listAll() {
        return subjectMapper.selectList(new QueryWrapper<CmsSubject>());
    }
}
