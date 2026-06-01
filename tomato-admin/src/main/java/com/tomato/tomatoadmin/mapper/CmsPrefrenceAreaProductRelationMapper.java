package com.tomato.tomatoadmin.mapper;

import com.tomato.tomatobean.entity.CmsPrefrenceAreaProductRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 优选专区和产品关系表 Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2022-01-06
 */
public interface CmsPrefrenceAreaProductRelationMapper extends BaseMapper<CmsPrefrenceAreaProductRelation> {
    /**
     * 批量创建
     */
    int insertList(@Param("list") List<CmsPrefrenceAreaProductRelation> prefrenceAreaProductRelationList);
}
