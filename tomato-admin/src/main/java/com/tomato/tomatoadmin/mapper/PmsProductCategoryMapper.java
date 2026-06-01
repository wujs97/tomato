package com.tomato.tomatoadmin.mapper;

import com.tomato.common.query.PageRequest;
import com.tomato.tomatobean.entity.PmsProductCategory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tomato.tomatobean.entity.dto.PmsProductCategoryWithChildrenDto;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import javax.validation.constraints.Null;
import java.util.List;

/**
 * <p>
 * 产品分类 Mapper 接口
 * </p>
 *
 * @author wujs
 * @since 2022-01-04
 */
public interface PmsProductCategoryMapper extends BaseMapper<PmsProductCategory> {

    List<PmsProductCategory> listInfo(@Param("parentId") Long parentId, @Param("args") PageRequest pageRequest);

    @Select("   select\n" +
            "            c1.id,\n" +
            "            c1.name,\n" +
            "            c2.id   child_id,\n" +
            "            c2.name child_name\n" +
            "        from pms_product_category c1 left join pms_product_category c2 on c1.id = c2.parent_id\n" +
            "        where c1.parent_id = 0")
    List<PmsProductCategoryWithChildrenDto> listWithChildren();
}
