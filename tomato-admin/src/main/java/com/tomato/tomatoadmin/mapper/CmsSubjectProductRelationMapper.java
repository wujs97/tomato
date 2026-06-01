package com.tomato.tomatoadmin.mapper;

import com.tomato.tomatobean.entity.CmsSubjectProductRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 专题商品关系表 Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2022-01-06
 */
public interface CmsSubjectProductRelationMapper extends BaseMapper<CmsSubjectProductRelation> {
    /**
     * 批量创建
     */
    int insertList(@Param("list") List<CmsSubjectProductRelation> subjectProductRelationList);
}
