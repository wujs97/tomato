
package com.tomato.tomatoadmin.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;

import com.github.pagehelper.PageInfo;
import com.tomato.common.api.CommonResult;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatoadmin.mapper.PmsProductCategoryAttributeRelationMapper;
import com.tomato.tomatoadmin.mapper.PmsProductCategoryMapper;
import com.tomato.tomatoadmin.mapper.PmsProductMapper;
import com.tomato.tomatobean.entity.PmsProduct;
import com.tomato.tomatobean.entity.PmsProductCategory;
import com.tomato.tomatobean.entity.PmsProductCategoryAttributeRelation;
import com.tomato.tomatobean.entity.SysMenu;
import com.tomato.tomatobean.entity.dto.PmsProductCategoryDto;
import com.tomato.tomatobean.entity.dto.PmsProductCategoryWithChildrenDto;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


/**
 * @author wujs
 * @description: 商品分类管理Service
 * @date 2022/1/6 21:31
 */

@Service
public class PmsProductCategoryService {
    @Autowired
    private PmsProductCategoryMapper productCategoryMapper;
    @Autowired
    private PmsProductMapper productMapper;
    @Autowired
    private PmsProductCategoryAttributeRelationMapper productCategoryAttributeRelationMapper;



    public int create(PmsProductCategoryDto pmsProductCategoryParam) {
        PmsProductCategory productCategory = new PmsProductCategory();
        productCategory.setProductCount(0);
        BeanUtils.copyProperties(pmsProductCategoryParam, productCategory);
        //没有父分类时为一级分类
        setCategoryLevel(productCategory);
        int count = productCategoryMapper.insert(productCategory);
        //创建筛选属性关联
        List<Long> productAttributeIdList = pmsProductCategoryParam.getProductAttributeIdList();
        if (CollectionUtil.isNotEmpty(productAttributeIdList)) {
            insertRelationList(productCategory.getId(), productAttributeIdList);
        }
        return count;
    }


    /**
     * @param productCategoryId
     * @param productAttributeIdList
     * @return void
     * @description:批量插入商品分类与筛选属性关系表
     * @author wujs
     * @date 2022/1/6 21:31
     */

    private void insertRelationList(Long productCategoryId, List<Long> productAttributeIdList) {
        for (Long productAttrId : productAttributeIdList) {
            PmsProductCategoryAttributeRelation relation = new PmsProductCategoryAttributeRelation();
            relation.setProductAttributeId(productAttrId);
            relation.setProductCategoryId(productCategoryId);
            productCategoryAttributeRelationMapper.insert(relation);

        }
    }


    public int update(Long id, PmsProductCategoryDto pmsProductCategoryParam) {
        PmsProductCategory productCategory = new PmsProductCategory();
        productCategory.setId(id);
        BeanUtils.copyProperties(pmsProductCategoryParam, productCategory);
        setCategoryLevel(productCategory);
        //更新商品分类时要更新商品中的名称
        PmsProduct product = new PmsProduct();
        product.setProductCategoryName(productCategory.getName());

        productMapper.update(product, new QueryWrapper<PmsProduct>().eq("product_category_id", id));
        //同时更新筛选属性的信息
        if (CollectionUtil.isNotEmpty(pmsProductCategoryParam.getProductAttributeIdList())) {
            productCategoryAttributeRelationMapper.delete(new QueryWrapper<PmsProductCategoryAttributeRelation>().eq("product_category_id", id));
            insertRelationList(id, pmsProductCategoryParam.getProductAttributeIdList());
        } else {
            productCategoryAttributeRelationMapper.delete(new QueryWrapper<PmsProductCategoryAttributeRelation>().eq("product_category_id", id));
        }
        return productCategoryMapper.updateById(productCategory);
    }


    public CommonResult getList(Long parentId, PageRequest pageRequest) {
        PageHelper.startPage(pageRequest.getPage(), pageRequest.getLimit());
        List<PmsProductCategory> list = productCategoryMapper.listInfo(parentId,pageRequest);
        return CommonResult.success(new PageInfo<>(list));
    }


    public int delete(Long id) {
        return productCategoryMapper.deleteById(id);
    }


    public PmsProductCategory getItem(Long id) {
        return productCategoryMapper.selectById(id);
    }


    public int updateNavStatus(List<Long> ids, Integer navStatus) {
        PmsProductCategory productCategory = new PmsProductCategory();
        productCategory.setNavStatus(navStatus);
        return productCategoryMapper.update(productCategory, new QueryWrapper<PmsProductCategory>()
                .in("id", ids));
    }

    public int updateShowStatus(List<Long> ids, Integer showStatus) {
        PmsProductCategory productCategory = new PmsProductCategory();
        productCategory.setShowStatus(showStatus);
        return productCategoryMapper.update(productCategory, new QueryWrapper<PmsProductCategory>()
                .in("id", ids));
    }


    public List<PmsProductCategory> listWithChildren() {
        List<PmsProductCategory> categoryList = productCategoryMapper.selectList(new QueryWrapper<PmsProductCategory>());


        return buildTreeMenu(categoryList);
    }

    private List<PmsProductCategory> buildTreeMenu(List<PmsProductCategory> menus) {

        List<PmsProductCategory> finalMenus = new ArrayList<>();

        // 先各自寻找到各自的孩子
        for (PmsProductCategory menu : menus) {
            for (PmsProductCategory e : menus) {
                if (menu.getId().equals(e.getParentId())) {
                    menu.getChildren().add(e);
                }
            }
            // 提取出父节点
            if (menu.getParentId() == 0L) {
                finalMenus.add(menu);
            }
        }
        return finalMenus;
    }
    /**
     * @param productCategory
     * @return void
     * @description:根据分类的parentId设置分类的level
     * @author wujs
     * @date 2022/1/6 21:31
     */
    private void setCategoryLevel(PmsProductCategory productCategory) {
        //没有父分类时为一级分类
        if (productCategory.getParentId() == 0) {
            productCategory.setLevel(0);
        } else {
            //有父分类时选择根据父分类level设置
            PmsProductCategory parentCategory = productCategoryMapper.selectById(productCategory.getParentId());
            if (parentCategory != null) {
                productCategory.setLevel(parentCategory.getLevel() + 1);
            } else {
                productCategory.setLevel(0);
            }
        }
    }
}

