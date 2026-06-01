package com.tomato.tomatoadmin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;

import com.github.pagehelper.PageInfo;
import com.tomato.common.api.CommonResult;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatoadmin.mapper.PmsProductAttributeCategoryMapper;
import com.tomato.tomatoadmin.mapper.PmsProductAttributeMapper;
import com.tomato.tomatobean.entity.PmsProductAttribute;
import com.tomato.tomatobean.entity.PmsProductAttributeCategory;
import com.tomato.tomatobean.entity.vo.PmsProductAttributeCategoryVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wujs
 * @description:商品属性分类管理
 * @return
 * @date 2022/1/5 21:31
 */

@Service
public class PmsProductAttributeCategoryService {
    @Autowired
    private PmsProductAttributeCategoryMapper productAttributeCategoryMapper;
    @Autowired
    private PmsProductAttributeMapper pmsProductAttributeMapper;

    /**
     * @param name
     * @return int
     * @description: 添加分类
     * @author wujs
     * @date 2022/1/5 21:32
     */
    public int create(String name) {
        PmsProductAttributeCategory productAttributeCategory = new PmsProductAttributeCategory();
        productAttributeCategory.setName(name);
        return productAttributeCategoryMapper.insert(productAttributeCategory);
    }


    /**
     * @param id
     * @param name
     * @return int
     * @description: 修改分类
     * @author wujs
     * @date 2022/1/5 21:32
     */
    public int update(Long id, String name) {
        PmsProductAttributeCategory productAttributeCategory = new PmsProductAttributeCategory();
        productAttributeCategory.setName(name);
        productAttributeCategory.setId(id);
        return productAttributeCategoryMapper.updateById(productAttributeCategory);
    }


    /**
     * @param id
     * @return int
     * @description: 删除
     * @author wujs
     * @date 2022/1/5 21:33
     */
    public int delete(Long id) {
        return productAttributeCategoryMapper.deleteById(id);
    }


    /**
     * @param id
     * @return com.tomato.tomatobean.entity.PmsProductAttributeCategory
     * @description: 获取单个分类
     * @author wujs
     * @date 2022/1/5 21:33
     */
    public PmsProductAttributeCategory getItem(Long id) {
        return productAttributeCategoryMapper.selectById(id);
    }


    /**
     * @return java.util.List<com.tomato.tomatobean.entity.PmsProductAttributeCategory>
     * @description: 分页条件查询
     * @author wujs
     * @date 2022/1/5 21:34
     */
    public CommonResult getList(PageRequest pageRequest) {
        PageHelper.startPage(pageRequest.getPage(), pageRequest.getLimit());
        List<PmsProductAttributeCategory> list = productAttributeCategoryMapper.listInfo(pageRequest);
        return CommonResult.success(new PageInfo<>(list));
    }


    /**
     * @param
     * @return java.util.List<com.tomato.tomatobean.entity.vo.PmsProductAttributeCategoryVo>
     * @description: 获取所有商品属性分类及其下属性
     * @author wujs
     * @date 2022/1/5 22:06
     */
    public List<PmsProductAttributeCategoryVo> getListWithAttr() {
        //查询出所有的分类
        List<PmsProductAttributeCategory> categories = productAttributeCategoryMapper.selectList(new QueryWrapper<PmsProductAttributeCategory>());
        ArrayList<PmsProductAttributeCategoryVo> list = new ArrayList<>();
        for (PmsProductAttributeCategory category : categories) {
            PmsProductAttributeCategoryVo categoryVo = new PmsProductAttributeCategoryVo();
            categoryVo.setId(category.getId());
            categoryVo.setName(category.getName());
            List<PmsProductAttribute> attributes = pmsProductAttributeMapper.selectList(new QueryWrapper<PmsProductAttribute>()
                    .eq("product_attribute_category_id", category.getId()));
            for (PmsProductAttribute attribute : attributes) {
                categoryVo.getProductAttributeList().add(attribute);
            }
            list.add(categoryVo);

        }
        return list;
    }
}
